package edu.project3;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileSource implements LogSource {

    private static final String GLOB_CHARS = "*?[{";
    private static final String DOUBLE_STAR_PREFIX = "**/";
    private final Path path;
    private static final Logger LOGGER = LogManager.getLogger();

    public FileSource(Path path) {
        this.path = path;
    }

    public static List<Path> resolvePaths(String rawPattern) {
        if (!hasGlobSyntax(rawPattern)) {
            return List.of(Path.of(rawPattern));
        }

        String normalized = rawPattern.replace('\\', '/');
        int firstGlobIndex = findFirstGlobIndex(normalized);
        int lastSlashBeforeGlob = normalized.lastIndexOf('/', firstGlobIndex);

        Path baseDir;
        String relativePattern;
        if (lastSlashBeforeGlob < 0) {
            baseDir = Path.of(".");
            relativePattern = normalized;
        } else {
            String baseStr = lastSlashBeforeGlob == 0 ? "/" : normalized.substring(0, lastSlashBeforeGlob);
            if (baseStr.endsWith(":")) {
                baseStr = baseStr + "/";
            }
            baseDir = Path.of(baseStr);
            relativePattern = normalized.substring(lastSlashBeforeGlob + 1);
        }

        if (!Files.exists(baseDir)) {
            return List.of();
        }

        String globSyntax = relativePattern.startsWith(DOUBLE_STAR_PREFIX)
            ? "glob:{" + relativePattern + "," + relativePattern.substring(DOUBLE_STAR_PREFIX.length()) + "}"
            : "glob:" + relativePattern;
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher(globSyntax);

        try (Stream<Path> walk = Files.walk(baseDir)) {
            return walk
                .filter(Files::isRegularFile)
                .filter(candidate -> matcher.matches(baseDir.relativize(candidate)))
                .sorted(Comparator.comparing(Path::toString))
                .toList();
        } catch (IOException e) {
            LOGGER.error(e);
            return List.of();
        }
    }

    private static boolean hasGlobSyntax(String value) {
        return findFirstGlobIndex(value) >= 0;
    }

    private static int findFirstGlobIndex(String value) {
        for (int i = 0; i < value.length(); ++i) {
            if (GLOB_CHARS.indexOf(value.charAt(i)) >= 0) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public List<String> readStringsFromSource() {
        List<String> result = new ArrayList<>();

        try {
            result.addAll(Files.readAllLines(path));
        } catch (IOException e) {
            LOGGER.error(e);
        }

        return result;
    }
}

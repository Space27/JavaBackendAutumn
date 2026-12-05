package edu.hw6;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.assertj.core.api.Assertions.assertThat;

class Task4Test {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Создание файла с заранее известной строкой")
    void createFileWithStreams_shouldCreateNewFileWithString() throws IOException {
        Path path = tempDir.resolve("C_test.txt");

        Task4.createFileWithStreams(path);

        assertThat(Files.exists(path))
            .isTrue();
        assertThat(Files.readString(path))
            .isEqualTo("Programming is learned by writing programs. ― Brian Kernighan");
    }

    @Test
    @DisplayName("Создание уже существующего файла")
    void createFileWithStreams_shouldWriteStringInExistingFile() throws IOException {
        Path path = tempDir.resolve("test.txt");
        Files.createFile(path);

        Task4.createFileWithStreams(path);

        assertThat(Files.exists(path))
            .isTrue();
        assertThat(Files.readString(path))
            .isEqualTo("Programming is learned by writing programs. ― Brian Kernighan");
    }
}

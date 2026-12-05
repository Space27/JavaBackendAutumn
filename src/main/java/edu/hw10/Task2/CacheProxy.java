package edu.hw10.Task2;

import java.lang.reflect.Proxy;
import java.nio.file.Path;

public final class CacheProxy {

    private CacheProxy() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T create(Object target, Class<T> interfaceClass) {
        return (T) Proxy.newProxyInstance(
            interfaceClass.getClassLoader(),
            interfaceClass.getInterfaces(),
            new CacheInvocationHandler(target)
        );
    }

    @SuppressWarnings("unchecked")
    public static <T> T create(Object target, Class<T> interfaceClass, Path cacheDir) {
        return (T) Proxy.newProxyInstance(
            interfaceClass.getClassLoader(),
            interfaceClass.getInterfaces(),
            new CacheInvocationHandler(target, cacheDir)
        );
    }
}

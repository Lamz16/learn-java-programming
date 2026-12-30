package org.lamz.puzzles.m16_reflection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Modul 16 — Reflection, Custom Annotation & Dynamic Proxy Puzzle:
 * Bangun **Mini Spring DI Container** sendiri!
 */
public final class MiniDiContainerPuzzle {

    private MiniDiContainerPuzzle() {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface MiniComponent {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface MiniInject {
    }

    /**
     * Container IoC/DI sederhana yang meniru inti Spring Framework:
     * <ol>
     *   <li>Hanya boleh membuat bean dari class beranotasi {@link MiniComponent} (selain itu lempar {@link IllegalArgumentException}).</li>
     *   <li>Cache instance sebagai SINGLETON di {@code singletons}.</li>
     *   <li>Dukung <b>Constructor Injection</b> (jika ada constructor berparameter, resolve tiap parameternya lewat {@code getBean})
     *       maupun no-arg constructor + <b>Field Injection</b> ({@link MiniInject}).</li>
     *   <li>Deteksi <b>circular dependency</b> memakai {@code creating} set -> lempar {@link IllegalStateException}!</li>
     * </ol>
     */
    public static class MiniApplicationContext {
        private final Map<Class<?>, Object> singletons = new HashMap<>();
        private final Set<Class<?>> creating = new HashSet<>();

        public <T> T getBean(Class<T> type) {
            throw new UnsupportedOperationException("TODO: implement MiniApplicationContext.getBean");
        }
    }

    /**
     * Bungkus {@code target} (sebuah interface) dengan JDK Dynamic Proxy yang menaikkan {@code counter}
     * setiap kali method pada interface dipanggil!
     */
    public static <T> T wrapWithCallCounter(Class<T> interfaceType, T target, AtomicInteger counter) {
        throw new UnsupportedOperationException("TODO: implement wrapWithCallCounter");
    }
}

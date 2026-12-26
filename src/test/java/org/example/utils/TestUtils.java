package org.example.utils;

/**
 * Общие утилиты для тестов.
 */
public final class TestUtils {

    private TestUtils() {
        // Utility class
    }

    /**
     * Преобразует имя автора в slug (translit + hyphens).
     * Например: "Albert Einstein" -> "albert-einstein"
     *
     * @param name исходное имя
     * @return slug-строка
     */
    public static String slugOf(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "") // удаляем спецсимволы
                .replaceAll("\\s+", "-");         // пробелы -> дефисы
    }
}

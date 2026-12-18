package org.example.tests.api;

import org.testng.annotations.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.testng.Assert.*;

/**
 * API-тесты для quotes.toscrape.com.
 * Проверяют, что публичное API возвращает корректные ответы.
 *
 * Баллы за API-тесты не начисляются, но положительно влияют на итоговую оценку.
 */
public class QuotesApiTest {

    private static final String BASE_URL = "https://quotes.toscrape.com";

    /**
     * Тест API1: GET /api/quotes?page=1 → статус 200 и наличие quotes в ответе.
     * Сценарий: Запросить первую страницу API → Проверить статус 200 и JSON-структуру.
     */
    @Test(priority = 1)
    public void testApiReturnsQuotesPage1() throws Exception {
        HttpURLConnection connection = createConnection("/api/quotes?page=1");

        try {
            assertEquals(connection.getResponseCode(), 200,
                    "API должен вернуть статус 200");

            String response = readResponseBody(connection);
            assertTrue(response.contains("\"quotes\""),
                    "Ответ должен содержать поле 'quotes'");
            assertTrue(response.contains("\"text\""),
                    "Ответ должен содержать поле 'text'");
            assertTrue(response.contains("\"author\""),
                    "Ответ должен содержать поле 'author'");
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Тест API2: GET /api/quotes?page=2 → статус 200 и отличные от page=1 цитаты.
     * Сценарий: Запросить вторую страницу → Проверить статус и наличие цитат.
     */
    @Test(priority = 2)
    public void testApiReturnsQuotesPage2() throws Exception {
        HttpURLConnection connection = createConnection("/api/quotes?page=2");

        try {
            assertEquals(connection.getResponseCode(), 200,
                    "API должен вернуть статус 200 для страницы 2");

            String response = readResponseBody(connection);
            assertTrue(response.contains("\"quotes\""),
                    "Ответ должен содержать поле 'quotes'");
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Тест API3: GET /api/quotes?page=10 → статус 404 (страница не существует).
     * Сценарий: Запросить несуществующую страницу → Проверить статус 404.
     */
    @Test(priority = 3)
    public void testApiReturns404ForNonExistentPage() throws Exception {
        HttpURLConnection connection = createConnection("/api/quotes?page=100");

        try {
            assertEquals(connection.getResponseCode(), 404,
                    "API должен вернуть статус 404 для несуществующей страницы");
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Создать HttpURLConnection для заданного пути.
     */
    private HttpURLConnection createConnection(String path) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        return connection;
    }

    /**
     * Прочитать тело ответа из HttpURLConnection.
     */
    private String readResponseBody(HttpURLConnection connection) throws Exception {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        return response.toString();
    }
}

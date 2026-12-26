package org.example.tests.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.utils.ConfigLoader;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * API-тесты для quotes.toscrape.com.
 * Проверяют, что публичное API возвращает корректные ответы.
 *
 * Баллы за API-тесты не начисляются, но положительно влияют на итоговую оценку.
 */
public class QuotesApiTest {

    private static final String BASE_URL = ConfigLoader.getProperty("BASE_URL");

    /**
     * Тест API1: GET /api/quotes?page=1 → статус 200 и наличие quotes в ответе.
     * Сценарий: Запросить первую страницу API → Проверить статус 200 и JSON-структуру.
     */
    @Test(priority = 1)
    public void testApiReturnsQuotesPage1() {
        given()
            .baseUri(BASE_URL)
            .queryParam("page", 1)
        .when()
            .get("/api/quotes")
        .then()
            .statusCode(200)
            .body("quotes", notNullValue())
            .body("quotes.text", hasItem(notNullValue()))
            .body("quotes.author", hasItem(notNullValue()));
    }

    /**
     * Тест API2: GET /api/quotes?page=2 → статус 200 и наличие цитат.
     * Сценарий: Запросить вторую страницу → Проверить статус и наличие цитат.
     */
    @Test(priority = 2)
    public void testApiReturnsQuotesPage2() {
        given()
            .baseUri(BASE_URL)
            .queryParam("page", 2)
        .when()
            .get("/api/quotes")
        .then()
            .statusCode(200)
            .body("quotes", notNullValue())
            .body("quotes.text", hasItem(notNullValue()));
    }

    /**
     * Тест API3: GET /api/quotes?page=100 → статус 200 с пустыми цитатами.
     * Сценарий: Запросить несуществующую страницу → Проверить статус 200 и пустой массив quotes.
     * Примечание: API возвращает 200 с пустым массивом вместо 404.
     */
    @Test(priority = 3)
    public void testApiReturnsEmptyForNonExistentPage() {
        given()
            .baseUri(BASE_URL)
            .queryParam("page", 100)
        .when()
            .get("/api/quotes")
        .then()
            .statusCode(200)
            .body("quotes", org.hamcrest.Matchers.empty());
    }
}

package org.example.base;

import org.example.utils.ConfigLoader;
import org.example.utils.DriverFactory;
import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Базовый класс для веб-тестов. Инициализирует и закрывает WebDriver.
 * Использует DriverFactory для централизованной настройки драйвера.
 * Параметры конфигурации читаются из config.properties.
 */
public class BaseWebTest {

    protected WebDriver driver;
    protected WaitUtils waitUtils;

    protected static final String BASE_URL = ConfigLoader.getProperty("BASE_URL");
    // Таймаут для загрузки страницы — quotes.toscrape.com может отвечать 5–10 с
    protected static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(
            ConfigLoader.getIntProperty("PAGE_LOAD_TIMEOUT"));

    @BeforeClass
    public void setUp() {
        driver = DriverFactory.createChromeDriver();
        waitUtils = new WaitUtils(driver);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ============================================
    // Методы навигации перед/после каждого теста
    // ============================================

    /**
     * Переход на главную перед каждым тестом для изоляции.
     */
    @BeforeMethod
    protected void goToHomeBeforeMethod() {
        if (driver != null) {
            try {
                goToHomePage();
            } catch (Exception e) {
                System.err.println("[BaseWebTest] Failed to navigate to home before test: " + e.getMessage());
            }
        }
    }

    /**
     * Переход на главную после каждого теста для изоляции.
     */
    @AfterMethod
    protected void goToHomeAfterMethod() {
        if (driver != null) {
            goToHomePage();
        }
    }

    /**
     * Переход на базовый URL сайта.
     */
    protected void goToHomePage() {
        driver.get(DriverFactory.getBaseUrl());
        // Ждём загрузки основного контента — цитат
        try {
            waitUtils.waitForElementLocated(By.cssSelector(".quote"));
        } catch (Exception e) {
            // Если цитаты не найдены, пробуем ждать заголовка
            try {
                waitUtils.waitForPageLoaded();
            } catch (Exception retryEx) {
                throw new AssertionError("[BaseWebTest] Failed to load page after retry: " + retryEx.getMessage());
            }
        }
    }

    /**
     * Проверить, что заголовок страницы содержит указанную подстроку.
     *
     * @param expected подстрока, которая должна быть в заголовке
     */
    protected void assertTitleContains(String expected) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.titleContains(expected));
        String title = driver.getTitle();
        Assert.assertTrue(title.contains(expected),
                "Expected title to contain '" + expected + "' but was: " + title);
    }
}

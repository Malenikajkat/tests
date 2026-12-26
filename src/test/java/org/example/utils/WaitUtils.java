package org.example.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Утилитный класс для работы с ожиданиями в Selenium.
 */
public class WaitUtils {

    private static final Logger log = LoggerFactory.getLogger(WaitUtils.class);
    private final WebDriver driver;
    private static final long DEFAULT_TIMEOUT = ConfigLoader.getIntProperty("DEFAULT_TIMEOUT", 15);

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Ожидание появления элемента на странице.
     */
    public WebElement waitForElementLocated(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Ожидание видимости элемента.
     */
    public WebElement waitForElementVisible(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Ожидание кликабельности элемента.
     */
    public WebElement waitForElementClickable(By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Ожидание загрузки страницы (document.readyState === 'complete').
     */
    public void waitForPageLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        wait.until(driver1 ->
                "complete".equals(((org.openqa.selenium.JavascriptExecutor) driver1)
                        .executeScript("return document.readyState"))
        );
    }

    /**
     * Ожидание видимости элемента с retry — если элемент не найден,
     * перезагружает страницу и пробует снова.
     */
    public WebElement waitForElementVisibleWithRetry(By locator, String elementName) {
        try {
            return waitForElementVisible(locator);
        } catch (org.openqa.selenium.TimeoutException e) {
            log.warn("Element '{}' not found within {}s, reloading page and retrying...",
                    elementName, DEFAULT_TIMEOUT);
            try {
                driver.navigate().refresh();
                waitForPageLoaded();
                return waitForElementVisible(locator);
            } catch (Exception retryEx) {
                log.error("Retry failed for element '{}'", elementName, retryEx);
                throw e;
            }
        }
    }

}

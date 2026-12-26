package org.example.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Фабрика для создания и настройки WebDriver.
 * Централизует инициализацию драйвера — используется в BaseWebTest.
 */
public final class DriverFactory {

    private DriverFactory() {
        // Utility class
    }

    /**
     * Создать WebDriver (Chrome) с настроенными опциями.
     *
     * @return настроенный WebDriver
     */
    public static WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--lang=en_US");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(ConfigLoader.getIntProperty("PAGE_LOAD_TIMEOUT", 30)));

        return driver;
    }

    /**
     * Получить базовый URL из конфигурации.
     */
    public static String getBaseUrl() {
        return ConfigLoader.getProperty("BASE_URL");
    }
}

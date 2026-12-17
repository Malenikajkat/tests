package org.example.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.example.utils.ConfigLoader;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.net.URL;
import java.time.Duration;

/**
 * Базовый класс для мобильных тестов Wikipedia.
 * Инициализирует Appium Driver и настраивает сессии.
 * Параметры конфигурации читаются из config.properties.
 */
public class BaseMobileTest {

    protected AndroidDriver driver;
    protected AppiumDriverLocalService appiumService;

    // Параметры для Wikipedia Android app — читаются из config.properties
    protected static final String APP_PACKAGE = ConfigLoader.getProperty("APP_PACKAGE");
    protected static final String APP_ACTIVITY = ConfigLoader.getProperty("APP_ACTIVITY");
    protected static final String DEVICE_NAME = ConfigLoader.getProperty("DEVICE_NAME");
    protected static final String PLATFORM_NAME = ConfigLoader.getProperty("PLATFORM_NAME");
    protected static final int PLATFORM_VERSION_CODE = ConfigLoader.getIntProperty("PLATFORM_VERSION");
    protected static final int APPIUM_PORT = ConfigLoader.getIntProperty("APPIUM_PORT");
    protected static final int NEW_COMMAND_TIMEOUT = ConfigLoader.getIntProperty("NEW_COMMAND_TIMEOUT");

    @BeforeClass
    public void setUp() {
        // Настройка опций для Appium UiAutomator2
        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName(DEVICE_NAME);
        options.setPlatformName(PLATFORM_NAME);
        options.setPlatformVersion(String.valueOf(PLATFORM_VERSION_CODE));
        options.setAppPackage(APP_PACKAGE);
        options.setAppActivity(APP_ACTIVITY);
        options.setAutomationName(ConfigLoader.getProperty("AUTOMATION_NAME", "UiAutomator2"));
        options.setNoReset(ConfigLoader.getBooleanProperty("NO_RESET", false));
        options.setNewCommandTimeout(Duration.ofSeconds(NEW_COMMAND_TIMEOUT));
        options.setAutoGrantPermissions(ConfigLoader.getBooleanProperty("AUTO_GRANT_PERMISSIONS", true));

        // Запуск Appium Server
        AppiumServiceBuilder builder = new AppiumServiceBuilder();
        builder.usingPort(APPIUM_PORT);
        appiumService = AppiumDriverLocalService.buildService(builder);
        if (appiumService != null) {
            appiumService.start();
        }

        try {
            driver = new AndroidDriver(
                    new URL("http://localhost:" + APPIUM_PORT + "/wd/hub"),
                    options
            );
        } catch (Exception e) {
            System.err.println("Warning: Could not connect to Appium. Tests will be skipped.");
            System.err.println("Make sure Appium server is running and Android emulator is active.");
            e.printStackTrace();
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        if (appiumService != null && appiumService.isRunning()) {
            appiumService.stop();
        }
    }

    /**
     * Проверка что драйвер инициализирован.
     */
    protected boolean isDriverAvailable() {
        return driver != null;
    }

    /**
     * Ожидание появления элемента по ресурсу.
     */
    protected void waitForElement(String resourceId, long timeoutSeconds) {
        if (driver == null) return;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(ExpectedConditions.presenceOfElementLocated(org.openqa.selenium.By.id(resourceId)));
    }

    /**
     * Скриншот текущей страницы.
     */
    protected void takeScreenshot(String name) {
        if (driver == null) return;
        try {
            java.nio.file.Path screenshotPath = java.nio.file.Paths.get("target/screenshots/");
            java.nio.file.Files.createDirectories(screenshotPath);
            java.nio.file.Path path = screenshotPath.resolve(name + ".png");
            byte[] screenshot = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            java.nio.file.Files.write(path, screenshot);
        } catch (Exception e) {
            System.err.println("Failed to take screenshot: " + e.getMessage());
        }
    }
}

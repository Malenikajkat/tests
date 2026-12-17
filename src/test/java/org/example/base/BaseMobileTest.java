package org.example.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.example.utils.ConfigLoader;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import org.testng.Assert;
import org.testng.SkipException;

import java.net.URL;
import java.time.Duration;

/**
 * Базовый класс для мобильных тестов Wikipedia.
 * Инициализирует Appium Driver и настраивает сессии.
 * Параметры конфигурации читаются из config.properties.
 *
 * Важно: Appium Server запускается автоматически из кода (AppiumDriverLocalService).
 * Также можно запустить вручную: appium (в отдельной консоли).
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
        // --no-reset: не сбрасывать приложение между запусками
        // Это сохраняет состояние (пройденный onboarding) и ускоряет тесты
        options.setNoReset(true);
        options.setNewCommandTimeout(Duration.ofSeconds(NEW_COMMAND_TIMEOUT));
        options.setAutoGrantPermissions(ConfigLoader.getBooleanProperty("AUTO_GRANT_PERMISSIONS", true));
        // Указываем путь к APK если задан
        String apkPath = ConfigLoader.getProperty("APK_PATH", "");
        if (!apkPath.isEmpty()) {
            options.setApp(apkPath);
        }

        // Запуск Appium Server автоматически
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
            // После подключения — обработать onboarding если он есть
            dismissOnboardingIfNeeded();
        } catch (Exception e) {
            System.err.println("Warning: Could not connect to Appium. Tests will be skipped.");
            System.err.println("Make sure Appium server is running and Android emulator is active.");
            e.printStackTrace();
        }
    }

    /**
     * Закрыть экран onboarding если он отображается.
     * Ищет кнопки "Done", "Next", "Skip" по тексту или accessibilityId.
     */
    private void dismissOnboardingIfNeeded() {
        if (driver == null) return;

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        try {
            // Ждём появления любого элемента onboarding
            wait.until(driver1 -> {
                try {
                    // Проверяем наличие элементов onboarding
                    return driver1.findElements(By.className("android.widget.Button")).size() > 0
                            || driver1.findElements(By.className("android.widget.TextView")).size() > 5;
                } catch (Exception e) {
                    return false;
                }
            });

            // Ищем кнопки "Done", "Next", "Skip", "Get Started" — по тексту
            java.util.List<org.openqa.selenium.WebElement> buttons =
                    driver.findElements(By.className("android.widget.Button"));
            for (org.openqa.selenium.WebElement btn : buttons) {
                String text = btn.getText().trim().toLowerCase();
                if (text.equals("done") || text.equals("next") || text.equals("skip")
                        || text.equals("get started") || text.equals("продолжить")
                        || text.equals("готово") || text.equals("далее")) {
                    btn.click();
                    // Ждём обновления экрана
                    wait.until(driver1 -> {
                        try {
                            return driver1.findElements(
                                    By.id("org.wikipedia:id/search_container_search")).size() > 0;
                        } catch (Exception e) {
                            return false;
                        }
                    });
                    return;
                }
            }

            // Если кнопки не найдены — ищем TextView с текстом кнопки
            java.util.List<org.openqa.selenium.WebElement> textViews =
                    driver.findElements(By.className("android.widget.TextView"));
            for (org.openqa.selenium.WebElement tv : textViews) {
                String text = tv.getText().trim().toLowerCase();
                if (text.equals("done") || text.equals("next") || text.equals("skip")
                        || text.equals("get started") || text.equals("продолжить")
                        || text.equals("готово") || text.equals("далее")) {
                    tv.click();
                    wait.until(driver1 -> {
                        try {
                            return driver1.findElements(
                                    By.id("org.wikipedia:id/search_container_search")).size() > 0;
                        } catch (Exception e) {
                            return false;
                        }
                    });
                    return;
                }
            }

        } catch (Exception e) {
            // Onboarding не найден или уже пройден — продолжаем
            System.out.println("Onboarding not found or already dismissed.");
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
     * Бросает SkipException если драйвер не доступен.
     * Используется в тестах для корректного пропуска при отсутствии эмулятора.
     *
     * @throws SkipException если driver == null
     */
    protected void ensureDriverAvailable() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста. "
                    + "Убедитесь что Appium сервер запущен и эмулятор Android активен.");
        }
    }

    /**
     * Создание WebDriverWait с таймаутом по умолчанию (30 сек).
     */
    protected WebDriverWait createDefaultWait() {
        return new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    /**
     * Создание WebDriverWait с указанным таймаутом.
     */
    protected WebDriverWait createWait(int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    /**
     * Ожидание загрузки главного экрана Wikipedia.
     * Ждёт появления строки поиска или списка элементов.
     */
    protected void waitForMainScreenLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(driver1 -> {
            try {
                return driver1.findElements(
                        By.id("org.wikipedia:id/search_container_search")).size() > 0
                        || driver1.findElements(By.className("android.widget.TextView")).size() > 5;
            } catch (Exception e) {
                return false;
            }
        });
    }

    /**
     * Ожидание появления элемента по ресурсу.
     */
    protected void waitForElement(String resourceId, long timeoutSeconds) {
        if (driver == null) return;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(ExpectedConditions.presenceOfElementLocated(
                org.openqa.selenium.By.id(resourceId)));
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

package org.example.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.example.utils.ConfigLoader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import org.testng.SkipException;

import java.net.URL;
import java.time.Duration;

/**
 * Базовый класс для мобильных тестов Wikipedia.
 * Инициализирует Appium Driver и настраивает сессии.
 * Параметры конфигурации читаются из config.properties.
 *
 * Appium Server запускается автоматически через AppiumDriverLocalService
 * в методе @BeforeClass setUp(). Порт берётся из config.properties (APPIUM_PORT).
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
        // reset: сбрасывать приложение между запусками
        // Это гарантирует, что onboarding будет появляться каждый раз,
        // а обработка в dismissOnboardingIfNeeded() делает тесты воспроизводимыми
        options.setNoReset(false);
        options.setNewCommandTimeout(Duration.ofSeconds(NEW_COMMAND_TIMEOUT));
        options.setAutoGrantPermissions(ConfigLoader.getBooleanProperty("AUTO_GRANT_PERMISSIONS", true));
        // Указываем путь к APK если задан
        String apkPath = ConfigLoader.getProperty("APK_PATH", "");
        if (!apkPath.isEmpty()) {
            options.setApp(apkPath);
        }

        // Запуск Appium Server на порту из config.properties
        AppiumServiceBuilder builder = new AppiumServiceBuilder();
        builder.usingPort(APPIUM_PORT);
        appiumService = AppiumDriverLocalService.buildService(builder);
        appiumService.start();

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
     * Программный пропуск onboarding-экрана.
     * Алгоритм (стабильный, без xpath):
     * 1. Ждём search_container_search (главный экран) — если появился, onboarding пройден
     * 2. Ищем кнопки пропуска по accessibilityId (MobileBy.accessibilityId)
     * 3. Если accessibilityId не найден — ищем по тексту в TextView
     * 4. Нажатая кнопка → ждём search_container_search
     * 5. Максимум 5 попыток (на случай многостраничного onboarding)
     * 6. Если ничего не помогло — navigate().back()
     */
    protected void dismissOnboardingIfNeeded() {
        if (driver == null) return;

        WebDriverWait fastWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Шаг 1: Проверяем, не появился ли сразу главный экран
        try {
            fastWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("org.wikipedia:id/search_container_search")));
            System.out.println("Main screen detected — onboarding already dismissed.");
            return;
        } catch (Exception e) {
            // search_container_search не найден — возможно onboarding, продолжаем
        }

        // Шаг 2: Ищем и нажимаем кнопки onboarding (максимум 5 экранов)
        for (int i = 0; i < 5; i++) {
            try {
                boolean buttonFound = false;

                // Ищем кнопки по accessibilityId (MobileBy — Appium-специфичный метод)
                String[] onboardingTexts = {"skip", "next", "done", "get started",
                        "продолжить", "готово", "далее"};

                for (String text : onboardingTexts) {
                    try {
                        // accessibilityId — надёжный способ для Appium
                        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(
                                io.appium.java_client.MobileBy.accessibilityId(text)));
                        btn.click();
                        buttonFound = true;
                        System.out.println("Onboarding button '" + text + "' clicked via accessibilityId.");
                        break;
                    } catch (Exception ex) {
                        // accessibilityId не найден — пробуем следующий
                    }
                }

                // Если accessibilityId не сработал — ищем по тексту в TextView (без xpath)
                if (!buttonFound) {
                    java.util.List<org.openqa.selenium.WebElement> textViews =
                            driver.findElements(By.className("android.widget.TextView"));
                    for (org.openqa.selenium.WebElement tv : textViews) {
                        String text = tv.getText().trim().toLowerCase();
                        for (String onboardingText : onboardingTexts) {
                            if (text.equals(onboardingText)) {
                                tv.click();
                                buttonFound = true;
                                System.out.println("Onboarding button '" + text + "' clicked via text.");
                                break;
                            }
                        }
                        if (buttonFound) break;
                    }
                }

                if (!buttonFound) {
                    // Кнопок onboarding не найдено — пробуем navigate().back()
                    try {
                        driver.navigate().back();
                        System.out.println("Onboarding: navigate().back() pressed.");
                    } catch (Exception ex) {
                        // Ignore
                    }
                }

                // Ждём появления search_container_search после нажатия
                try {
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("org.wikipedia:id/search_container_search")));
                    System.out.println("Onboarding dismissed on attempt " + (i + 1) + ".");
                    return;
                } catch (Exception ex) {
                    // search_container_search не появился — возможно, ещё один экран onboarding
                    // Используем явное ожидание вместо Thread.sleep
                    new WebDriverWait(driver, Duration.ofSeconds(1)).until(
                            d -> d.findElements(By.id("org.wikipedia:id/search_container_search")).size() > 0
                                    || d.findElements(By.className("android.widget.TextView")).size() > 0);
                }

            } catch (Exception e) {
                System.out.println("Onboarding attempt " + (i + 1) + " failed: " + e.getMessage());
                // Используем явное ожидание вместо Thread.sleep
                try {
                    new WebDriverWait(driver, Duration.ofSeconds(1)).until(
                            d -> d.findElements(By.id("org.wikipedia:id/search_container_search")).size() > 0
                                    || d.findElements(By.className("android.widget.TextView")).size() > 0);
                } catch (Exception ex) {
                    // Ignore
                }
            }
        }

        // Шаг 3: Финальная проверка — если search_container_search так и не появился,
        // пробуем navigate().back() ещё раз
        try {
            for (int i = 0; i < 3; i++) {
                driver.navigate().back();
                // Используем явное ожидание вместо Thread.sleep
                new WebDriverWait(driver, Duration.ofSeconds(1)).until(
                        d -> d.findElements(By.id("org.wikipedia:id/search_container_search")).size() > 0
                                || d.findElements(By.className("android.widget.TextView")).size() > 0);
                try {
                    fastWait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("org.wikipedia:id/search_container_search")));
                    System.out.println("Onboarding dismissed via back button.");
                    return;
                } catch (Exception ex) {
                    // Continue
                }
            }
        } catch (Exception e) {
            // Ignore
        }

        // Шаг 4: Если ничего не помогло — всё равно ждём main screen и продолжаем
        System.out.println("Warning: Could not dismiss onboarding. Tests will check main screen.");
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

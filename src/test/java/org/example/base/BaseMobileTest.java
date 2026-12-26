package org.example.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.example.utils.ConfigLoader;
import org.example.pages.mobile.MobileLocators;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * Базовый класс для мобильных тестов Wikipedia.
 * Инициализирует Appium Driver и настраивает сессии.
 * Все параметры читаются из config.properties.
 *
 * Appium Server запускается автоматически через AppiumDriverLocalService
 * в методе @BeforeClass setUp(). Порт берётся из config.properties.
 * Если основной порт занят — используется резервный.
 *
 * Cross-platform: работает на Windows, macOS, Linux.
 */
public class BaseMobileTest {

    private static final Logger log = LoggerFactory.getLogger(BaseMobileTest.class);

    protected AndroidDriver driver;
    protected AppiumDriverLocalService appiumService;

    // Флаг: если true — мобильное окружение недоступно, тесты пропускаются
    protected static boolean mobileSetupFailed = false;

    // Параметры для Wikipedia Android app — читаются из config.properties
    protected static final String APP_PACKAGE = ConfigLoader.getProperty("APP_PACKAGE");
    protected static final String APP_ACTIVITY = ConfigLoader.getProperty("APP_ACTIVITY");
    protected static final String DEVICE_NAME = ConfigLoader.getProperty("DEVICE_NAME");
    protected static final String PLATFORM_NAME = ConfigLoader.getProperty("PLATFORM_NAME");
    protected static final int PLATFORM_VERSION_CODE = ConfigLoader.getIntProperty("PLATFORM_VERSION");
    protected static final int APPIUM_PORT = ConfigLoader.getIntProperty("APPIUM_PORT");
    protected static final int ADDITIONAL_APPIUM_PORT = ConfigLoader.getIntProperty("ADDITIONAL_APPIUM_PORT", 4724);
    protected static final String AVD_NAME = ConfigLoader.getProperty("AVD_NAME", "android13-wiki");
    protected static final String APK_URL = ConfigLoader.getProperty("APK_URL", "https://f-droid.org/packages/org.wikipedia");
    protected static final int NEW_COMMAND_TIMEOUT = ConfigLoader.getIntProperty("NEW_COMMAND_TIMEOUT");

    /**
     * Запустить adb-команду кросс-платформенно.
     * На Windows: cmd /c adb <args>
     * На macOS/Linux: adb <args>
     */
    private static Process adbCommand(String... args) throws Exception {
        String os = System.getProperty("os.name").toLowerCase();
        String cmd;
        if (os.contains("win")) {
            cmd = "cmd";
        } else {
            cmd = "adb";
        }
        String[] command;
        if (os.contains("win")) {
            command = new String[args.length + 2];
            command[0] = cmd;
            command[1] = "/c";
            System.arraycopy(args, 0, command, 2, args.length);
        } else {
            command = new String[args.length + 1];
            command[0] = cmd;
            System.arraycopy(args, 0, command, 1, args.length);
        }
        return Runtime.getRuntime().exec(command);
    }

    @BeforeClass
    public void setUp() {
        log.info("=== Starting mobile test setup ===");
        log.info("AVD: {}, Device: {}, Platform: {}, Package: {}", AVD_NAME, DEVICE_NAME, PLATFORM_NAME, APP_PACKAGE);

        // Шаг 1: Проверка эмулятора
        checkEmulatorAvailable();
        if (mobileSetupFailed) return;

        // Шаг 2: Проверка APK
        checkApkInstalled();
        if (mobileSetupFailed) return;

        // Шаг 2.5: Проверка версии APK
        checkApkVersion();
        if (mobileSetupFailed) return;

        // Шаг 3: Запуск Appium Server (с fallback-портом)
        int actualPort = startAppiumServer();
        if (mobileSetupFailed) return;

        // Шаг 4: Создание драйвера
        createDriver(actualPort);
        if (mobileSetupFailed) return;

        // Шаг 5: Обработка onboarding
        dismissOnboardingIfNeeded();

        log.info("Mobile test setup completed on port {}", actualPort);
    }

    /**
     * Проверка запущенного эмулятора через adb devices.
     */
    private boolean checkEmulatorAvailable() {
        log.info("Checking emulator availability...");
        try {
            Process process = adbCommand("devices");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            boolean emulatorFound = false;
            while ((line = reader.readLine()) != null) {
                if (line.trim().endsWith("device") && !line.trim().equals("List of devices attached")) {
                    emulatorFound = true;
                    log.info("Emulator detected: {}", line.trim());
                    break;
                }
            }
            reader.close();

            if (!emulatorFound) {
                log.warn("Emulator not found. Attempting to start AVD: {}", AVD_NAME);
                try {
                    Process startProcess = Runtime.getRuntime()
                            .exec(new String[]{"emulator", "-avd", AVD_NAME});
                    log.info("Emulator start command executed. Waiting for boot...");

                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
                    // Ожидание загрузки эмулятора (driver ещё не инициализирован)
                    int bootAttempts = 0;
                    boolean emulatorBooted = false;
                    while (bootAttempts < 60 && !emulatorBooted) {
                        try {
                            Thread.sleep(1000);
                            if (checkEmulatorFound()) {
                                emulatorBooted = true;
                            }
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                        bootAttempts++;
                    }
                    if (!emulatorBooted) {
                        log.error("Emulator did not boot within 60 seconds");
                    }
                } catch (Exception ex) {
                    log.error("Failed to start emulator: {}", ex.getMessage());
                }

                if (!checkEmulatorFound()) {
                    log.warn("Emulator not available. Mobile tests will be SKIPPED.");
                    mobileSetupFailed = true;
                    return false;
                }
            }
        } catch (Exception e) {
            log.error("Failed to check emulator: {}", e.getMessage());
            mobileSetupFailed = true;
            return false;
        }
        return true;
    }

    /**
     * Проверить наличие эмулятора через adb devices.
     */
    private boolean checkEmulatorFound() {
        try {
            Process process = adbCommand("devices");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().endsWith("device") && !line.trim().equals("List of devices attached")) {
                    reader.close();
                    return true;
                }
            }
            reader.close();
        } catch (Exception e) {
            log.debug("Error checking emulator: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Проверка установки Wikipedia APK через adb shell pm list packages.
     * Если APK не установлен — устанавливает флаг mobileSetupFailed и возвращает false.
     */
    private boolean checkApkInstalled() {
        log.info("Checking if {} is installed...", APP_PACKAGE);
        try {
            Process process = adbCommand("shell", "pm", "list", "packages", APP_PACKAGE);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String output = reader.readLine();
            reader.close();

            if (output == null || !output.contains(APP_PACKAGE)) {
                log.warn("APK {} not installed. Mobile tests will be SKIPPED.", APP_PACKAGE);
                mobileSetupFailed = true;
                return false;
            }
            log.info("{} is installed.", APP_PACKAGE);
        } catch (Exception e) {
            log.error("Failed to check APK installation: {}", e.getMessage());
            mobileSetupFailed = true;
            return false;
        }
        return true;
    }

    /**
     * Проверка версии установленного Wikipedia APK.
     * Если версия не совпадает — предупреждение, но тесты продолжают работать
     * (Page Object содержат fallback-локаторы для разных версий).
     */
    private void checkApkVersion() {
        boolean versionCheckEnabled = ConfigLoader.getBooleanProperty("APK_VERSION_CHECK", true);
        String expectedVersion = ConfigLoader.getProperty("APK_VERSION", "0.12.0");

        if (!versionCheckEnabled) {
            log.info("APK version check is disabled — skipping.");
            return;
        }

        log.info("Checking APK version (expected: {})...", expectedVersion);
        try {
            Process process = adbCommand("shell", "pm", "dump", APP_PACKAGE
                    + " | findstr versionName");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String output = reader.readLine();
            reader.close();

            if (output == null || !output.contains("versionName=")) {
                log.warn("Could not determine APK version — continuing with tests.");
                return;
            }

            // Парсим versionName=X.Y.Z
            int versionStart = output.indexOf("versionName=") + 12;
            String installedVersion = output.substring(versionStart).trim();
            log.info("Installed APK version: {}", installedVersion);

            if (!installedVersion.equals(expectedVersion)) {
                log.warn("APK version mismatch: installed={}, expected={}. " +
                                "Tests use fallback locators and may work, but results may vary.",
                        installedVersion, expectedVersion);
                // Не бросаем исключение — тесты продолжат работу с fallback-локаторами
            } else {
                log.info("APK version {} matches expected {}. Tests optimized.", installedVersion, expectedVersion);
            }
        } catch (Exception e) {
            log.warn("Failed to check APK version: {}. Continuing with tests.", e.getMessage());
            // Не устанавливаем mobileSetupFailed — тесты могут работать
        }
    }

    /**
     * Запуск Appium Server с fallback-портом.
     * Если основной порт занят — проверяет через HTTP-запрос и пробует резервный.
     *
     * @return порт, на котором успешно стартовал Appium Server, или -1 при ошибке
     */
    private int startAppiumServer() {
        int[] ports = {APPIUM_PORT, ADDITIONAL_APPIUM_PORT};
        boolean started = false;
        int actualPort = APPIUM_PORT;

        for (int port : ports) {
            log.info("Trying to start Appium Server on port {}...", port);

            // Проверяем, не занят ли порт (если это не первый порт)
            if (port != APPIUM_PORT && isPortInUse(port)) {
                log.warn("Port {} is in use, trying next port...", port);
                continue;
            }

            try {
                AppiumServiceBuilder builder = new AppiumServiceBuilder();
                builder.usingPort(port);
                appiumService = AppiumDriverLocalService.buildService(builder);
                appiumService.start();

                // Явная проверка: если сервер не поднялся — пробуем следующий порт
                if (!appiumService.isRunning()) {
                    log.warn("Appium Server did not start on port {}", port);
                    if (appiumService != null) {
                        appiumService.stop();
                    }
                    continue;
                }

                log.info("Appium Server started and verified on port {}", port);
                started = true;
                actualPort = port;
                break;
            } catch (Exception e) {
                log.warn("Failed to start Appium on port {}: {}", port, e.getMessage());
                if (appiumService != null && appiumService.isRunning()) {
                    appiumService.stop();
                }
            }
        }

        if (!started) {
            log.warn("Appium Server not available on ports {} or {}. Mobile tests will be SKIPPED.",
                    APPIUM_PORT, ADDITIONAL_APPIUM_PORT);
            mobileSetupFailed = true;
            return -1;
        }
        return actualPort;
    }

    /**
     * Проверка занятости порта через HTTP-запрос к Appium.
     */
    private boolean isPortInUse(int port) {
        try {
            URL url = new URL("http://localhost:" + port + "/status");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(1000);
            conn.connect();
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            // Если получили 200 — порт занят Appium
            return responseCode == 200;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Создание AndroidDriver с настройками UiAutomator2.
     * Использует actualPort, на котором реально стартовал Appium Server.
     */
    private void createDriver(int actualPort) {
        if (actualPort < 0) return;

        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName(DEVICE_NAME);
        options.setPlatformName(PLATFORM_NAME);
        options.setPlatformVersion(String.valueOf(PLATFORM_VERSION_CODE));
        options.setAppPackage(APP_PACKAGE);
        options.setAppActivity(APP_ACTIVITY);
        options.setAutomationName(ConfigLoader.getProperty("AUTOMATION_NAME", "UiAutomator2"));
        options.setNoReset(false);
        options.setNewCommandTimeout(Duration.ofSeconds(NEW_COMMAND_TIMEOUT));
        options.setAutoGrantPermissions(ConfigLoader.getBooleanProperty("AUTO_GRANT_PERMISSIONS", true));

        String apkPath = ConfigLoader.getProperty("APK_PATH", "");
        if (!apkPath.isEmpty()) {
            options.setApp(apkPath);
        }

        try {
            driver = new AndroidDriver(
                    new URL("http://localhost:" + actualPort),
                    options
            );
            log.info("AndroidDriver connected successfully on port {}", actualPort);
        } catch (Exception e) {
            log.error("Failed to create AndroidDriver on port {}: {}", actualPort, e.getMessage());
            if (appiumService != null && appiumService.isRunning()) {
                appiumService.stop();
            }
            mobileSetupFailed = true;
        }
    }

    /**
     * Программный пропуск onboarding-экрана.
     */
    protected void dismissOnboardingIfNeeded() {
        if (driver == null) return;

        log.info("Checking for onboarding screens...");

        // Шаг 1: Проверяем, не появился ли сразу главный экран
        if (isMainScreenVisible(Duration.ofSeconds(5))) {
            log.info("Main screen detected — onboarding already dismissed.");
            return;
        }

        // Шаг 2: Пробуем локаторы onboarding из MobileLocators
        if (tryClickOnboardingByLocator()) {
            log.info("Onboarding dismissed via locator.");
            return;
        }

        // Шаг 3: Ищем и нажимаем кнопки onboarding по тексту (максимум 5 экранов)
        for (int i = 0; i < 5; i++) {
            if (tryClickOnboardingButton()) {
                log.info("Onboarding dismissed on attempt {}.", i + 1);
                return;
            }
            tryBackNavigation();
            waitForContentUpdate(Duration.ofSeconds(1));
        }

        // Шаг 4: Финальная попытка через navigate().back()
        for (int i = 0; i < 3; i++) {
            tryBackNavigation();
            waitForContentUpdate(Duration.ofSeconds(1));
            if (isMainScreenVisible(Duration.ofSeconds(5))) {
                log.info("Onboarding dismissed via back button.");
                return;
            }
        }

        log.warn("Could not dismiss onboarding. Tests will check main screen.");
    }

    /**
     * Пробуем нажать кнопки onboarding по стабильным локаторам из MobileLocators.
     */
    private boolean tryClickOnboardingByLocator() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String[] locatorFields = {"ONBOARDING_SKIP", "ONBOARDING_GET_STARTED", "ONBOARDING_NEXT", "ONBOARDING_DONE"};
        for (String fieldName : locatorFields) {
            try {
                By locator = getOnboardingLocator(fieldName);
                WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(locator));
                btn.click();
                log.info("Onboarding button '{}' clicked via locator.", fieldName);
                waitForContentUpdate(Duration.ofSeconds(2));
                if (isMainScreenVisible(Duration.ofSeconds(3))) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }

    /**
     * Получить By-локатор по имени поля.
     */
    private By getOnboardingLocator(String fieldName) {
        try {
            java.lang.reflect.Field field = MobileLocators.class.getField(fieldName);
            return (By) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get locator: " + fieldName, e);
        }
    }

    /**
     * Тексты кнопок onboarding.
     */
    private static final String[] ONBOARDING_TEXTS = {
            "skip", "next", "done", "get started",
            "продолжить", "готово", "далее"
    };

    /**
     * Ищет и нажимает кнопку onboarding по accessibilityId или тексту.
     */
    private boolean tryClickOnboardingButton() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 1. Ищем по accessibilityId (By.id)
        for (String text : ONBOARDING_TEXTS) {
            try {
                WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.id(text)));
                btn.click();
                log.info("Onboarding button '{}' clicked via accessibilityId.", text);
                return true;
            } catch (Exception ex) {
                // accessibilityId не найден — пробуем следующий
            }
        }

        // 2. Ищем по тексту в TextView (без xpath)
        List<WebElement> textViews = driver.findElements(MobileLocators.TEXT_VIEW);
        for (WebElement tv : textViews) {
            String text = tv.getText().trim().toLowerCase();
            for (String onboardingText : ONBOARDING_TEXTS) {
                if (text.equals(onboardingText)) {
                    tv.click();
                    log.info("Onboarding button '{}' clicked via text.", text);
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Нажимает navigate().back() с логированием.
     */
    private void tryBackNavigation() {
        try {
            driver.pressKey(new KeyEvent(AndroidKey.BACK));
            log.debug("Onboarding: KeyEvent BACK pressed.");
        } catch (Exception ex) {
            try {
                driver.navigate().back();
                log.debug("Onboarding: navigate().back() pressed.");
            } catch (Exception ex2) {
                // Ignore
            }
        }
    }

    /**
     * Ожидание обновления контента после действия.
     */
    private void waitForContentUpdate(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(
                    d -> d.findElements(MobileLocators.SEARCH_CONTAINER).size() > 0
                            || d.findElements(MobileLocators.TEXT_VIEW).size() > 0);
        } catch (Exception e) {
            // Ignore
        }
    }

    @AfterClass
    public void tearDown() {
        log.info("=== Starting mobile test teardown ===");
        if (driver != null) {
            driver.quit();
            log.info("Driver quit.");
        }
        if (appiumService != null && appiumService.isRunning()) {
            appiumService.stop();
            log.info("Appium Server stopped.");
        }
        log.info("=== Mobile test teardown completed ===");
    }

    /**
     * Проверка что драйвер инициализирован.
     */
    protected boolean isDriverAvailable() {
        return driver != null;
    }

    /**
     * Проверяет доступность Appium/эмулятора и бросает SkipException для graceful skip.
     */
    protected void ensureDriverAvailable() {
        if (!isDriverAvailable() || mobileSetupFailed) {
            throw new SkipException(
                    "Mobile environment not available (emulator/Appium/APK). Skipping mobile tests.\n" +
                            "To run: 1) emulator -avd " + AVD_NAME + "   2) adb install org.wikipedia.apk   3) mvn test -DsuiteXmlFile=testng-mobile.xml");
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
     */
    protected void waitForMainScreenLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(driver1 -> {
            try {
                // Fallback-стратегии для разных версий APK
                if (driver1.findElements(MobileLocators.SEARCH_CONTAINER).size() > 0) return true;
                if (driver1.findElements(MobileLocators.SEARCH_CONTAINER_FALLBACK).size() > 0) return true;
                if (driver1.findElements(MobileLocators.MAIN_CONTAINER).size() > 0) return true;
                return driver1.findElements(MobileLocators.TEXT_VIEW).size() > 5;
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
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id(resourceId)));
    }

    /**
     * Скриншот текущей страницы.
     */
    protected void takeScreenshot(String name) {
        if (driver == null) return;
        try {
            Path screenshotPath = Path.of("target/screenshots/");
            Files.createDirectories(screenshotPath);
            Path path = screenshotPath.resolve(name + ".png");
            byte[] screenshot = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
            Files.write(path, screenshot);
            log.info("Screenshot saved: {}", path);
        } catch (Exception e) {
            log.error("Failed to take screenshot: {}", e.getMessage());
        }
    }

    /**
     * Перезапустить Appium Server.
     */
    protected void restartAppiumService() {
        if (appiumService != null && appiumService.isRunning()) {
            appiumService.stop();
        }
        AppiumServiceBuilder builder = new AppiumServiceBuilder();
        builder.usingPort(APPIUM_PORT);
        appiumService = AppiumDriverLocalService.buildService(builder);
        appiumService.start();
    }

    /**
     * Проверяет видимость главного экрана с fallback-локаторами.
     */
    private boolean isMainScreenVisible(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(
                    ExpectedConditions.visibilityOfElementLocated(MobileLocators.SEARCH_CONTAINER));
            return true;
        } catch (Exception e) {
            // Fallback: проверяем MAIN_CONTAINER
            try {
                new WebDriverWait(driver, Duration.ofSeconds(3)).until(
                        ExpectedConditions.visibilityOfElementLocated(MobileLocators.MAIN_CONTAINER));
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }
}

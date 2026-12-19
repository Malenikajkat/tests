package org.example.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.example.utils.ConfigLoader;
import org.example.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.PageFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;

/**
 * Базовый класс для веб-тестов. Инициализирует и закрывает WebDriver.
 * Параметры конфигурации читаются из config.properties.
 */
public class BaseWebTest {

    protected WebDriver driver;
    protected WaitUtils waitUtils;

    protected static final String BASE_URL = ConfigLoader.getProperty("BASE_URL");
    // Таймауты для сетевых операций — quotes.toscrape.com может отвечать 5–10 с
    protected static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(
            ConfigLoader.getIntProperty("PAGE_LOAD_TIMEOUT"));
    protected static final Duration COMMAND_TIMEOUT = Duration.ofSeconds(
            ConfigLoader.getIntProperty("DEFAULT_TIMEOUT"));

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--lang=en_US");
        // Указываем путь к Chrome, если он установлен не в стандартную директорию
        options.setBinary(findChromeBinary());
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        // Явные таймауты для сетевых операций
        driver.manage().timeouts().pageLoadTimeout(PAGE_LOAD_TIMEOUT);
        driver.manage().timeouts().implicitlyWait(COMMAND_TIMEOUT);
        waitUtils = new WaitUtils(driver);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Переход на базовый URL сайта.
     */
    protected void goToHomePage() {
        driver.get(BASE_URL);
        // Ждём загрузки основного контента — цитат
        try {
            waitUtils.waitForElementLocated(By.cssSelector(".quote"));
        } catch (Exception e) {
            // Если цитаты не найдены, пробуем ждать заголовка
            waitUtils.waitForPageLoaded();
        }
    }

    /**
     * Инициализация Page Object через PageFactory.
     */
    protected <T> T initPage(Class<T> pageClass) {
        return PageFactory.initElements(driver, pageClass);
    }

    /**
     * Находит бинарный файл Chrome в стандартных директориях Windows.
     * Возвращает null, если Chrome не найден (WebDriverManager определит автоматически).
     */
    private static String findChromeBinary() {
        // Приоритет 1: переменная окружения
        String envPath = System.getenv("CHROME_PATH");
        if (envPath != null && Files.exists(Paths.get(envPath))) {
            return envPath;
        }

        // Приоритет 2: стандартные пути установки Chrome на Windows
        String[] commonPaths = {
            "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
            "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
            "C:\\Users\\Default\\AppData\\Local\\Google\\Chrome\\Application\\chrome.exe",
            "C:\\Users\\malen\\AppData\\Local\\Google\\Chrome\\Application\\chrome.exe"
        };

        for (String path : commonPaths) {
            if (Files.exists(Paths.get(path))) {
                return path;
            }
        }

        // Приоритет 3: ищем Chrome в профиле текущего пользователя
        String username = System.getenv("USERNAME");
        if (username != null) {
            String userChromePath = "C:\\Users\\" + username
                + "\\AppData\\Local\\Google\\Chrome\\Application\\chrome.exe";
            if (Files.exists(Paths.get(userChromePath))) {
                return userChromePath;
            }
        }

        return null;
    }
}

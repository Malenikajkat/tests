package org.example.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.example.utils.ConfigLoader;
import org.example.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.PageFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

/**
 * Базовый класс для веб-тестов. Инициализирует и закрывает WebDriver.
 * Параметры конфигурации читаются из config.properties.
 */
public class BaseWebTest {

    protected WebDriver driver;
    protected WaitUtils waitUtils;

    protected static final String BASE_URL = ConfigLoader.getProperty("BASE_URL");

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--lang=en_US");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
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
        waitUtils.waitForPageLoaded();
    }

    /**
     * Инициализация Page Object через PageFactory.
     */
    protected <T> T initPage(Class<T> pageClass) {
        return PageFactory.initElements(driver, pageClass);
    }
}

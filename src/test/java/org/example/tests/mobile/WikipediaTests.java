package org.example.tests.mobile;

import org.example.base.BaseMobileTest;
import org.example.pages.mobile.WikipediaHomePage;
import org.example.pages.mobile.WikipediaSearchPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Тесты для Android-приложения Wikipedia.
 * Используют Appium для автоматизации мобильного интерфейса.
 *
 * Тестовые сценарии:
 * 1. Проверка загрузки главного экрана
 * 2. Параметризованный поиск (Java, Python, Google) через @DataProvider
 * 3. Прокрутка главной страницы с проверкой конкретного элемента
 * 4. Проверка заголовка открытой статьи
 * 5. Прокрутка до конкретного элемента "Featured article"
 * 6. Смена языка на русский, поиск "Космос", проверка результата
 */
public class WikipediaTests extends BaseMobileTest {

    /**
     * После каждого метода — скриншот при падении и возврат на главный экран.
     */
    @AfterMethod
    public void takeScreenshotOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && isDriverAvailable()) {
            String testName = result.getName();
            takeScreenshot("failure_" + testName);
        }
        // Возвращаемся на главный экран после каждого теста
        if (isDriverAvailable()) {
            try {
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
                for (int i = 0; i < 5; i++) {
                    try {
                        driver.findElement(By.id("org.wikipedia:id/search_container_search"));
                        break; // Главный экран найден
                    } catch (Exception e) {
                        driver.navigate().back();
                        wait.until(ExpectedConditions.visibilityOfElementLocated(
                                By.id("org.wikipedia:id/search_container_search")));
                    }
                }
            } catch (Exception e) {
                System.err.println("Could not return to home screen after test: " + e.getMessage());
            }
        }
    }

    /**
     * DataProvider для параметризации поиска по трём ключевым запросам.
     * Покрывает три разных сценария поиска: Java, Python, Google.
     */
    @DataProvider(name = "searchQueries")
    public Object[][] searchQueriesProvider() {
        return new Object[][]{
                {"Java", "java"},
                {"Python", "python"},
                {"Google", "google"}
        };
    }

    /**
     * Тест М1: Проверка что главный экран Wikipedia загружается.
     * Сценарий: Запустить приложение -> Проверить что главный экран отображается.
     */
    @Test(priority = 1, enabled = true)
    public void testWikipediaHomePageLoads() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста. "
                    + "Убедитесь что Appium сервер запущен и эмулятор Android активен.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        wait.until(driver1 -> {
            try {
                return driver1.findElements(By.className("android.widget.TextView")).size() > 3;
            } catch (Exception e) {
                return false;
            }
        });

        WikipediaHomePage homePage = new WikipediaHomePage(driver);
        boolean isLoaded = homePage.isHomePageLoaded();

        Assert.assertTrue(isLoaded, "Главный экран Wikipedia должен загрузиться");
    }

    /**
     * Тест М2: Параметризованный поиск по трём запросам (Java, Python, Google).
     * Сценарий: Открыть Wikipedia -> Найти статью -> Проверить что заголовок содержит ключевое слово.
     *
     * @param query поисковый запрос
     * @param expectedInTitle подстрока, которая должна быть в заголовке (в нижнем регистре)
     */
    @Test(priority = 2, enabled = true,
            dataProvider = "searchQueries", dataProviderClass = WikipediaTests.class)
    public void testSearchWithDataProvider(String query, String expectedInTitle) {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        waitForMainScreenLoaded(wait);

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search(query);

        wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

        searchPage.openFirstArticle();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("org.wikipedia:id/search_src_text")));

        String articleTitle = searchPage.getCurrentArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым для запроса '" + query + "'");
        Assert.assertTrue(articleTitle.toLowerCase().contains(expectedInTitle),
                "Заголовок статьи должен содержать '" + expectedInTitle
                        + "', получено: " + articleTitle);

        // Возвращаемся на главную
        searchPage.pressBack();
        wait.until(driver1 -> {
            try {
                return driver1.findElements(
                        By.id("org.wikipedia:id/search_container_search")).size() > 0;
            } catch (Exception e) {
                return false;
            }
        });
    }

    /**
     * Тест М3: Прокрутка главной страницы с проверкой конкретного элемента.
     * Сценарий: Открыть Wikipedia -> Прокрутить -> Проверить наличие "Today's featured article".
     */
    @Test(priority = 3, enabled = true)
    public void testScrollHomePage() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Ждём загрузки
        wait.until(driver1 -> {
            try {
                return driver1.findElements(By.className("android.widget.TextView")).size() > 3;
            } catch (Exception e) {
                return false;
            }
        });

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Получаем заголовки до прокрутки
        java.util.List<String> titlesBefore = homePage.getArticleTitles();
        Assert.assertTrue(!titlesBefore.isEmpty(),
                "На главной странице должны быть заголовки до прокрутки");

        // Прокручиваем и проверяем наличие конкретного элемента
        boolean featuredFound = homePage.scrollToElement("Today's featured article");
        Assert.assertTrue(featuredFound,
                "Элемент 'Today's featured article' должен быть найден после прокрутки");

        // Дополнительная проверка: элемент должен быть в видимом списке текстов
        boolean visibleInList = homePage.isElementVisible("Today's featured article");
        Assert.assertTrue(visibleInList,
                "Элемент 'Today's featured article' должен быть видим в списке текстов");

        // Прокручиваем ещё раз
        homePage.scrollDown();

        // Получаем заголовки после прокрутки и проверяем что они не пустые
        java.util.List<String> titlesAfter = homePage.getArticleTitles();
        Assert.assertTrue(!titlesAfter.isEmpty(),
                "Заголовки должны быть получены после прокрутки");
        Assert.assertTrue(titlesAfter.size() >= titlesBefore.size(),
                "После прокрутки должно быть не меньше заголовков, чем до");
    }

    /**
     * Тест М4: Проверка заголовка открытой статьи.
     * Сценарий: Открыть Wikipedia -> Найти "Java" -> Открыть -> Проверить заголовок.
     */
    @Test(priority = 4, enabled = true)
    public void testArticleTitleCheck() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        waitForMainScreenLoaded(wait);

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search("Java");

        wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

        searchPage.openFirstArticle();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("org.wikipedia:id/search_src_text")));

        String articleTitle = searchPage.getCurrentArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым");
        Assert.assertTrue(articleTitle.toLowerCase().contains("java"),
                "Заголовок статьи должен содержать 'Java', получено: " + articleTitle);

        searchPage.pressBack();
    }

    /**
     * Тест М5: Прокрутка до конкретного элемента с проверкой его наличия.
     * Сценарий: Открыть Wikipedia -> Прокрутить до "Featured article" -> Проверить.
     */
    @Test(priority = 5, enabled = true)
    public void testScrollToElement() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        waitForMainScreenLoaded(wait);

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        boolean elementFound = homePage.scrollToElement("Featured article");

        Assert.assertTrue(elementFound,
                "Элемент 'Featured article' должен быть найден после прокрутки");
    }

    /**
     * Тест М6: Смена языка и проверка поиска на выбранном языке.
     * Сценарий: Открыть настройки -> Переключить язык на русский -> Поиск "Космос" -> Проверить.
     */
    @Test(priority = 6, enabled = true)
    public void testLanguageChange() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        waitForMainScreenLoaded(wait);

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        String originalLanguage = detectCurrentLanguage();

        try {
            homePage.openLanguageSettings();
            homePage.selectLanguage("Русский");

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("org.wikipedia:id/search_container_search")));

            homePage.openSearch();
            WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
            searchPage.search("Космос");

            wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

            searchPage.openFirstArticle();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.id("org.wikipedia:id/search_src_text")));

            String articleTitle = searchPage.getCurrentArticleTitle();

            Assert.assertFalse(articleTitle.isEmpty(),
                    "Заголовок статьи на русском языке не должен быть пустым");

        } finally {
            try {
                homePage.openLanguageSettings();
                homePage.selectLanguage(originalLanguage);
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.id("org.wikipedia:id/search_container_search")));
            } catch (Exception e) {
                System.err.println("Could not restore original language: " + e.getMessage());
            }
        }
    }

    /**
     * Определение текущего языка Wikipedia.
     */
    private String detectCurrentLanguage() {
        try {
            java.util.List<org.openqa.selenium.WebElement> textViews =
                    driver.findElements(By.className("android.widget.TextView"));
            for (org.openqa.selenium.WebElement el : textViews) {
                String text = el.getText().trim();
                if (text.contains("Wikipedia") || text.length() > 10) {
                    if (text.matches(".*[\\u0400-\\u04FF].*")) {
                        return "Русский";
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Could not detect language: " + e.getMessage());
        }
        return "English";
    }

    /**
     * Ожидание загрузки главного экрана Wikipedia.
     */
    private void waitForMainScreenLoaded(WebDriverWait wait) {
        wait.until(driver1 -> {
            try {
                return driver1.findElements(By.id("org.wikipedia:id/search_container_search")).size() > 0
                        || driver1.findElements(By.className("android.widget.TextView")).size() > 5;
            } catch (Exception e) {
                return false;
            }
        });
    }
}

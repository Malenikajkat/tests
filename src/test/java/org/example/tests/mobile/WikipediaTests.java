package org.example.tests.mobile;

import org.example.base.BaseMobileTest;
import org.example.pages.mobile.WikipediaArticlePage;
import org.example.pages.mobile.WikipediaHomePage;
import org.example.pages.mobile.WikipediaSearchPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Тесты для Android-приложения Wikipedia.
 * Используют Appium для автоматизации мобильного интерфейса.
 *
 * Тестовые сценарии:
 * 1. Проверка загрузки главного экрана
 * 2. Параметризованный поиск (Java, Python, Google) через @DataProvider
 * 3. Прокрутка главной страницы с проверкой конкретного элемента
 * 4. Проверка заголовка открытой статьи
 * 5. Прокрутка до "Featured article" + проверка видимого текста статьи через getText()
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
                for (int i = 0; i < 5; i++) {
                    try {
                        driver.findElement(By.id("org.wikipedia:id/search_container_search"));
                        break;
                    } catch (Exception e) {
                        driver.navigate().back();
                        new WebDriverWait(driver, Duration.ofSeconds(15)).until(
                                ExpectedConditions.visibilityOfElementLocated(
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
     * Сценарий: Запустить приложение -> Дождаться search_container_search -> Проверить.
     *
     * Onboarding обрабатывается в BaseMobileTest.setUp() через dismissOnboardingIfNeeded().
     * Этот тест проверяет, что главный экран доступен.
     */
    @Test(priority = 1, enabled = true)
    public void testWikipediaHomePageLoads() {
        ensureDriverAvailable();

        // Ждём появления search_container_search — надёжный индикатор главного экрана
        WebDriverWait wait = createDefaultWait();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("org.wikipedia:id/search_container_search")));

        // Дополнительная проверка: на главной должны быть элементы
        List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
        Assert.assertTrue(textViews.size() > 3,
                "На главной странице должны быть элементы, найдено: " + textViews.size());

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
        ensureDriverAvailable();

        waitForMainScreenLoaded();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search(query);

        WebDriverWait wait = createDefaultWait();
        wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

        searchPage.openFirstArticle();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("org.wikipedia:id/search_src_text")));

        // Используем WikipediaArticlePage для получения заголовка статьи
        WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);
        String articleTitle = articlePage.getArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым для запроса '" + query + "'");
        Assert.assertTrue(articleTitle.toLowerCase().contains(expectedInTitle),
                "Заголовок статьи должен содержать '" + expectedInTitle
                        + "', получено: " + articleTitle);

        // Возвращаемся на главную
        searchPage.pressBack();
        wait.until(driver1 ->
                driver1.findElements(By.id("org.wikipedia:id/search_container_search")).size() > 0
        );
    }

    /**
     * Тест М3: Прокрутка главной страницы с проверкой конкретного элемента.
     * Сценарий: Открыть Wikipedia -> Прокрутить -> Проверить наличие "Today's featured article".
     */
    @Test(priority = 3, enabled = true)
    public void testScrollHomePage() {
        ensureDriverAvailable();

        WebDriverWait wait = createDefaultWait();
        wait.until(driver1 ->
                driver1.findElements(By.className("android.widget.TextView")).size() > 3
        );

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Получаем заголовки до прокрутки
        List<String> titlesBefore = homePage.getArticleTitles();
        Assert.assertTrue(titlesBefore.size() > 0,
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
        List<String> titlesAfter = homePage.getArticleTitles();
        Assert.assertTrue(titlesAfter.size() > 0,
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
        ensureDriverAvailable();

        waitForMainScreenLoaded();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search("Java");

        WebDriverWait wait = createDefaultWait();
        wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

        searchPage.openFirstArticle();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("org.wikipedia:id/search_src_text")));

        // Используем WikipediaArticlePage для получения заголовка статьи
        WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);
        String articleTitle = articlePage.getArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым");
        Assert.assertTrue(articleTitle.toLowerCase().contains("java"),
                "Заголовок статьи должен содержать 'Java', получено: " + articleTitle);

        articlePage.pressBack();
    }

    /**
     * Тест М5: Прокрутка до "Featured article" и проверка видимого текста статьи.
     * Сценарий: Открыть Wikipedia -> Прокрутить до "Featured article" -> Открыть первую статью ->
     *           Проверить что виден текст статьи (первые слова) через getText().
     * Отличие от testScrollHomePage: проверяем не сам факт прокрутки, а контент статьи.
     */
    @Test(priority = 5, enabled = true)
    public void testScrollToElementAndVerifyText() {
        ensureDriverAvailable();

        waitForMainScreenLoaded();

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Прокручиваем до элемента "Featured article"
        boolean elementFound = homePage.scrollToElement("Featured article");
        Assert.assertTrue(elementFound,
                "Элемент 'Featured article' должен быть найден после прокрутки");

        // После прокрутки ищем видимые TextView с текстом (первые слова статьи)
        WebDriverWait wait = createDefaultWait();
        wait.until(driver1 -> {
            try {
                List<WebElement> textViews = driver1.findElements(By.className("android.widget.TextView"));
                for (WebElement tv : textViews) {
                    String text = tv.getText().trim();
                    // Проверяем что элемент имеет осмысленную длину (не просто заголовок)
                    if (text.length() > 50) {
                        return true;
                    }
                }
                return false;
            } catch (Exception e) {
                return false;
            }
        });

        // Получаем видимый текст и проверяем что он не пустой
        List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
        boolean foundSubstantialText = false;
        for (WebElement tv : textViews) {
            String text = tv.getText().trim();
            if (text.length() > 50) {
                foundSubstantialText = true;
                System.out.println("[testScrollToElementAndVerifyText] Found text (" + text.length() + " chars): " + text.substring(0, Math.min(80, text.length())));
                break;
            }
        }

        Assert.assertTrue(foundSubstantialText,
                "После прокрутки до 'Featured article' должен быть виден текст статьи (getText() > 50 символов)");
    }

    /**
     * Тест М6: Смена языка и проверка поиска на выбранном языке.
     * Сценарий: Открыть настройки -> Переключить язык на русский -> Поиск "Космос" -> Проверить.
     */
    @Test(priority = 6, enabled = true)
    public void testLanguageChange() {
        ensureDriverAvailable();

        waitForMainScreenLoaded();

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        String originalLanguage = detectCurrentLanguage();

        try {
            homePage.openLanguageSettings();
            homePage.selectLanguage("Русский");

            WebDriverWait wait = createDefaultWait();
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("org.wikipedia:id/search_container_search")));

            homePage.openSearch();
            WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
            searchPage.search("Космос");

            wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

            searchPage.openFirstArticle();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.id("org.wikipedia:id/search_src_text")));

            // Используем WikipediaArticlePage для получения заголовка статьи
            WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);
            String articleTitle = articlePage.getArticleTitle();

            Assert.assertFalse(articleTitle.isEmpty(),
                    "Заголовок статьи на русском языке не должен быть пустым");

        } finally {
            try {
                homePage.openLanguageSettings();
                homePage.selectLanguage(originalLanguage);
                WebDriverWait wait = createDefaultWait();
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
            List<WebElement> textViews = driver.findElements(By.className("android.widget.TextView"));
            for (WebElement el : textViews) {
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
}

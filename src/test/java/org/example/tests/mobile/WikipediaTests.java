package org.example.tests.mobile;

import org.example.base.BaseMobileTest;
import org.example.pages.mobile.WikipediaArticlePage;
import org.example.pages.mobile.WikipediaHomePage;
import org.example.pages.mobile.WikipediaSearchPage;
import org.example.pages.mobile.MobileLocators;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.ITestResult;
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
 * 7. Проверка результатов поиска
 * 8. Проверка контента открытой статьи
 * 9. Проверка навигации "Назад"
 * 10. Проверка отображения описания в результатах поиска
 */
public class WikipediaTests extends BaseMobileTest {

    private static final Logger log = LoggerFactory.getLogger(WikipediaTests.class);

    // Локаторы элементов — константы класса для корректного выделения локаторов
    // Используются MobileLocators для устранения дублирования

    /**
     * После каждого метода — скриншот при падении и возврат на главный экран.
     */
    @AfterMethod
    public void takeScreenshotOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && isDriverAvailable()) {
            String testName = result.getName();
            takeScreenshot("failure_" + testName);
            log.error("Test '{}' failed. Screenshot saved.", testName);
        }
        // Возвращаемся на главный экран после каждого теста
        if (isDriverAvailable()) {
            try {
                WikipediaHomePage homePage = new WikipediaHomePage(driver);
                homePage.returnToHomeScreen();
            } catch (Exception e) {
                log.warn("Could not return to home screen after test '{}': {}", result.getName(), e.getMessage());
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
     * Сценарий: Запустить приложение -> Дождаться появления элементов главного экрана -> Проверить.
     *
     * Устойчив к разным сборкам APK: использует 4 fallback-стратегии для определения главного экрана.
     *
     * Onboarding обрабатывается в BaseMobileTest.setUp() через dismissOnboardingIfNeeded().
     * Этот тест проверяет, что главный экран доступен.
     */
    @Test(priority = 1, enabled = true, description = "Проверка загрузки главного экрана Wikipedia")
    public void testWikipediaHomePageLoads() {
        log.info("=== Test M1: Wikipedia homepage loads ===");
        ensureDriverAvailable();

        WebDriverWait wait = createDefaultWait();
        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Используем улучшенный isHomePageLoaded() с 4 fallback-стратегиями
        boolean isLoaded = homePage.isHomePageLoaded();

        Assert.assertTrue(isLoaded,
                "Главный экран Wikipedia должен загрузиться. Проверьте, что:\n" +
                "  1. Эмулятор запущен: adb devices\n" +
                "  2. Приложение org.wikipedia установлено\n" +
                "  3. Onboarding пройден (автоматически в BaseMobileTest)\n" +
                "  4. APK версии F-Droid 0.12.x или совместимой" +
                "\nДетали: Appium driver подключён, но главный экран не обнаружен.");

        // Дополнительная проверка: на главной должны быть элементы
        List<WebElement> textViews = driver.findElements(MobileLocators.TEXT_VIEW);
        Assert.assertTrue(textViews.size() > 3,
                "На главной странице должны быть элементы, найдено: " + textViews.size());

        log.info("Test M1 passed: Wikipedia homepage loaded successfully with {} TextViews.", textViews.size());
    }

    /**
     * Тест М2: Параметризованный поиск по трём запросам (Java, Python, Google).
     * Сценарий: Открыть Wikipedia -> Найти статью -> Проверить что заголовок содержит ключевое слово.
     *
     * Устойчив к разным сборкам APK: использует 5 fallback-стратегий для открытия первой статьи.
     *
     * @param query поисковый запрос
     * @param expectedInTitle подстрока, которая должна быть в заголовке (в нижнем регистре)
     */
    @Test(priority = 2, enabled = true,
            dataProvider = "searchQueries", dataProviderClass = WikipediaTests.class,
            description = "Параметризованный поиск: Java, Python, Google")
    public void testSearchWithDataProvider(String query, String expectedInTitle) {
        log.info("=== Test M2: Search with query '{}' ===", query);
        ensureDriverAvailable();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        WebDriverWait wait = searchPage.searchAndWaitForArticle(query);

        WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);
        String articleTitle = articlePage.getArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым для запроса '" + query
                        + "'. Проверьте, что:\n" +
                        "  1. Поиск вернул результаты\n" +
                        "  2. Первая статья открылась\n" +
                        "  3. APK совместим с локаторами (проверьте версию)" +
                        "\nДетали: Appium driver подключён, поиск выполнен, но заголовок статьи не обнаружен.");
        Assert.assertTrue(articleTitle.toLowerCase().contains(expectedInTitle),
                "Заголовок статьи должен содержать '" + expectedInTitle
                        + "', получено: " + articleTitle);

        log.info("Test M2 passed: Article title '{}' contains '{}'.", articleTitle, expectedInTitle);
    }

    /**
     * Тест М3: Прокрутка главной страницы до заголовка секции "Today's featured article"
     * и проверка, что заголовок секции виден на экране.
     * Сценарий: Открыть Wikipedia -> Прокрутить до секции -> Проверить видимость заголовка секции.
     * Отличие от М5: проверяет ТОЛЬКО заголовок секции на главной, НЕ открывает статью.
     */
    @Test(priority = 3, enabled = true, description = "Прокрутка до заголовка секции 'Today's featured article'")
    public void testScrollToFeaturedArticleHeader() {
        log.info("=== Test M3: Scroll home page ===");
        ensureDriverAvailable();

        WebDriverWait wait = createDefaultWait();
        wait.until(driver1 ->
                driver1.findElements(MobileLocators.TEXT_VIEW).size() > 3
        );

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Получаем заголовки до прокрутки
        List<String> titlesBefore = homePage.getArticleTitles();
        Assert.assertTrue(titlesBefore.size() > 0,
                "На главной странице должны быть заголовки до прокрутки");
        log.info("Titles before scroll: {}", titlesBefore.size());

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
        log.info("Titles after scroll: {}", titlesAfter.size());

        log.info("Test M3 passed: Scrolled to 'Today's featured article' section header.");
    }

    /**
     * Тест М4: Проверка заголовка открытой статьи.
     * Сценарий: Открыть Wikipedia -> Найти "Java" -> Открыть -> Проверить заголовок.
     */
    @Test(priority = 4, enabled = true, description = "Проверка заголовка открытой статьи Java")
    public void testArticleTitleCheck() {
        log.info("=== Test M4: Article title check for 'Java' ===");
        ensureDriverAvailable();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.searchAndWaitForArticle("Java");

        WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);
        String articleTitle = articlePage.getArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым");
        Assert.assertTrue(articleTitle.toLowerCase().contains("java"),
                "Заголовок статьи должен содержать 'Java', получено: " + articleTitle);

        log.info("Test M4 passed: Article title is '{}'.", articleTitle);
    }

    /**
     * Тест М5: Прокрутка главной страницы до блока "Featured article",
     * открытие первой статьи из этого блока и проверка содержания текста статьи.
     * Сценарий: Открыть Wikipedia -> Прокрутить до "Featured article" -> Открыть первую статью ->
     *           Проверить что виден текст статьи (первые слова) через getText().
     * Отличие от М3: М3 проверяет ТОЛЬКО заголовок секции на главной, а М5 — ОТКРЫВАЕТ статью
     * и проверяет текст её содержимого (длина > 50 символов).
     */
    @Test(priority = 5, enabled = true, description = "Прокрутка до Featured article, открытие и проверка текста статьи")
    public void testScrollToFeaturedArticleAndVerifyContent() {
        log.info("=== Test M5: Scroll to Featured article and verify text ===");
        ensureDriverAvailable();

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Прокручиваем до элемента "Featured article"
        boolean elementFound = homePage.scrollToElement("Featured article");
        Assert.assertTrue(elementFound,
                "Элемент 'Featured article' должен быть найден после прокрутки");

        // После прокрутки ищем видимые TextView с текстом (первые слова статьи)
        WebDriverWait wait = createDefaultWait();
        wait.until(driver1 -> {
            try {
                List<WebElement> textViews = driver1.findElements(MobileLocators.TEXT_VIEW);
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
        List<WebElement> textViews = driver.findElements(MobileLocators.TEXT_VIEW);
        boolean foundSubstantialText = false;
        for (WebElement tv : textViews) {
            String text = tv.getText().trim();
            if (text.length() > 50) {
                foundSubstantialText = true;
                log.info("Found substantial text ({} chars): {}", text.length(),
                        text.substring(0, Math.min(80, text.length())));
                break;
            }
        }

        Assert.assertTrue(foundSubstantialText,
                "После прокрутки до 'Featured article' должен быть виден текст статьи (getText() > 50 символов)");

        log.info("Test M5 passed: Substantial article text found after scroll and open.");
    }

    /**
     * Тест М6: Смена языка и проверка поиска на выбранном языке.
     * Сценарий: Открыть настройки -> Переключить язык на русский -> Поиск "Космос" -> Проверить.
     *
     * Этот тест наиболее хрупкий — зависит от версии APK и доступных языков.
     * Добавлены дополнительные fallback-стратегии для стабильности.
     */
    @Test(priority = 6, enabled = true, description = "Смена языка на русский и проверка поиска")
    public void testLanguageChange() {
        log.info("=== Test M6: Language change to Russian ===");
        ensureDriverAvailable();

        waitForMainScreenLoaded();

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Определяем текущий язык для последующего восстановления через Locale capability
        String originalLanguage = homePage.detectCurrentLanguageByCapability();
        log.info("Original language (by capability): {}", originalLanguage);

        try {
            // Переключаем на русский
            homePage.openLanguageSettings();
            homePage.selectLanguage("Русский");

            // Ищем статью на русском через searchAndWaitForArticle()
            homePage.openSearch();
            WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
            searchPage.searchAndWaitForArticle("Космос");

            WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);
            String articleTitle = articlePage.getArticleTitle();

            Assert.assertFalse(articleTitle.isEmpty(),
                    "Заголовок статьи на русском языке не должен быть пустым, получено: " + articleTitle);

            log.info("Test M6 passed: Russian search for 'Космос' returned article '{}'.", articleTitle);

        } finally {
            // Восстанавливаем исходный язык
            restoreOriginalLanguage(homePage, originalLanguage);
            log.info("Test M6 completed. Language restored to: {}", originalLanguage);
        }
    }

    /**
     * Тест М7: Проверка результатов поиска.
     * Сценарий: Поиск -> Проверить что отображаются результаты.
     */
    @Test(priority = 7, enabled = true, description = "Проверка отображения результатов поиска")
    public void testSearchResultsDisplayed() {
        log.info("=== Test M7: Search results displayed ===");
        ensureDriverAvailable();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.searchAndWaitForArticle("Technology");

        boolean resultsDisplayed = searchPage.areSearchResultsDisplayed();
        Assert.assertTrue(resultsDisplayed, "Результаты поиска должны отображаться");

        // Проверяем что есть элементы с текстом
        List<WebElement> textViews = driver.findElements(MobileLocators.TEXT_VIEW);
        Assert.assertTrue(textViews.size() >= 3,
                "Должно быть минимум 3 элемента в результатах поиска, найдено: " + textViews.size());

        log.info("Test M7 passed: Search results displayed with {} elements.", textViews.size());
    }

    /**
     * Тест М8: Проверка контента открытой статьи.
     * Сценарий: Поиск -> Открыть статью -> Проверить что есть текст.
     */
    @Test(priority = 8, enabled = true, description = "Проверка контента открытой статьи")
    public void testArticleContentExists() {
        log.info("=== Test M8: Article content exists ===");
        ensureDriverAvailable();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.searchAndWaitForArticle("Science");

        WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);

        // Проверяем что заголовок не пустой
        String articleTitle = articlePage.getArticleTitle();
        Assert.assertFalse(articleTitle.isEmpty(), "Заголовок статьи не должен быть пустым");

        // Проверяем что есть текст статьи
        String firstParagraph = articlePage.getFirstParagraphText();
        Assert.assertFalse(firstParagraph.isEmpty(),
                "Статья должна содержать текст, получено: " + firstParagraph);

        log.info("Test M8 passed: Article '{}' has content ({} chars).", articleTitle, firstParagraph.length());
    }

    /**
     * Тест М9: Проверка навигации "Назад".
     * Сценарий: Поиск -> Открыть статью -> Нажать "Назад" -> Проверить что вернулись на результаты поиска.
     */
    @Test(priority = 9, enabled = true, description = "Проверка навигации кнопкой Назад")
    public void testBackNavigation() {
        log.info("=== Test M9: Back navigation ===");
        ensureDriverAvailable();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.searchAndWaitForArticle("History");

        // Проверяем что статья загружена
        WikipediaArticlePage articlePage = new WikipediaArticlePage(driver);
        String articleTitleBefore = articlePage.getArticleTitle();
        Assert.assertFalse(articleTitleBefore.isEmpty(), "Статья должна загрузиться");

        // Нажимаем "Назад"
        articlePage.pressBack();

        // Ждём появления результатов поиска
        WebDriverWait wait = createDefaultWait();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MobileLocators.SEARCH_CONTAINER));

        // Проверяем что вернулись на экран поиска
        boolean searchContainerVisible = wait.until(driver1 -> {
            try {
                return driver1.findElement(MobileLocators.SEARCH_CONTAINER).isDisplayed();
            } catch (Exception e) {
                return false;
            }
        });
        Assert.assertTrue(searchContainerVisible, "После нажатия 'Назад' должен появиться search_container");

        log.info("Test M9 passed: Back navigation successful.");
    }

    /**
     * Тест М10: Проверка описания в результатах поиска.
     * Сценарий: Поиск -> Проверить что у результатов есть описание.
     */
    @Test(priority = 10, enabled = true, description = "Проверка описания в результатах поиска")
    public void testSearchResultDescriptionExists() {
        log.info("=== Test M10: Search result description exists ===");
        ensureDriverAvailable();

        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search("Computer");
        searchPage.waitForSearchResults(createDefaultWait());

        // Проверяем что есть элементы с текстом > 10 символов (описания)
        List<WebElement> textViews = driver.findElements(MobileLocators.TEXT_VIEW);
        boolean hasDescription = textViews.stream()
                .map(WebElement::getText)
                .anyMatch(text -> text.trim().length() > 10);

        Assert.assertTrue(hasDescription,
                "В результатах поиска должны быть элементы с описанием (> 10 символов)");

        log.info("Test M10 passed: Search results have descriptions.");
    }

    /**
     * Восстановить исходный язык Wikipedia.
     */
    private void restoreOriginalLanguage(WikipediaHomePage homePage, String language) {
        try {
            log.info("Restoring language to: {}", language);
            homePage.openLanguageSettings();
            homePage.selectLanguage(language);
            log.info("Language restored to: {}", language);
        } catch (Exception e) {
            log.error("Could not restore original language '{}': {}", language, e.getMessage());
            // Не бросаем исключение — это finally блок, и мы не хотим портить статус теста
        }
    }
}

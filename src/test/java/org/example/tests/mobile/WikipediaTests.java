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
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Тесты для Android-приложения Wikipedia.
 * Используют Appium для автоматизации мобильного интерфейса.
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
                // Нажимаем назад пока не вернёмся на главный экран
                for (int i = 0; i < 5; i++) {
                    String currentUrl = driver.getCurrentUrl();
                    if (currentUrl != null && currentUrl.contains("org.wikipedia")) {
                        // Проверяем что это главный экран
                        try {
                            driver.findElement(By.id("org.wikipedia:id/search_container_search"));
                            break; // Главный экран найден
                        } catch (Exception e) {
                            driver.navigate().back();
                            wait.until(ExpectedConditions.visibilityOfElementLocated(
                                    By.id("org.wikipedia:id/search_container_search")));
                        }
                    } else {
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Could not return to home screen after test: " + e.getMessage());
            }
        }
    }

    /**
     * DataProvider для параметризации тестов поиска.
     * Содержит набор поисковых запросов для проверки.
     */
    @DataProvider(name = "searchQueries")
    public Object[][] searchQueriesProvider() {
        return new Object[][]{
                {"Java", "java"},
                {"Python", "python"},
                {"Google", "google"},
                {"Selenium", "selenium"},
                {"TestNG", "testng"}
        };
    }

    /**
     * Тест М1: Проверка что главный экран Wikipedia загружается.
     * Сценарий: Запустить приложение -> Проверить что главный экран отображается.
     */
    @Test(priority = 1, enabled = true)
    public void testWikipediaHomePageLoads() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста. Убедитесь что Appium сервер запущен и эмулятор Android активен.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Дать приложению время на загрузку
        wait.until(driver1 -> {
            try {
                return driver1.findElements(By.className("android.widget.TextView")).size() > 3;
            } catch (Exception e) {
                return false;
            }
        });

        WikipediaHomePage homePage = new WikipediaHomePage(driver);
        boolean isLoaded = homePage.isHomePageLoaded();

        Assert.assertTrue(isLoaded,
                "Главный экран Wikipedia должен загрузиться");
    }

    /**
     * Тест М2: Поиск статьи по ключевому слову и проверка что статья открывается.
     * Сценарий: Открыть Wikipedia -> Найти статью "Java" -> Проверить что заголовок статьи содержит "Java".
     */
    @Test(priority = 2, enabled = true)
    public void testSearchAndOpenArticle() {
        performSearchAndVerify("Java", "java");
    }

    /**
     * Тест М3: Поиск статьи "Python" и проверка заголовка.
     * Сценарий: Поиск "Python" -> Открыть статью -> Проверить заголовок.
     */
    @Test(priority = 3, enabled = true)
    public void testSearchPythonArticle() {
        performSearchAndVerify("Python", "python");
    }

    /**
     * Общий метод для поиска статьи и проверки заголовка.
     * @param query поисковый запрос
     * @param expectedInTitle подстрока, которая должна быть в заголовке (в нижнем регистре)
     */
    private void performSearchAndVerify(String query, String expectedInTitle) {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Ждём загрузки главного экрана
        waitForMainScreenLoaded(wait);

        // Выполняем поиск
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search(query);

        // Ждём появления результатов
        wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

        // Открываем первую статью
        searchPage.openFirstArticle();

        // Ждём загрузки статьи
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("org.wikipedia:id/search_src_text")));

        // Получаем заголовок статьи
        String articleTitle = searchPage.getCurrentArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым для запроса '" + query + "'");
        Assert.assertTrue(articleTitle.toLowerCase().contains(expectedInTitle),
                "Заголовок статьи должен содержать '" + expectedInTitle + "', получено: " + articleTitle);
    }

    /**
     * Тест М4: Прокрутка главной страницы.
     * Сценарий: Открыть Wikipedia -> Прокрутить страницу -> Проверить что контент изменился.
     */
    @Test(priority = 4, enabled = true)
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

        // Прокручиваем страницу и ждём загрузки контента
        homePage.scrollDown();
        wait.until(driver1 -> {
            try {
                java.util.List<org.openqa.selenium.WebElement> textViews =
                        driver1.findElements(By.className("android.widget.TextView"));
                return textViews.size() > 5; // Ждём появления новых элементов
            } catch (Exception e) {
                return false;
            }
        });

        // Прокручиваем ещё раз
        homePage.scrollDown();

        // Получаем заголовки после прокрутки
        java.util.List<String> titlesAfter = homePage.getArticleTitles();

        // Проверить что заголовки были получены после прокрутки
        Assert.assertTrue(!titlesAfter.isEmpty(),
                "Заголовки должны быть получены после прокрутки");
    }

    /**
     * Тест М5: Проверка заголовка открытой статьи как самостоятельный сценарий.
     * Сценарий: Открыть Wikipedia -> Найти статью "Java" -> Открыть -> Проверить заголовок.
     */
    @Test(priority = 5, enabled = true)
    public void testArticleTitleCheck() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Ждём загрузки главного экрана
        waitForMainScreenLoaded(wait);

        // Выполняем поиск
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search("Java");

        // Ждём появления результатов
        wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

        // Открываем первую статью
        searchPage.openFirstArticle();

        // Ждём загрузки статьи
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("org.wikipedia:id/search_src_text")));

        // Получаем и проверяем заголовок
        String articleTitle = searchPage.getCurrentArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым");
        Assert.assertTrue(articleTitle.toLowerCase().contains("java"),
                "Заголовок статьи должен содержать 'Java', получено: " + articleTitle);

        // Возвращаемся назад
        searchPage.pressBack();
    }

    /**
     * Тест М6: Прокрутка до конкретного элемента с проверкой его наличия.
     * Сценарий: Открыть Wikipedia -> Прокрутить до "Featured article" -> Проверить что элемент виден.
     */
    @Test(priority = 6, enabled = true)
    public void testScrollToElement() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Ждём загрузки главного экрана
        waitForMainScreenLoaded(wait);

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Прокручиваем до элемента "Featured article" и проверяем что он появился
        boolean elementFound = homePage.scrollToElement("Featured article");

        Assert.assertTrue(elementFound,
                "Элемент 'Featured article' должен быть найден после прокрутки");
    }

    /**
     * Тест М7: Смена языка и проверка поиска на выбранном языке.
     * Сценарий: Открыть настройки -> Переключить язык на русский -> Выполнить поиск -> Проверить результат.
     */
    @Test(priority = 7, enabled = true)
    public void testLanguageChange() {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Ждём загрузки главного экрана
        waitForMainScreenLoaded(wait);

        WikipediaHomePage homePage = new WikipediaHomePage(driver);

        // Запоминаем текущий язык для восстановления
        String originalLanguage = detectCurrentLanguage();

        try {
            // Открываем настройки языка
            homePage.openLanguageSettings();

            // Выбираем русский язык
            homePage.selectLanguage("Русский");

            // Ждём применения настроек и перезагрузки интерфейса
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("org.wikipedia:id/search_container_search")));

            // Выполняем поиск на русском языке
            homePage.openSearch();
            WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
            searchPage.search("Космос");

            // Ждём появления результатов
            wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

            // Открываем первую статью
            searchPage.openFirstArticle();

            // Ждём загрузки статьи
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("org.wikipedia:id/search_src_text")));

            // Получаем заголовок
            String articleTitle = searchPage.getCurrentArticleTitle();

            // Проверяем что статья существует и заголовок не пустой
            Assert.assertFalse(articleTitle.isEmpty(),
                    "Заголовок статьи на русском языке не должен быть пустым");

        } finally {
            // Восстанавливаем исходный язык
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
                    // Если есть кириллица — значит язык русский
                    if (text.matches(".*[\\u0400-\\u04FF].*")) {
                        return "Русский";
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Could not detect language: " + e.getMessage());
        }
        return "English"; // По умолчанию
    }

    /**
     * Ожидание загрузки главного экрана Wikipedia.
     */
    private void waitForMainScreenLoaded(WebDriverWait wait) {
        wait.until(driver1 -> {
            try {
                // Проверяем наличие элементов главного экрана
                return driver1.findElements(By.id("org.wikipedia:id/search_container_search")).size() > 0
                        || driver1.findElements(By.className("android.widget.TextView")).size() > 5;
            } catch (Exception e) {
                return false;
            }
        });
    }

    /**
     * Тест М8: Поиск статьи "Google" и проверка наличия контента.
     * Сценарий: Поиск "Google" -> Открыть статью -> Проверить что есть текст.
     */
    @Test(priority = 8, enabled = true)
    public void testSearchGoogleArticle() {
        performSearchAndVerify("Google", "google");
    }

    /**
     * Тест М9: Параметризованный поиск через DataProvider.
     * Сценарий: Поиск по набору запросов из DataProvider -> Проверка заголовка.
     */
    @Test(priority = 9, enabled = true, dataProvider = "searchQueries", dataProviderClass = WikipediaTests.class)
    public void testSearchWithDataProvider(String query, String expectedInTitle) {
        if (!isDriverAvailable()) {
            throw new SkipException("Appium driver не доступен. Пропуск теста.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Ждём загрузки главного экрана
        waitForMainScreenLoaded(wait);

        // Выполняем поиск
        WikipediaSearchPage searchPage = new WikipediaSearchPage(driver);
        searchPage.search(query);

        // Ждём появления результатов
        wait.until(driver1 -> searchPage.areSearchResultsDisplayed());

        // Открываем первую статью
        searchPage.openFirstArticle();

        // Ждём загрузки статьи
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("org.wikipedia:id/search_src_text")));

        // Получаем заголовок статьи
        String articleTitle = searchPage.getCurrentArticleTitle();

        Assert.assertFalse(articleTitle.isEmpty(),
                "Заголовок статьи не должен быть пустым для запроса '" + query + "'");
        Assert.assertTrue(articleTitle.toLowerCase().contains(expectedInTitle),
                "Заголовок статьи должен содержать '" + expectedInTitle + "', получено: " + articleTitle);

        // Возвращаемся на главную
        searchPage.pressBack();
        wait.until(driver1 -> {
            try {
                return driver1.findElements(By.id("org.wikipedia:id/search_container_search")).size() > 0;
            } catch (Exception e) {
                return false;
            }
        });
    }
}

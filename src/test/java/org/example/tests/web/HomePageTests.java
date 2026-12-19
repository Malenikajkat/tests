package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.AuthorPage;
import org.example.pages.web.HomePage;
import org.example.pages.web.SearchPage;
import org.example.pages.web.TagPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Тесты для главной страницы quotes.toscrape.com.
 * Проверяют отображение цитат, авторов, тегов и навигацию.
 */
public class HomePageTests extends BaseWebTest {

    /**
     * Переход на главную перед каждым тестом для изоляции.
     */
    @BeforeMethod
    public void goToHomeBeforeMethod() {
        goToHomePage();
    }

    @AfterMethod
    public void goToHomeAfterMethod() {
        if (driver != null) {
            goToHomePage();
        }
    }

    /**
     * Тест 1: Проверка что главная страница загружается и отображает цитаты.
     * Сценарий: Открыть главную страницу -> Проверить наличие цитат.
     */
    @Test(priority = 1)
    public void testHomePageDisplaysQuotes() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        Assert.assertTrue(homePage.areQuotesDisplayed(),
                "Цитаты не отображаются на главной странице");
        Assert.assertTrue(homePage.getQuotesCount() > 0,
                "Количество цитат должно быть больше 0");
    }

    /**
     * Тест 2: Проверка что на странице отображаются корректные авторы.
     * Сценарий: Открыть главную -> Проверить что у каждой цитаты есть автор.
     */
    @Test(priority = 2)
    public void testHomePageDisplaysAuthors() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        List<String> authors = homePage.getAllAuthors();
        Assert.assertFalse(authors.isEmpty(),
                "Список авторов не должен быть пустым");

        for (String author : authors) {
            Assert.assertFalse(author.isBlank(),
                    "Имя автора не должно быть пустым: " + author);
        }
    }

    /**
     * Тест 3: Проверка что теги отображаются корректно.
     * Сценарий: Открыть главную -> Проверить наличие тегов у цитат.
     */
    @Test(priority = 3)
    public void testHomePageDisplaysTags() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        List<String> tags = homePage.getAllTags();
        Assert.assertFalse(tags.isEmpty(),
                "Теги не должны быть пустыми");

        // Проверить что теги содержат ожидаемые значения
        Assert.assertTrue(tags.stream().anyMatch(t -> t.equalsIgnoreCase("life")
                || t.equalsIgnoreCase("love") || t.equalsIgnoreCase("humor")),
                "Ожидалось наличие популярных тегов: life, love, humor");
    }

    /**
     * Тест 4: Проверка что кнопка "Next" работает.
     * Сценарий: Открыть главную -> Нажать Next -> Проверить что цитаты изменились.
     */
    @Test(priority = 4)
    public void testNextPageNavigation() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        String firstQuote = homePage.getFirstQuoteText();

        // Переходим на следующую страницу
        homePage.clickNext();

        HomePage secondPage = initPage(HomePage.class);
        String secondPageFirstQuote = secondPage.getFirstQuoteText();

        Assert.assertNotEquals(firstQuote, secondPageFirstQuote,
                "Цитаты на первой и второй странице должны отличаться");
    }

    /**
     * Тест 5: Переход на страницу автора и проверка имени.
     * Сценарий: Открыть главную -> Кликнуть на любого автора -> Проверить имя автора.
     */
    @Test(priority = 5)
    public void testAuthorPageLoads() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        // Берём имя первого автора с главной страницы (без хардкода)
        List<String> authors = homePage.getAllAuthors();
        Assert.assertFalse(authors.isEmpty(), "На главной должны быть авторы");
        String firstAuthor = authors.get(0);

        AuthorPage authorPage = initPage(AuthorPage.class);
        authorPage.goToAuthor(firstAuthor);

        Assert.assertTrue(authorPage.isAuthorPageLoaded(),
                "Должна открыться страница автора");
        String authorName = authorPage.getAuthorName();
        Assert.assertFalse(authorName.isEmpty(),
                "Имя автора не должно быть пустым");
        Assert.assertTrue(authorName.toLowerCase().contains(firstAuthor.toLowerCase()),
                "Заголовок страницы автора должен содержать имя: " + firstAuthor);
    }

    /**
     * Тест 6: Проверка описания автора на странице автора.
     * Сценарий: Открыть главную -> Кликнуть на любого автора -> Проверить описание.
     */
    @Test(priority = 6)
    public void testAuthorDescriptionDisplayed() {
        goToHomePage();
        HomePage homePage = initPage(HomePage.class);

        // Берём имя первого автора с главной страницы (без хардкода)
        List<String> authors = homePage.getAllAuthors();
        Assert.assertFalse(authors.isEmpty(), "На главной должны быть авторы");
        String firstAuthor = authors.get(0);

        AuthorPage authorPage = initPage(AuthorPage.class);
        authorPage.goToAuthor(firstAuthor);

        String description = authorPage.getAuthorDescription();
        Assert.assertFalse(description.isEmpty(),
                "Описание автора не должно быть пустым");
    }
}

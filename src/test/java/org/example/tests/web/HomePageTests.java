package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Тесты для главной страницы quotes.toscrape.com.
 * Проверяют отображение цитат, авторов, тегов и навигацию.
 * Навигация перед/после каждого теста реализована в BaseWebTest.
 */
public class HomePageTests extends BaseWebTest {

    /**
     * Тест 1: Проверка что главная страница загружается и отображает цитаты.
     * Сценарий: Открыть главную страницу -> Проверить наличие цитат.
     */
    @Test
    public void testHomePageDisplaysQuotes() {
        HomePage homePage = new HomePage(driver);

        Assert.assertTrue(homePage.areQuotesDisplayed(),
                "Цитаты не отображаются на главной странице");
        Assert.assertTrue(homePage.getQuotesCount() > 0,
                "Количество цитат должно быть больше 0");
    }

    /**
     * Тест 2: Проверка что на странице отображаются корректные авторы.
     * Сценарий: Открыть главную -> Проверить что у каждой цитаты есть автор.
     */
    @Test
    public void testHomePageDisplaysAuthors() {
        HomePage homePage = new HomePage(driver);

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
    @Test
    public void testHomePageDisplaysTags() {
        HomePage homePage = new HomePage(driver);

        List<String> tags = homePage.getAllTags();
        Assert.assertFalse(tags.isEmpty(),
                "Теги не должны быть пустыми");

        // Проверить что теги содержат ожидаемые значения
        Assert.assertTrue(tags.stream().anyMatch(t -> t.equalsIgnoreCase("life")
                || t.equalsIgnoreCase("love") || t.equalsIgnoreCase("humor")),
                "Ожидалось наличие популярных тегов: life, love, humor");
    }

    /**
     * Тест 4: Проверка навигации по страницам (Next).
     * Сценарий: Открыть главную -> Нажать Next -> Проверить что цитаты изменились
     * и кнопка Next доступна -> Перейти ещё на одну страницу -> Проверить изменение цитат.
     */
    @Test
    public void testNextPageNavigation() {
        HomePage homePage = new HomePage(driver);

        String firstPageQuote = homePage.getFirstQuoteText();

        // Переход на следующую страницу
        homePage.clickNext();

        // Проверка что кнопка Next доступна на второй странице
        Assert.assertTrue(homePage.isNextButtonVisible(),
                "Кнопка Next должна быть доступна на второй странице");

        // Переход ещё на одну страницу
        homePage.clickNext();
        String secondPageQuote = homePage.getFirstQuoteText();

        Assert.assertNotEquals(firstPageQuote, secondPageQuote,
                "Цитаты на первой и второй странице должны отличаться");
    }

}


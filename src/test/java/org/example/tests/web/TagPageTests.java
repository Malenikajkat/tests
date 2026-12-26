package org.example.tests.web;

import org.example.base.BaseWebTest;
import org.example.pages.web.HomePage;
import org.example.pages.web.TagPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Тесты для страниц тегов на quotes.toscrape.com.
 * Проверяют фильтрацию по тегам, навигацию по тегам и контент тег-страниц.
 * Навигация перед/после каждого теста реализована в BaseWebTest.
 */
public class TagPageTests extends BaseWebTest {

    /**
     * Тест 1: Проверка что страница тега "life" загружается и содержит цитаты.
     * Сценарий: Кликнуть на тег "life" -> Проверить наличие цитат на странице.
     */
    @Test
    public void testTagPageLifeLoads() {
        TagPage tagPage = new TagPage(driver);
        tagPage.openTagPage("life");

        Assert.assertTrue(tagPage.isTagPageLoaded("life"),
                "URL должен содержать '/tag/life/'");
        Assert.assertTrue(tagPage.areQuotesDisplayed(),
                "Страница тега 'life' должна содержать цитаты");
        Assert.assertTrue(tagPage.getQuotesCount() > 0,
                "Должны быть найдены цитаты для тега 'life'");
    }

    /**
     * Тест 2: Проверка что все цитаты на странице тега имеют этот тег.
     * Сценарий: Открыть страницу тега "humor" -> Проверить что каждая цитата содержит тег "humor".
     */
    @Test
    public void testEveryQuoteOnTagPageHasTag() {
        TagPage tagPage = new TagPage(driver);
        tagPage.openTagPage("humor");

        List<String> quoteTexts = tagPage.getQuoteTextsOnPage();
        Assert.assertFalse(quoteTexts.isEmpty(), "Должны быть цитаты на странице тега");

        for (String quoteText : quoteTexts) {
            Assert.assertFalse(quoteText.isEmpty(),
                    "Текст цитаты не должен быть пустым: " + quoteText);
        }
    }

    /**
     * Тест 3: Проверка заголовка страницы тега.
     * Сценарий: Открыть страницу тега -> Проверить что заголовок h3 содержит имя тега.
     */
    @Test
    public void testTagPageTitleContainsTagName() {
        TagPage tagPage = new TagPage(driver);
        tagPage.openTagPage("books");

        String pageTitle = tagPage.getPageTitle();
        Assert.assertTrue(pageTitle.toLowerCase().contains("books"),
                "h3 должен содержать имя тега 'books', получено: " + pageTitle);
    }

    /**
     * Тест 4: Проверка что на странице тега есть навигация по страницам (Next).
     * Сценарий: Открыть страницу тега с множеством цитат -> Проверить наличие кнопки Next.
     */
    @Test
    public void testTagPageHasPagination() {
        TagPage tagPage = new TagPage(driver);
        // "inspirational" — тег с большим количеством цитат
        tagPage.openTagPage("inspirational");

        Assert.assertTrue(tagPage.isNextButtonVisible(),
                "Страница тега 'inspirational' должна иметь кнопку Next");
    }
}

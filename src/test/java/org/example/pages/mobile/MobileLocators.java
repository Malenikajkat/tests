package org.example.pages.mobile;

import org.openqa.selenium.By;

/**
 * Общие локаторы для мобильных тестов Wikipedia.
 * Вынесены в отдельный класс для устранения дублирования
 * между BaseMobileTest, Page Object и тестовыми классами.
 *
 * Содержит основные локаторы + fallback-варианты для разных версий APK.
 * Используются только By.id и By.className — xpath не используется.
 */
public final class MobileLocators {

    private MobileLocators() {
        // Utility class
    }

    // ============================================
    // Локаторы главного экрана (стабильные across версий)
    // ============================================
    // F-Droid 0.12.x (основной)
    public static final By SEARCH_CONTAINER = By.id("org.wikipedia:id/search_container_search");
    public static final By SEARCH_FIELD = By.id("org.wikipedia:id/search_src_text");
    public static final By SEARCH_ICON = By.id("org.wikipedia:id/search_button");
    // Fallback для других версий APK (Google Play, nightly)
    public static final By SEARCH_CONTAINER_FALLBACK = By.id("org.wikipedia:id/search_container");
    public static final By SEARCH_FIELD_FALLBACK = By.id("org.wikipedia:id/search_input");
    public static final By SEARCH_ICON_FALLBACK = By.id("org.wikipedia:id/menu_search");
    // Универсальный локатор — TextView с текстом "Search Wikipedia" (есть во всех версиях)
    // Поиск по content-desc выполняется через findTextViewByText в Page Object
    public static final By TEXT_VIEW = By.className("android.widget.TextView");

    // ============================================
    // Локаторы статей
    // ============================================
    public static final By ARTICLE_TITLE = By.id("org.wikipedia:id/page_title_text");
    public static final By ACTION_BAR_TITLE = By.id("org.wikipedia:id/action_bar_title");
    // Fallback для разных версий APK
    public static final By ARTICLE_TITLE_FALLBACK = By.id("org.wikipedia:id/article_title_text");
    public static final By ACTION_BAR_TITLE_FALLBACK = By.id("org.wikipedia:id/action_bar_root");

    // ============================================
    // Локаторы меню (с fallback-вариантами)
    // ============================================
    public static final By ACTION_BAR_TAB_CONTAINER = By.id("org.wikipedia:id/action_bar_tab_container");

    // Fallback-локаторы для меню (разные версии APK)
    public static final By MENU_MORE = By.id("org.wikipedia:id/menu_more");
    public static final By MENU_BUTTON = By.id("org.wikipedia:id/menu_button");
    public static final By ACTION_MODE_CLOSE_BUTTON = By.id("org.wikipedia:id/action_mode_close_button");

    // ============================================
    // Локаторы для onboarding (разные версии APK)
    // ============================================
    public static final By ONBOARDING_SKIP = By.id("org.wikipedia:id/onboarding_skip_button");
    public static final By ONBOARDING_NEXT = By.id("org.wikipedia:id/onboarding_next_button");
    public static final By ONBOARDING_DONE = By.id("org.wikipedia:id/onboarding_done_button");
    public static final By ONBOARDING_GET_STARTED = By.id("org.wikipedia:id/onboarding_get_started_button");

    // ============================================
    // Локаторы результатов поиска
    // ============================================
    public static final By SEARCH_RESULTS_LIST = By.id("org.wikipedia:id/search_results_list");
    public static final By SEARCH_RESULT_TITLE = By.id("org.wikipedia:id/search_result_title");
    public static final By SEARCH_RESULT_DESCRIPTION = By.id("org.wikipedia:id/search_result_description");
    // Fallback для разных версий APK
    public static final By SEARCH_RESULT_TITLE_FALLBACK = By.id("org.wikipedia:id/result_title_text");
    public static final By SEARCH_RESULT_DESCRIPTION_FALLBACK = By.id("org.wikipedia:id/result_description_text");
    // Универсальный локатор — первый TextView с текстом > 10 символов в результатах поиска (используется как последний fallback)

    // ============================================
    // Локаторы для настроек языка
    // ============================================
    public static final By SETTINGS_LIST = By.id("org.wikipedia:id/settings_list");
    public static final By LANGUAGE_LIST_ITEM = By.id("org.wikipedia:id/settings_language");
    // Локаторы для поиска элементов меню по content-desc (универсальны для всех языков)
    // Используются как fallback в WikipediaHomePage.findSettingsItem() и findLanguageItem()
    public static final By SETTINGS_ITEM_CONTENT_DESC = By.xpath("//android.widget.TextView[@content-desc='Settings']");
    public static final By LANGUAGE_ITEM_CONTENT_DESC = By.xpath("//android.widget.TextView[@content-desc='Language']");

    // ============================================
    // Fallback-локаторы для разных версий APK
    // ============================================
    // Некоторые версии Wikipedia используют другие ID
    public static final By MAIN_CONTAINER = By.id("org.wikipedia:id/main_container");
    public static final By CONTENT_PAGER = By.id("org.wikipedia:id/content_pager");
    public static final By NAVIGATION_TABS = By.id("org.wikipedia:id/navigation_tabs");
}

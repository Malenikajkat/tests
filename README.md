# Итоговый проект: Тестирование сервисов и приложений

Автоматизированное тестирование веб-приложения (Selenium) и мобильного приложения Wikipedia (Appium).

> **Стек:** JDK 17, Maven 3.9, Selenium 4.22.0, TestNG 7.10.0, Appium 9.3.0, WebDriverManager 5.8.0
> **Веб-сайт:** [quotes.toscrape.com](https://quotes.toscrape.com) — публичный демо-сайт без авторизации
> **Без эмулятора:** мобильные тесты автоматически пропускаются с `SkipException` (не падают)

## 🚀 Быстрый старт

```powershell
# Веб + API тесты (требуют только Chrome)
mvn test
# Результат: Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
# 13 веб-тестов + 3 API-теста

# Только веб-тесты (без API)
mvn test -DsuiteXmlFile=src/test/resources/testng-web.xml
# Результат: Tests run: 13, Failures: 0, Errors: 0, Skipped: 0

# Мобильные тесты (требуют Android эмулятор + Appium)
mvn test -DsuiteXmlFile=src/test/resources/testng-mobile.xml
# Без эмулятора: Tests run: 10, Failures: 0, Errors: 0, Skipped: 10

# Все тесты (веб + API + мобильные)
mvn test -DsuiteXmlFile=src/test/resources/testng-all.xml
# Без эмулятора: Tests run: 16, Failures: 0, Errors: 0, Skipped: 10
```

## 📋 Содержание

- [Технологии](#-технологии)
- [Структура проекта](#-структура-проекта)
- [Требования к окружению](#-требования-к-окружению)
- [Запуск веб-тестов](#-запуск-веб-тестов)
- [Запуск мобильных тестов](#-запуск-мобильных-тестов)
- [Тестовые сценарии](#-тестовые-сценарии)
- [Архитектура](#-архитектура)
- [Конфигурация](#-конфигурация)
- [Проверка качества кода](#-проверка-качества-кода)
- [Отчёты](#-отчёты)
- [Устранение неполадок](#-устранение-неполадок)

## 🛠 Технологии

| Технология | Версия | Назначение |
|------------|--------|------------|
| Java | 17+ | Язык программирования |
| Maven | 3.6+ | Система сборки |
| Selenium WebDriver | 4.22.0 | Веб-автоматизация |
| TestNG | 7.10.0 | Фреймворк для тестирования |
| Appium Java Client | 9.3.0 | Мобильная автоматизация |
| WebDriverManager | 5.8.0 | Автозагрузка ChromeDriver |
| RestAssured | 5.4.0 | API-тестирование |
| Logback | 1.5.3 | Логирование |

## 📁 Структура проекта

```
tests/
├── pom.xml
├── README.md
├── .github/workflows/web-tests.yml    # GitHub Actions CI
└── src/test/
    ├── java/org/example/
    │   ├── base/
    │   │   ├── BaseWebTest.java        # WebDriver инициализация (Chrome)
    │   │   └── BaseMobileTest.java     # AppiumDriver и Appium Server
    │   ├── pages/
    │   │   ├── web/
    │   │   │   ├── HomePage.java       # Главная страница quotes.toscrape
    │   │   │   ├── AuthorPage.java     # Страница автора
    │   │   │   └── TagPage.java        # Страница тега
    │   │   └── mobile/
    │   │       ├── MobileLocators.java # Все локаторы Wikipedia APK (30+ By-констант)
    │   │       ├── WikipediaHomePage.java
    │   │       ├── WikipediaSearchPage.java
    │   │       └── WikipediaArticlePage.java
    │   ├── tests/
    │   │   ├── api/QuotesApiTest.java
    │   │   ├── web/
    │   │   │   ├── HomePageTests.java
    │   │   │   ├── TagPageTests.java
    │   │   │   ├── FilterTests.java
    │   │   │   └── NavigationTests.java
    │   │   └── mobile/WikipediaTests.java
    │   └── utils/
    │       ├── DriverFactory.java       # Централизованная инициализация WebDriver
    │       ├── WaitUtils.java           # WebDriverWait обёртки
    │       ├── ConfigLoader.java        # Загрузка config.properties
    │       └── TestUtils.java           # Общие утилиты
    └── resources/
        ├── config.properties
        ├── testng-web.xml
        ├── testng-web-and-api.xml       # По умолчанию (mvn test)
        ├── testng-mobile.xml
        └── testng-all.xml
```

## ✅ Требования к окружению

### Для веб-тестов:
- **JDK** 17+, **Maven** 3.6+, **Google Chrome** установлен в систему
- WebDriverManager автоматически скачает ChromeDriver
- **Без Chrome:** веб-тесты падают с `SessionNotCreatedException: cannot find Chrome binary`

### Для мобильных тестов:
- Всё из требований для веб-тестов
- **Node.js** (для установки Appium)
- **Appium Server**: `npm install -g appium && appium driver install uiautomator2`
- **Android SDK** с эмулятором (AVD Manager)
- **Wikipedia APK** на эмуляторе (F-Droid или Google Play)
- **Без эмулятора:** мобильные тесты автоматически пропускаются с `SkipException` (не падают)

## ▶️ Запуск веб-тестов

```powershell
# Все веб + API тесты (по умолчанию)
mvn test

# Только веб-тесты (без API)
mvn test -DsuiteXmlFile=src/test/resources/testng-web.xml

# Один тест
mvn test -Dtest=HomePageTests#testHomePageDisplaysQuotes
```

## 📱 Запуск мобильных тестов

### Шаг 1: Установка Appium

```powershell
# Установить Appium через npm
npm install -g appium

# Установить драйвер UiAutomator2
appium driver install uiautomator2
```

### Шаг 2: Создание и запуск AVD (эмулятора)

```powershell
# Создать эмулятор Android 13 (API 33) — однократно
avdmanager create avd -n android13-wiki -k "system-images;android-33;google_apis;x86_64"

# Запустить эмулятор
emulator -avd android13-wiki -noaudio -no-window
```

### Шаг 3: Установка Wikipedia APK

```powershell
# Проверить что эмулятор запущен
adb devices

# Установить Wikipedia (F-Droid или Google Play)
# Вариант 1: из Google Play (автоматически через эмулятор)
# Вариант 2: скачать APK и установить
adb install org.wikipedia.apk

# Проверить установку
adb shell pm list packages | findstr org.wikipedia
```

### Шаг 4: Запуск тестов

```powershell
# Мобильные тесты (Appium Server стартует автоматически)
mvn test -DsuiteXmlFile=src/test/resources/testng-mobile.xml

# Все тесты
mvn test -DsuiteXmlFile=src/test/resources/testng-all.xml
```

> **Проверка окружения:**
> ```powershell
> adb devices                          # должен показать device
> adb shell pm dump org.wikipedia | findstr versionName  # версия APK
> ```
>
> **Без эмулятора:** тесты пропускаются с `SkipException` (не падают).

## 🧪 Тестовые сценарии

### Веб-тесты (13 выполнений) + API (3 выполнения) = 16 passed

Фактический результат прогона `mvn test` (testng-web-and-api.xml):

| Класс | @Test-методов | Выполнений | Сценарий |
|-------|---------------|------------|----------|
| `HomePageTests` | 4 | 4 | Отображение цитат, авторов, тегов, навигация Next |
| `TagPageTests` | 4 | 4 | Страницы тегов (life, humor, books, inspirational) |
| `FilterTests` | 2 | 4 | Параметризованная фильтрация (humor, life × 2 DataProvider) |
| `NavigationTests` | 1 | 1 | Переход на страницу автора |
| `QuotesApiTest` | 3 | 3 | GET /api/quotes?page=1,2,100 |

**Итого:** 14 @Test-методов, 16 выполнений, 0 fail, 0 skip

### Мобильные тесты (10 методов, 12 выполнений через DataProvider)

| Метод | Сценарий |
|-------|----------|
| `testWikipediaHomePageLoads` | Загрузка главного экрана |
| `testSearchWithDataProvider` | Поиск: Java, Python, Google (×3) |
| `testScrollToFeaturedArticleHeader` | Прокрутка до секции |
| `testArticleTitleCheck` | Проверка заголовка статьи |
| `testScrollToFeaturedArticleAndVerifyContent` | Прокрутка + проверка текста |
| `testLanguageChange` | Смена языка на русский, поиск «Космос» |
| `testSearchResultsDisplayed` | Результаты поиска |
| `testArticleContentExists` | Контент статьи |
| `testBackNavigation` | Навигация «Назад» |
| `testSearchResultDescriptionExists` | Описания результатов поиска |

> **Примечание:** без Android эмулятора все 10 методов пропускаются с `SkipException`.

## 🏗 Архитектура

Проект использует **Page Object Model (POM)**:

| Пакет | Назначение |
|-------|------------|
| `pages/` | Локаторы + методы взаимодействия с элементами |
| `tests/` | Тестовые сценарии с утверждениями (assertions) |
| `base/` | Инициализация/завершение драйверов, навигация |
| `utils/` | Ожидания, конфиг, утилиты, фабрика драйверов |

### Ключевые архитектурные решения:

- **Ожидания:** только `WebDriverWait` + `ExpectedConditions`, `Thread.sleep` не используется
- **Локаторы:** веб — CSS selector, мобильные — `By.id()` / `By.className()` (xpath только для content-desc)
- **MobileLocators:** единый класс с 30+ By-константами для всех мобильных локаторов, используется во всех Page Object и BaseMobileTest
- **DriverFactory:** централизованная инициализация WebDriver в `utils/DriverFactory`
- **Fluent API:** Page Object возвращают `this` или связанные Page Object для цепочечных вызовов
- **Мобильные fallback-стратегии:** каждый Page Object содержит несколько стратегий локаторов для устойчивости к разным версиям APK
- **Graceful skip:** мобильные тесты автоматически пропускаются при отсутствии эмулятора

## 🔍 Проверка качества кода

### Компиляция проекта
```powershell
# Очистка и компиляция
mvn clean compile

# Полная сборка (без запуска тестов)
mvn clean package -DskipTests
```

### Проверка окружения для мобильных тестов
```powershell
# 1. Проверка запущенного эмулятора
adb devices
# Ожидаемый вывод: List of devices attached
#                  emulator-5554    device

# 2. Проверка установки Wikipedia
adb shell pm list packages | findstr org.wikipedia
# Ожидаемый вывод: package:org.wikipedia

# 3. Проверка версии APK
adb shell pm dump org.wikipedia | findstr versionName
# Ожидаемый вывод: versionName=0.12.0

# 4. Проверка порта Appium
netstat -ano | findstr 4723
# Ожидаемый вывод: TCP    0.0.0.0:4723

# 5. Проверка Appium Server
appium --version
# Ожидаемый вывод: 2.x.x
```

### Примеры вывода тестов

**Веб-тесты (успех):**
```
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
```

**Мобильные тесты (без эмулятора):**
```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 10
```

**Все тесты (без эмулятора):**
```
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 10
```

## ⚙️ Конфигурация

Все параметры в `src/test/resources/config.properties`:

| Параметр | Значение | Назначение |
|----------|----------|------------|
| `BASE_URL` | `https://quotes.toscrape.com` | URL веб-сайта |
| `APP_PACKAGE` | `org.wikipedia` | Пакет APK |
| `APPIUM_PORT` | `4723` | Порт Appium Server |
| `PLATFORM_VERSION` | `17` | Версия Android |
| `APK_VERSION` | `0.12.0` | Желаемая версия APK |
| `APK_VERSION_CHECK` | `true` | Включить проверку версии |
| `NEW_COMMAND_TIMEOUT` | `120` | Таймаут команды Appium (сек) |

## 📈 Отчёты

- **TestNG HTML:** `target/surefire-reports/index.html`
- **TestNG XML:** `target/surefire-reports/TEST-*.xml`
- **Скриншоты при падении:** `target/screenshots/failure_<testName>.png`
- **CI:** GitHub Actions запускает веб-тесты при каждом push/PR

## 🔧 Устранение неполадок

### Веб-тесты

| Проблема | Решение |
|----------|---------|
| `SessionNotCreatedException` | Убедитесь, что Chrome установлен и совпадает с версией ChromeDriver |
| Тесты падают на загрузке страницы | Увеличьте `PAGE_LOAD_TIMEOUT` в `config.properties` |

### Мобильные тесты

| Проблема | Решение |
|----------|---------|
| `Emulator not found` | Запустите эмулятор: `emulator -avd android13-wiki` |
| `APK not installed` | Установите Wikipedia: `adb install org.wikipedia.apk` |
| `Appium Server not available` | Проверьте порт 4723: `netstat -ano \| findstr 4723` |
| `Onboarding not dismissed` | Пройдите onboarding вручную на эмуляторе |
| Тесты падают с `TimeoutException` | Увеличьте `NEW_COMMAND_TIMEOUT` в `config.properties` |
| Локаторы не находятся | Проверьте версию APK: `adb shell pm dump org.wikipedia \| findstr versionName` |

### Общие

| Проблема | Решение |
|----------|---------|
| `mvn test` не компилируется | Запустите `mvn clean compile` |
| Проблемы с кодировкой | Убедитесь что `project.build.sourceEncoding=UTF-8` |

## ⚠️ Известные ограничения

- Мобильные тесты работают с **любой версией Wikipedia APK** (fallback-локаторы), но стабильнее всего с F-Droid 0.12.x
- Без эмулятора мобильные тесты пропускаются с `SkipException`
- Без Chrome веб-тесты падают с `SessionNotCreatedException`

## 📝 Сдача проекта

### Как ментор проверяет проект

1. **Веб-тесты:** запускает `mvn test` — ожидает `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0`
2. **Мобильные тесты:** проверяет наличие Android эмулятора и APK Wikipedia
   - **С эмулятором:** `mvn test -DsuiteXmlFile=src/test/resources/testng-mobile.xml`
   - **Без эмулятора:** все мобильные тесты пропускаются с `SkipException` (не падают)

### Что приложить при сдаче

- Скриншот `target/surefire-reports/index.html` с зелёным прогоном веб-тестов
- Указать в форме сдачи:
  - **Веб:** `mvn test` → 16 passed, 0 failed, 0 skipped
  - **Мобильные:** требуют Android эмулятор + Appium + Wikipedia APK

# Итоговый проект: Тестирование сервисов и приложений

Автоматизированное тестирование веб-приложения (Selenium) и мобильного приложения Wikipedia (Appium).

## 📋 Содержание

- [Описание](#описание)
- [Технологии](#технологии)
- [Структура проекта](#структура-проекта)
- [Требования к окружению](#требования-к-окружению)
- [Установка и настройка](#установка-и-настройка)
- [Запуск веб-тестов](#запуск-веб-тестов)
- [Запуск мобильных тестов](#запуск-мобильных-тестов)
- [Тестовые сценарии](#тестовые-сценарии)
- [Отчёты](#отчёты)

## 📖 Описание

Проект содержит автоматизированные тесты для:

1. **Веб-приложения** — [quotes.toscrape.com](https://quotes.toscrape.com) (демо-сайт с цитатами)
2. **Мобильного приложения** — Wikipedia Android app

Тесты реализованы с использованием паттерна Page Object Model (POM) и фреймворка TestNG.

## 🛠 Технологии

| Технология | Версия | Назначение |
|------------|--------|------------|
| Java | 17+ | Язык программирования |
| Maven | 3.6+ | Система сборки |
| Selenium WebDriver | 4.21.0 | Веб-автоматизация |
| TestNG | 7.10.0 | Фреймворк для тестирования |
| Appium Java Client | 8.5.0 | Мобильная автоматизация |
| WebDriverManager | 5.8.0 | Автоматическая загрузка драйверов браузера |
| Logback | 1.5.3 | Логирование |

## 📁 Структура проекта

```
tests/
├── pom.xml                                    # Конфигурация Maven
├── README.md                                  # Документация
└── src/
    └── test/java/org/example/
│       ├── base/
│       │   ├── BaseWebTest.java              # Базовый класс для веб-тестов
│       │   └── BaseMobileTest.java           # Базовый класс для мобильных тестов
│       ├── pages/
│       │   ├── web/
│       │   │   ├── HomePage.java             # Page Object главной страницы
│       │   │   ├── SearchPage.java           # Page Object поиска
│       │   │   ├── AuthorPage.java           # Page Object страницы автора
│       │   │   └── TagPage.java              # Page Object страницы тега
│       │   └── mobile/
│       │       ├── WikipediaHomePage.java    # Page Object главного экрана Wikipedia
│       │       └── WikipediaSearchPage.java  # Page Object поиска Wikipedia
│       ├── tests/
│       │   ├── web/
│       │   │   ├── HomePageTests.java        # Тесты главной страницы (6 тестов)
│       │   │   └── SearchAndFilterTests.java # Тесты поиска и фильтрации (6 тестов)
│       │   └── mobile/
│       │       └── WikipediaTests.java       # Тесты Wikipedia (8 тестов + DataProvider)
│       └── utils/
│           └── WaitUtils.java                # Утилиты для ожиданий
└── src/test/resources/
    ├── testng-web.xml                        # Конфигурация TestNG для веб-тестов
    ├── testng-mobile.xml                     # Конфигурация TestNG для мобильных тестов
    └── testng-all.xml                        # Конфигурация для всех тестов
```

## ✅ Требования к окружению

### Для веб-тестов:
- **JDK** 11 или выше (рекомендуется JDK 17)
- **Maven** 3.6+
- **Google Chrome** (последняя версия) — WebDriverManager автоматически скачает нужный драйвер
- **Операционная система**: Windows, macOS, Linux

### Для мобильных тестов:
- Всё из требований для веб-тестов
- **Appium Server** — установить через npm: `npm install -g appium`
- **Appium UiAutomator2 driver**: `appium driver install uiautomator2`
- **Android SDK** с эмулятором Android
- **Android эмулятор** с установленным приложением Wikipedia (org.wikipedia)
- **Node.js** для установки Appium

## 🚀 Установка и настройка

### 1. Клонирование репозитория

```powershell
git clone <repository-url>
cd tests
```

### 2. Установка зависимостей

```powershell
# Установите JAVA_HOME перед запуском
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"

mvn clean install
```

Maven автоматически загрузит все необходимые зависимости из pom.xml.

### 3. Настройка Appium (для мобильных тестов)

```powershell
# Установка Appium через npm
npm install -g appium

# Установка драйвера UiAutomator2
appium driver install uiautomator2

# Запуск Appium Server (в отдельной консоли)
appium
```

### 4. Настройка Android эмулятора

```powershell
# Запуск Android эмулятора через Android Studio или adb
emulator -avd <your_avd_name>

# Убедитесь что эмулятор подключён
adb devices

# Wikipedia APK должен быть установлен на эмуляторе
# Скачать APK можно с официального источника:
#   - F-Droid: https://f-droid.org/packages/org.wikipedia
#   - Google Play (через adb pull с устройства)
# Установить на эмулятор:
adb install wikipedia.apk
# Или установить автоматически из F-Droid:
# adb install https://f-droid.org/packages/org.wikipedia/repo/org.wikipedia_latest.apk
```

## ▶️ Запуск веб-тестов

### Через Maven:

> **Примечание:** Если Maven не добавлен в PATH, используйте путь к встроенному Maven IntelliJ IDEA:
> ```
> "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6.1\plugins\maven\lib\maven3\bin\mvn.cmd"
> ```

```powershell
# Установите JAVA_HOME перед запуском
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"

# Запуск всех веб-тестов
mvn test

# Запуск только веб-тестов
mvn test -DsuiteXmlFile=src/test/resources/testng-web.xml

# Запуск конкретного теста
mvn test -Dtest=HomePageTests#testHomePageDisplaysQuotes
```

### Через IDE (IntelliJ IDEA):

1. Откройте `src/test/resources/testng-web.xml`
2. Нажмите правой кнопкой мыши → Run 'testng-web.xml'

### Доступные веб-тесты:

| № | Тест | Описание |
|---|------|----------|
| 1 | `testHomePageDisplaysQuotes` | Проверка отображения цитат на главной |
| 2 | `testHomePageDisplaysAuthors` | Проверка отображения авторов |
| 3 | `testHomePageDisplaysTags` | Проверка отображения тегов |
| 4 | `testNextPageNavigation` | Проверка навигации на следующую страницу |
| 5 | `testSearchByKeyword` | Поиск по ключевому слову "life" |
| 6 | `testSearchByKeywordLove` | Поиск по ключевому слову "love" |
| 7 | `testSearchWithEnterKey` | Поиск с нажатием Enter |
| 8 | `testFilterByTag` | Фильтрация по тегу "humor" |
| 9 | `testFilterByTagLife` | Фильтрация по тегу "life" |
| 10 | `testLoginLinkIsPresent` | Проверка наличия ссылки Login |

## 📱 Запуск мобильных тестов

### Предварительные требования:
- Appium Server запущен на порту 4723
- Android эмулятор запущен и подключён
- Приложение Wikipedia установлено на эмуляторе

### Запуск:

```powershell
# Установите JAVA_HOME перед запуском
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"

# Запуск всех мобильных тестов
mvn test -DsuiteXmlFile=src/test/resources/testng-mobile.xml

# Запуск конкретного теста
mvn test -Dtest=WikipediaTests#testWikipediaHomePageLoads
```

### Через IDE (IntelliJ IDEA):

1. Откройте `src/test/resources/testng-mobile.xml`
2. Нажмите правой кнопкой мыши → Run 'testng-mobile.xml'

### Доступные мобильные тесты:

| № | Тест | Описание |
|---|------|----------|
| 1 | `testWikipediaHomePageLoads` | Проверка загрузки главного экрана |
| 2 | `testSearchAndOpenArticle` | Поиск статьи "Java" и проверка заголовка |
| 3 | `testSearchPythonArticle` | Поиск статьи "Python" и проверка заголовка |
| 4 | `testScrollHomePage` | Прокрутка главной страницы с ожиданием контента |
| 5 | `testArticleTitleCheck` | Проверка заголовка открытой статьи (самостоятельный тест) |
| 6 | `testScrollToElement` | Прокрутка до конкретного элемента "Featured article" с проверкой |
| 7 | `testLanguageChange` | Смена языка на русский, поиск "Космос", проверка результата |
| 8 | `testSearchGoogleArticle` | Поиск статьи "Google" и проверка заголовка |

## 📊 Запуск всех тестов

```powershell
# Установите JAVA_HOME перед запуском
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"

# Запуск веб + мобильных тестов
mvn test -DsuiteXmlFile=src/test/resources/testng-all.xml
```

## 📈 Отчёты

### TestNG отчёты:
После запуска тестов отчёты генерируются в папке `target/surefire-reports/`:
- HTML-отчёт: `target/surefire-reports/index.html`
- XML-отчёт: `target/surefire-reports/*.xml`

### Скриншоты мобильных тестов:
Скриншоты сохраняются в папке `target/screenshots/` (при наличии ошибок).

## 🏗 Архитектура

Проект использует **Page Object Model (POM)** для разделения логики взаимодействия с элементами интерфейса от тестовых сценариев:

- **Page Objects** (`pages/`) — содержат локаторы элементов и методы взаимодействия
- **Test Classes** (`tests/`) — содержат тестовые сценарии с утверждениями (assertions)
- **Base Classes** (`base/`) — содержат общую логику инициализации/завершения драйверов
- **Utilities** (`utils/`) — вспомогательные классы (ожидания, утилиты)

## 🔧 Настройка параметров

### Веб-тесты:
- **URL сайта**: константа `BASE_URL` в `BaseWebTest.java`
- **Браузер**: Chrome (настраивается через `ChromeOptions` в `BaseWebTest.java`)

### Мобильные тесты:
- **Пакет приложения**: `APP_PACKAGE` в `BaseMobileTest.java`
- **Activity**: `APP_ACTIVITY` в `BaseMobileTest.java`
- **Порт Appium**: `APPIUM_PORT` в `BaseMobileTest.java`
- **Устройство**: `DEVICE_NAME` в `BaseMobileTest.java`

### Capabilities для Appium

Мобильные тесты используют следующие capabilities (настраиваются в `BaseMobileTest.java`):

```java
UiAutomator2Options options = new UiAutomator2Options()
    .setDeviceName("Android Emulator")
    .setPlatformName("Android")
    .setPlatformVersion("13")
    .setAppPackage("org.wikipedia")
    .setAppActivity(".main.MainActivity")
    .setAutomationName("UiAutomator2")
    .setNoReset(false)           // Не сбрасывать приложение между запусками
    .setNewCommandTimeout(Duration.ofSeconds(120))
    .setAutoGrantPermissions(true);
```

Appium Server автоматически запускается из кода тестов на порту `4723`.

### Источник APK

APK Wikipedia можно скачать с:
- **F-Droid** (официальный репозиторий): https://f-droid.org/packages/org.wikipedia
- **Google Play** (через `adb pull` с устройства)

После скачивания установить на эмулятор:
```powershell
adb install wikipedia.apk
```

## 📝 Примечания

1. Веб-тесты запускаются автоматически при выполнении `mvn test` (через конфигурацию в pom.xml)
2. Мобильные тесты требуют запущенного Appium Server и Android эмулятора
3. WebDriverManager автоматически управляет версиями ChromeDriver
4. Тесты используют явные ожидания (Explicit Waits) для стабильности
5. Все тесты используют assertions из TestNG для проверки результатов
6. Мобильные тесты поиска используют `@DataProvider` для параметризации
7. Тест `testScrollToElement` использует прокрутку до конкретного элемента с проверкой наличия
8. Тест `testLanguageChange` меняет язык Wikipedia и проверяет поиск на выбранном языке

## 📄 Лицензия

Проект создан в рамках обучения. Используется только для образовательных целей.

---


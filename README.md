# Test task

## Сборка

Открываешь в Android Studio, ждёшь gradle sync, запускаешь. Если ругается на jlink — в настройках Gradle сменить JDK на JetBrains.

---

## Что реализовано

- главный экран: поле URL, кнопка Open Secure WebView, перемикач Content available, Clear WebView Cache, лог аналитики (50 событий), блок Deep Link с копированием и симуляцией
- WebView экран: состояния Loading / Success / Content Gate / Error
- Custom Tabs для страницы политики, при закрытии таба приложение закрывается полностью
- диплинки: `myapp://game?url=...&title=...` и `fdsqwoxss://menu`
- аналитика: navigate_to_content, url_loaded, custom_event, логируется с тегом `[APP_ANALYTICS]`
- дефолтный URL собирается из массива кусков в рантайме
- валидация URL из диплинка по схеме и хосту

---

## Архитектура

MVVM + Clean Architecture, три слоя: ui / domain / data.

- ui — экраны на Compose, MainViewModel, WebViewViewModel
- domain — интерфейсы AnalyticsTracker, ContentGateRepository, модели WebViewState, AnalyticsEvent
- data — AnalyticsTrackerImpl, ContentGateRepositoryImpl (DataStore), DeepLinkValidator, UrlObfuscator

DI через Hilt, асинхронность на корутинах и Flow.

---

## WebView — как тестировал

**1. HTTPS (https://example.com)**
Вводил в поле, открывал. Loading → Success, title в тулбаре, в логах navigate_to_content и url_loaded.

**2. HTTP → HTTPS редирект (http://neverssl.com)**
Добавил usesCleartextTraffic="true" в манифест. WebView делает http запрос, страница загружается нормально, финальный стейт Success.

**3. Внешний домен**
Проверял на Hacker News — внешние ссылки открываются через ACTION_VIEW в системном браузере, не в WebView. Реализовано через shouldOverrideUrlLoading, сравниваю хосты.

**4. Deep link cold start**
Запускал через adb с параметрами url и title. Приложение стартует и открывает WebView с нужным URL, чип "Opened via deep link" отображается, title в тулбаре есть.

**5. Повторное открытие**
Открывал → назад → открывал снова. Чистый стейт каждый раз, артефактов нет.

**6. Без интернета**
Включал авиарежим. Показывается Error state с кнопкой Retry, событие load_error логируется. Вечного лоадера нет.

**7. Background/Foreground**
Сворачивал приложение, возвращался. Крашей нет, WebView корректно паузится и резюмится через lifecycle observer.

---

## Custom Tabs и закрытие приложения

Политика открывается через CustomTabsIntent. При закрытии таба срабатывает onResume, проверяю флаг customTabLaunched и вызываю finishAndRemoveTask() + killProcess(). Приложение исчезает из recents, белого экрана нет.

Диплинк fdsqwoxss://menu — onNewIntent сбрасывает флаг и навигирует на WebView экран.

---

## Компромисы

Обфускация URL через массив кусков — для прода нужен Keystore, но для демо показывает понимание проблемы.

Cold start навигация через decorView.post() — не идеально, правильнее держать pending диплинк в StateFlow внутри NavGraph.

---

## Что улучшил бы

- шифрование дефолтного URL через Keystore
- allowlist доменов для диплинков
- юнит тесты для DeepLinkValidator и UrlObfuscator
- надёжная навигация при cold start через StateFlow + NavGraph
- ревью ProGuard правил для релизной сборки

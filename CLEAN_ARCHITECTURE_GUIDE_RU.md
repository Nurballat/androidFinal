# Следующее задание — Clean Architecture + REST API

## Что сделано

- `data/remote/ContactsApi.kt`: Retrofit, JSON DTO, `@GET("users?limit=12")`.
- `data/repository/ContactsRepositoryImpl.kt`: `ContactsRepository` implementation, API -> `Contact` mapper.
- `domain/model/Contact.kt`: чистая Kotlin-модель приложения.
- `domain/repository/ContactsRepository.kt`: интерфейс `suspend fun getItems(): List<Contact>`.
- `presentation/RemoteContactsViewModel.kt`: `Loading`, `Success(items)`, `Error(message)` в `StateFlow`, запрос через `viewModelScope.launch` и `try/catch`.
- `presentation/ContactsScreen.kt`: `when (state)` отображает индикатор, список или ошибку + Retry. `ui/screens/LeadListScreen.kt` включает этот экран в существующую CRM.
- `ui/navigation/SheberNavHost.kt`: создание и внедрение конкретной реализации репозитория в ViewModel.

Существующее приложение (свои заявки, поиск, избранное, тест ошибки для SIS4) оставлено без изменений.

## Проверка в Android Studio

1. Открой папку `sheberCRM` и нажми Gradle Sync.
2. Запусти приложение, открой **Контакты из API**.
3. Дождись списка пользователей DummyJSON.
4. Включи авиарежим и убедись, что Wi-Fi выключен. Нажми **Загрузить из интернета** или **Повторить**. Должна появиться ошибка, а не падение.
5. Верни интернет, нажми **Повторить** и убедись, что данные появились.

`INTERNET` permission уже присутствует в AndroidManifest.xml.

## Что рассказать преподавателю

> I split the network feature into layers. Retrofit and DTOs are in data/remote. ContactsRepositoryImpl in data/repository calls the API and maps DTOs to a pure domain Contact. The domain layer contains only the model and the repository interface, without Retrofit or Android code. The ViewModel depends on the repository interface and exposes Loading, Success and Error through StateFlow. The Compose screen uses when(state) to render a spinner, list or error with Retry. I tested it with airplane mode.

## Примечание

Это разделение сделано для **интернет-контактов**. Локальные заявки SHEBER CRM всё ещё используют свой старый Repository SIS4; преподаватель требует подключить к новой архитектуре один API-экран, а не переписать весь продукт. Для сетевой функции выделена буквальная директория `presentation`, как в задании. Остальная CRM сохраняет прежние `ui`-пакеты.

Android SDK в среде подготовки недоступен, поэтому компиляция и работа в авиарежиме должны быть проверены в Android Studio.

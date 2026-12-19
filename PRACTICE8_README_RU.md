# Practice 8 — Retrofit в SHEBER CRM

## Что добавлено
На **существующем главном экране** есть две вкладки: «Мои заявки» (исходный локальный SIS4) и «Контакты из API». Контакты получаются настоящим HTTPS GET из https://dummyjson.com/users?limit=12. Это тестовые пользователи DummyJSON, **не реальные клиенты видеонаблюдения**. Локальные заявки, избранное, отступ около «Тест ошибки» и сердечки внутри карточек сохранены.

## Что заменить
Скопируйте файлы из папки `app/` архива в соответствующие пути существующего Android-проекта. Остальные файлы сохраняются без изменений.

Добавлены:
- `data/remote/ContactsApi.kt`: Retrofit API и JSON-модели
- `ui/viewmodel/RemoteContactsViewModel.kt`: coroutine, загрузка/ошибки/повтор

Обновлены:
- `app/build.gradle.kts`: Retrofit + Gson + viewmodel-ktx
- `app/src/main/AndroidManifest.xml`: INTERNET
- `ui/navigation/SheberNavHost.kt`: Route соединяет ViewModel и Compose
- `ui/screens/LeadListScreen.kt`: кнопка API и отображение данных на **старом главном экране**

## Проверка преподавателю
1. В Android Studio откройте существующий проект и замените указанные файлы. Выполните Gradle Sync.
2. С интернетом нажмите «Контакты из API». Должны появиться имена, адреса электронной почты и телефоны из API.
3. Включите авиарежим и выключите Wi-Fi (Android может оставлять Wi-Fi включённым даже в авиарежиме).
4. Нажмите «Загрузить из интернета» / «Повторить» (либо переключитесь «Мои заявки» → «Контакты из API»). Должна появиться ошибка «Нет подключения к интернету», приложение не должно падать.
5. Верните интернет и нажмите «Повторить».

## Для защиты
- API response: JSON object `{ "users": [...] }`, а не прямой массив; DTO ContactsResponse содержит `users`.
- Retrofit `@GET("users?limit=12")` выполняет suspend GET.
- `viewModelScope.launch` работает в ViewModel, Compose только отображает `RemoteContactsUiState`.
- `IOException` и `HttpException` обрабатываются отдельно.
- `LeadListRoute` наблюдает `StateFlow` с `collectAsStateWithLifecycle`.

## Ограничение
Android SDK и сборка в данной среде не запускались. Реальный endpoint не удалось проверить здесь, поэтому проверьте доступность и совместимость в Android Studio.

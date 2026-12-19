# SIS7 Part 2 — SHEBER CRM (RU)

## Что реализовано
- Firestore: заявки пользователя хранятся в `users/{uid}/leads`.
- Репозиторий за интерфейсом `LeadDataRepository`; FirebaseFirestore и FirebaseAuth передаются через Koin.
- Live list: `snapshots()` -> `Flow<List<Lead>>` -> `StateFlow` в ViewModel через `map`, `catch`, `stateIn(WhileSubscribed(5_000))`.
- Добавление заявки, изменение статуса и удаление.
- Модель Firestore `LeadDocument`: все поля имеют default, `@DocumentId val id: String = ""`.
- Rules в `firestore.rules`: чтение/запись только владельцу `users/{userId}/**`.
- FCM: сервис зарегистрирован в Manifest, сохраняет токен в `users/{uid}.fcmToken`; токен сохраняется после успешного sign-in/sign-up и при `onNewToken`.
- Android 13+: запрос POST_NOTIFICATIONS показывается после успешной авторизации.
- Analytics: SCREEN_VIEW для списка, деталей и формы; custom events `lead_created`, `lead_status_changed`, `lead_deleted`, по одному параметру каждый.

## Настройка Firebase Console (обязательно)
1. Firebase Console -> Firestore Database -> Rules: вставить содержимое `firestore.rules` и Publish.
2. Убедиться, что Firestore создан в Production mode, не Test mode.
3. Authentication -> Email/Password включён.
4. Для FCM теста: Messaging -> New campaign -> Notifications -> Send test message; использовать registration token из Logcat/полученного token.
5. Analytics DebugView: выполнить `adb shell setprop debug.firebase.analytics.app com.masterfixx.shebercrm`, затем открыть приложение. Обычные отчёты могут обновляться не сразу.

## Проверка
1. Войти в аккаунт.
2. Создать заявку -> открыть Firestore Console -> `users/<UID>/leads` и проверить документ.
3. Изменить статус или удалить заявку в приложении.
4. Изменить поле документа в Console и убедиться, что UI обновился без ручного Refresh.
5. Проверить Rules Playground: UID владельца разрешён, другой UID запрещён.
6. Отправить FCM test message при приложении в фоне и на переднем плане.
7. В Analytics DebugView проверить SCREEN_VIEW и custom events.

## Фото объекта
Камера из предыдущей практики сохранена. Bitmap сохраняется в локальную папку приложения, а Firestore хранит local path. Фото не загружается в облако Firebase Storage и не переносится автоматически на другое устройство; SIS7 не требует Storage.

## Финальная проверка Notifications и Analytics

Подробная инструкция для тестирования FCM в открытом приложении и в фоне, проверки токена в Firestore/Logcat и событий в Firebase Analytics DebugView находится в файле `SIS7_PART2_FCM_ANALYTICS_TEST_RU.md`. Перед защитой выполни оба сценария по этому чек-листу.

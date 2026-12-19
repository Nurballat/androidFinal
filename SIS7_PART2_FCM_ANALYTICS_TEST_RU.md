# SIS7 Part 2 — финальная проверка Notifications и Analytics

Этот файл — практический чек-лист перед защитой. В коде проекта:

- FCM token запрашивается после успешного входа и записывается в `users/{uid}` в поле `fcmToken` через `SetOptions.merge()`;
- обновлённый token сохраняется из `PushService.onNewToken()`;
- в debug-сборке token выводится в Logcat с тегом `SIS7_FCM`;
- `PushService.onMessageReceived()` создаёт уведомление для сообщения, полученного при открытом приложении;
- Firebase Analytics записывает `SCREEN_VIEW` для login, leads, lead_detail и add_lead;
- custom events: `user_sign_in`, `user_sign_up`, `lead_created`, `lead_status_changed`, `lead_deleted`. У каждого события есть параметр;
- в Analytics не передаются имя клиента, телефон, адрес или ID заявки.

## A. Проверить push notifications

1. Запусти приложение на реальном Android-телефоне или эмуляторе с Google Play Services.
2. Войди в SHEBER CRM. На Android 13+ разреши уведомления, если появится системный запрос.
3. Открой Firebase Console → Firestore Database → `users` → документ с UID текущего пользователя.
4. Убедись, что поле `fcmToken` заполнено.
5. Альтернативно открой Android Studio → Logcat и поставь фильтр `SIS7_FCM`. В debug-сборке будет строка `SIS7_FCM_TOKEN=...`; скопируй полный токен.
6. В Firebase Console открой Messaging / Notifications, создай тестовое notification message и используй **Send test message**. Вставь токен.
7. Сначала отправь сообщение, когда приложение открыто. Уведомление должно появиться; в Logcat ищи `FCM message received` и `Notification displayed`.
8. Нажми Home, чтобы приложение было в фоне, и отправь второе сообщение. Notification message в фоне обычно отображается Android системой в панели уведомлений.

Если уведомление не видно:
- проверь разрешение Notifications в настройках Android для SHEBER CRM;
- проверь, что `fcmToken` актуальный и скопирован целиком;
- проверь Logcat по `SIS7_FCM`;
- убедись, что тестируешь устройство с Google Play Services и интернетом.

## B. Проверить Analytics

1. Подключи устройство/эмулятор к компьютеру с Android SDK Platform Tools.
2. В Terminal выполни:

   ```bash
   adb shell setprop debug.firebase.analytics.app com.masterfixx.shebercrm
   ```

3. Перезапусти приложение и выполни действия: вход, открытие списка, создание заявки, изменение статуса и удаление тестовой заявки.
4. Firebase Console → Analytics → DebugView. Выбери своё debug-устройство.
5. Проверь события `screen_view`, `user_sign_in` или `user_sign_up`, `lead_created`, `lead_status_changed`, `lead_deleted`. Открой событие и посмотри его параметр.
6. После демонстрации можно отключить debug-режим:

   ```bash
   adb shell setprop debug.firebase.analytics.app .
   ```

DebugView показывает события почти сразу. Обычные отчёты Analytics могут обновляться с задержкой.

## Что сказать преподавателю

**Notifications:** “After sign-in, the app gets the FCM token and saves it under the user's UID in Firestore. The Firebase messaging service handles incoming messages. I tested notifications in foreground and background.”

**Analytics:** “I track screen views and real app actions, such as creating a lead, changing its status, and deleting it. Each custom event has a parameter. I do not send personal customer data to Analytics.”

**Architecture:** “Firebase Analytics is provided through Koin and injected into ViewModels through the AnalyticsTracker interface. The Firebase messaging service is created by Android, so it uses Firebase instances directly, as the assignment allows.”

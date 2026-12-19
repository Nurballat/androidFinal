# SIS7 Part 2 — Defense (RU / simple EN)

## Русский
В Part 2 я подключил Cloud Firestore к SHEBER CRM. Заявки сохраняются в коллекции `users/{uid}/leads`, поэтому каждый пользователь работает только со своими данными. Я создал интерфейс `LeadDataRepository` и Firebase-реализацию, а зависимости передаются через Koin.

Репозиторий использует Firestore `snapshots()`, поэтому изменения приходят в приложение автоматически. ViewModel преобразует Flow в StateFlow с Loading, Success и Error через `map`, `catch` и `stateIn`.

Пользователь может создать заявку, изменить её статус и удалить её. Firestore Security Rules проверяют, что UID вошедшего пользователя совпадает с userId в пути документа.

Также я добавил Firebase Cloud Messaging: сервис получает сообщения, сохраняет FCM token пользователя и показывает уведомления. Firebase Analytics записывает просмотры экранов и события создания, изменения статуса и удаления заявки.

## Simple English
In SIS7 Part 2, I connected Cloud Firestore to SHEBER CRM.
Leads are stored in `users/{uid}/leads`. Every user has their own data.
I created a repository interface and a Firebase repository. Koin provides the dependencies.
The repository uses Firestore snapshots, so the list updates automatically.
The ViewModel exposes StateFlow with Loading, Success and Error states.
Users can create, update and delete leads.
Security Rules allow access only to the owner.
I also added push notifications with Firebase Cloud Messaging and event tracking with Firebase Analytics.

## Demo sequence
1. Show Koin `FirebaseModule` and `LeadDataRepository` binding.
2. Show `LeadDocument` and its default values / `@DocumentId`.
3. Create a lead in app and show it in Firestore Console under the current UID.
4. Change its status, then edit a field in Console and show live UI update.
5. Show `firestore.rules` and Rules Playground owner/other-user tests.
6. Show registered `PushService`, FCM token field and test notification.
7. Open Analytics DebugView and show events.

## Questions
- Why `users/{uid}/leads`? It scopes each user's records to their UID.
- What is `snapshots()`? A Flow of changes to a Firestore query.
- Why `stateIn`? It shares the upstream Flow as a StateFlow for Compose and has a defined initial state/lifecycle.
- What does `@DocumentId` do? It maps the Firestore document ID into the model's id field.
- Why use Security Rules? UI checks are not security; rules enforce access on Firebase servers.
- Why does FCM token get saved? Firebase needs the device token as the target for push delivery.
- What does Analytics collect? Screen views and app-action events, without customer personal data.

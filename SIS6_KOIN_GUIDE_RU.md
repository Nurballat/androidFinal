# SIS6 — Dependency Injection with Koin (SHEBER CRM)

## Что сделано
- Добавлены Koin 4.0.0 dependencies через Version Catalog и BOM.
- Создан `SheberApplication`, в котором запускается Koin (`startKoin`).
- `SheberApplication` зарегистрирован в AndroidManifest.xml.
- Созданы два DI-модуля в пакете `di/`: `NetworkModule.kt` и `AppModule.kt`.
- `OkHttpClient`, `Retrofit` и `ContactsApiService` объявлены через `single`.
- `ContactsRepository` — интерфейс; Koin связывает его с `ContactsRepositoryImpl`.
- Репозитории и ViewModels получают зависимости через конструкторы.
- Все три ViewModel получаются через Koin `viewModel { ... }`, а Compose получает их через `koinViewModel()`.
- Удалён старый объект `ContactsApi`, который самостоятельно собирал Retrofit.
- SIS5 состояния загрузки, успеха, ошибки и retry не переписывались; логика RemoteContactsViewModel сохранена.
- Функция камеры из предыдущей работы сохранена.

## Основные файлы для показа
1. `di/NetworkModule.kt` — singleton сетевых объектов.
2. `di/AppModule.kt` — регистрации репозиториев и ViewModels.
3. `SheberApplication.kt` — запуск Koin.
4. `AndroidManifest.xml` — регистрация Application.
5. `RemoteContactsViewModel.kt` — constructor injection через `ContactsRepository`.
6. `ContactsRepositoryImpl.kt` — constructor injection через `ContactsApiService`.
7. `SheberNavHost.kt` — вызовы `koinViewModel()`.

## Сборка и демонстрация
Открой проект в Android Studio, дождись Gradle Sync и запусти приложение. Проверь:
- главный список заявок и Loading/Success;
- переключатель тестовой ошибки и экран Error/Retry;
- загрузку внешних контактов;
- создание заявки с фотографией.

Если появляется `KoinApplication has not been started`, проверь `android:name=".SheberApplication"` в manifest.
Если `No definition found for ContactsRepository`, проверь `single<ContactsRepository> { ContactsRepositoryImpl(get()) }`.

## Git: отдельная ветка задания
Из корня репозитория:
```bash
git switch -c sis6-koin
git add .
git commit -m "Refactor dependencies with Koin for SIS6"
git push -u origin sis6-koin
```
Перед `git add` проверь `git status`, чтобы в ветку попал только SIS6 DI-refactor.

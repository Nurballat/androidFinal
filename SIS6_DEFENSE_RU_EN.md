# SIS6 Koin — защита (короткая шпаргалка)

## Английское выступление (A2)
Hello. For SIS6, I added dependency injection to my SHEBER CRM application using Koin.

Before this task, some classes created their dependencies by themselves. Now Koin creates these objects and provides them through constructors.

I created two modules. The network module provides OkHttp, Retrofit and the API service as singletons. The app module provides repositories and ViewModels.

I created an Application class and started Koin there. I also registered this class in the Android Manifest.

The ViewModels receive repositories through their constructors, and Compose screens get ViewModels with `koinViewModel()`.

The app keeps the same loading, success and error states. Thank you.

## Важные определения
- **Dependency** — объект, который нужен другому классу для работы.
- **Dependency Injection (DI)** — объект получает необходимые зависимости извне, вместо того чтобы создавать их самостоятельно.
- **Koin** — DI-библиотека для Kotlin/Android, которая регистрирует и предоставляет объекты.
- **Module** — место, где описываем, как Koin должен создавать и отдавать объекты.
- **Constructor injection** — передача зависимости через параметры конструктора.
- **Singleton / `single`** — один экземпляр объекта в контейнере Koin.
- **`viewModel {}`** — регистрация ViewModel с жизненным циклом ViewModel.
- **`koinViewModel()`** — получение зарегистрированной ViewModel в Compose.

## Вопросы преподавателя

### 1. What is dependency injection?
It means a class receives its dependencies from outside instead of creating them itself.

### 2. Why do we use Koin?
Koin creates and provides dependencies in one place. It makes classes easier to maintain and test.

### 3. What is a Koin module?
A module is a place where we define how Koin provides objects.

### 4. Why is Retrofit declared with `single`?
Because we need one shared Retrofit instance, not a new one for every request or class.

### 5. Why is a ViewModel declared with `viewModel` and not `single`?
A ViewModel has a special lifecycle. Koin creates it using the ViewModel lifecycle rules.

### 6. What is the difference between `single` and `factory`?
`single` gives the same shared instance. `factory` creates a new instance every time it is requested.

### 7. Why does the ViewModel depend on the repository interface?
It depends on the contract, not on a specific implementation. We can replace the implementation more easily.

### 8. What does `get()` mean in a Koin module?
It asks Koin to provide the dependency required by the constructor.

### 9. Why do we need an Application class?
It is the application entry point where I start Koin and register the modules.

### 10. What happens if the Application class is not registered in Manifest?
Koin may not start, and the app can crash when it requests a ViewModel.

### 11. Did you change the Loading, Success and Error logic?
No. I kept the SIS5 states and loading/error behavior. I changed how dependencies are provided.

### 12. What is the disadvantage of resolving dependencies at runtime?
Some missing definitions can be found only when the app runs. We can reduce this risk with tests that verify the Koin graph.

## Что открыть на демонстрации
1. `di/NetworkModule.kt` — показать `single` для OkHttp, Retrofit и API.
2. `di/AppModule.kt` — показать интерфейс repository binding и `viewModel` registrations.
3. `SheberApplication.kt` — показать `startKoin` и `modules(...)`.
4. `AndroidManifest.xml` — показать `android:name=".SheberApplication"`.
5. `RemoteContactsViewModel.kt` — показать `private val repository: ContactsRepository` в конструкторе.
6. `SheberNavHost.kt` — показать `koinViewModel()`.
7. Запустить приложение и показать сохранённые Loading/Success/Error состояния.

# SIS7 Part 1 — Defense (simple English + Russian notes)

## Presentation
Hello. For SIS7 Part 1, I connected Firebase to my SHEBER CRM application.

I added Firebase Authentication with email and password. The user can sign in or create an account.

I use Koin for dependency injection. FirebaseAuth, FirebaseFirestore and FirebaseAnalytics are registered as single instances in a Firebase module.

The ViewModel receives AuthRepository through its constructor. The repository interface hides Firebase implementation details from the ViewModel.

The application keeps the user's session. After reopening the app, Firebase returns the current user, and the app opens the main screen. The user can also sign out.

I added loading state and readable error messages. Thank you.

## Russian meaning
Я подключил Firebase к SHEBER CRM. Добавил регистрацию и вход по email/паролю. Firebase SDK объекты зарегистрированы в Koin как single. ViewModel получает AuthRepository через конструктор. Firebase сохраняет сессию, поэтому после повторного запуска вошедший пользователь сразу попадает на главный экран. Есть loading, понятные ошибки и выход из аккаунта.

## Questions
Q: What is Firebase Authentication?
A: It provides user registration and sign-in.

Q: What is UID?
A: UID is a unique ID for a Firebase user.

Q: What is AuthRepository?
A: It is an interface for authentication operations.

Q: Why do you use Koin?
A: Koin creates dependencies and injects them into classes.

Q: What does single mean in Koin?
A: It creates one shared instance.

Q: How is the session saved?
A: Firebase Authentication keeps the user's session automatically.

Q: What happens after sign out?
A: Firebase signs out the user and the app shows the login screen.

Q: Why do you show friendly errors?
A: The user can understand and fix the problem. I do not show raw technical exceptions.

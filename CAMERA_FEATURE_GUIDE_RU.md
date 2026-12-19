# Функция камеры в SHEBER CRM

## Что добавлено
- В форме создания заявки появился блок «Фото объекта».
- Кнопка «Сделать фото» открывает системное приложение камеры Android.
- После съёмки миниатюра показывается в форме; фото можно переснять или удалить.
- При сохранении заявки фотография прикрепляется к объекту Lead.
- На экране деталей заявки фотография отображается в блоке «Фото объекта».

## Как это работает
1. `AddLeadScreen.kt` использует `rememberLauncherForActivityResult` и `ActivityResultContracts.TakePicturePreview()`.
2. Системная камера возвращает небольшой `Bitmap`.
3. `AddLeadScreen` передаёт Bitmap в `AddLeadViewModel.onPhotoCaptured()`.
4. `AddLeadViewModel` хранит снимок в `AddLeadUiState.sitePhoto`.
5. При нажатии «Создать заявку» снимок передаётся через `SheberNavHost` в `LeadListViewModel` и `LeadRepository`.
6. Снимок сохраняется в поле `Lead.sitePhoto` и отображается в `LeadDetailScreen.kt`.

## Почему нет CAMERA permission в AndroidManifest?
В этой реализации используется `ActivityResultContracts.TakePicturePreview()`, который запускает внешнее системное приложение камеры. Доступ к камере предоставляет само приложение камеры; SHEBER CRM получает только возвращённый Bitmap. Поэтому приложению не требуется напрямую запрашивать `android.permission.CAMERA`. Если в будущем встроить CameraX и управлять камерой непосредственно внутри приложения, тогда потребуется CAMERA permission и runtime-запрос.

## Ограничение текущей версии
`TakePicturePreview()` возвращает уменьшенную миниатюру, а фото хранится в оперативной памяти вместе с заявкой. Поскольку текущий `LeadRepository` также хранит заявки только в памяти, фото не переживает полное завершение процесса приложения. Для production-версии нужно сохранять изображение во внутреннее хранилище, а в `Lead` хранить путь/URI файла.

## Как демонстрировать преподавателю
1. Открой «Новая заявка».
2. Заполни имя, телефон и адрес.
3. Нажми «Сделать фото» и сделай снимок.
4. Покажи миниатюру; при желании продемонстрируй «Переснять» и «Удалить».
5. Создай заявку.
6. Открой созданную заявку и покажи сохранённое фото в деталях.

## Файлы, которые изменены
- `model/Lead.kt`
- `data/LeadRepository.kt`
- `ui/viewmodel/AddLeadViewModel.kt`
- `ui/viewmodel/LeadListViewModel.kt`
- `ui/screens/AddLeadScreen.kt`
- `ui/screens/LeadDetailScreen.kt`
- `ui/navigation/SheberNavHost.kt`

# SHEBER CRM — SIS4 MVVM refactor

This is the SIS3 SHEBER CRM app refactored for SIS4. Original three screens and their existing styling are kept.

## Architecture

See [design/ARCHITECTURE.md](design/ARCHITECTURE.md). Routes connect the lifecycle-aware ViewModel to stateless `LeadListScreen`.

Trace a tap: `LeadListScreen` FilterChip -> `onStatusSelected` lambda -> `LeadListRoute` -> `LeadListViewModel.onStatusSelected()` -> `_uiState.update { it.copy(...) }` -> combined `StateFlow` -> `collectAsStateWithLifecycle()` -> `LeadListScreen` recomposes.

## Four cases to demonstrate
1. **Loading**: launch app or tap **Обновить**, visible progress indicator during simulated 1.2 s delay.
2. **Content**: 12 original sample leads appear.
3. **Empty**: search for a nonsense name, e.g. `zzzz-no-match`, or select **Избранные** before adding any favorites.
4. **Error**: switch **Тест ошибки** on. Toggle it off to recover. Tap **Повторить** to retry.

Four separate previews are in `ui/screens/LeadListScreen.kt`.

## Rotation and Logcat proof — fill using your actual device
Filter status and search query and favorites live in activity-scoped ViewModel. Rotate the device: Activity is destroyed and recreated, but the same ViewModel instance remains for configuration changes. `SIS4_Activity` should log `onPause`, `onStop`, `onDestroy`, then `onCreate`, `onStart`, `onResume`; `SIS4_ViewModel init` does not recur on that rotation and `onCleared` should not appear. ViewModel is **not guaranteed** to survive process death.

**Real Logcat output (paste here after running on emulator/device):**

```text
[Paste actual SIS4_Activity and SIS4_ViewModel Logcat lines here; do not invent them.]
```

## What to demonstrate in defense
- Tap the heart on a lead, then select **Избранные** to see only marked leads. Tap the heart again to remove it.
- Show search, filter (including favorites), favorite; rotate the phone and show all three persist.
- Show loading, empty search, and simulated error plus Retry.
- Open 4 `@Preview` functions without running app.
- Explain private MutableStateFlow vs public StateFlow and the path of one click.
- Make a small live code change yourself, e.g. add a count to TopAppBar.

## Limitations
- Data is in memory, not durable after process death.
- `AddLeadScreen` has its own `AddLeadViewModel` and `AddLeadUiState`, so form values also survive normal rotation. `LeadDetailScreen` receives a nullable `Lead` value rather than finding it itself.
- Actual Android build, emulator screenshots, device logs and Git commits need to be executed on the student's machine.

## Favorites filter (SIS4 update)
- The **Избранные** chip is in the same filter row as status chips. It displays only favorite lead IDs, and text search still applies.
- Choosing a status chip turns favorites-only mode off; choosing **Избранные** clears the status filter.
- Favorite IDs and the active favorites mode live in the ViewModel, not in Compose `remember`, so they survive normal screen rotation (but not process death).
- The **Тест ошибки** switch remains available for the defense to demonstrate the required Error state.


## Next assignment: Clean Architecture for REST API
See [CLEAN_ARCHITECTURE_GUIDE_RU.md](CLEAN_ARCHITECTURE_GUIDE_RU.md). Network feature now has domain interface/model, data implementation/DTO and presentation state Loading/Success/Error.

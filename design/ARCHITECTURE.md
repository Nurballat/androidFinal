# SIS4 — Architecture before implementation

```mermaid
flowchart TD
  UI[LeadListScreen — view] -->|onSearchChange / onStatusSelected / onFavoriteClick / onRetry| VM[LeadListViewModel]
  VM -->|LeadListUiState via StateFlow| UI
  VM <-->|refresh / addLead / leads| REPO[LeadRepository]
  REPO --> DATA[(In-memory sampleLeads)]
  NAV[SheberNavHost / LeadListRoute] --> VM
  NAV --> UI
  NAV --> DETAIL[LeadDetailScreen]
  NAV --> ADD[AddLeadScreen]
```

## Screens
- LeadListScreen: list, search, filter, favorite, loading/content/empty/error
- LeadDetailScreen: client and camera installation details
- AddLeadScreen: create lead form

## ViewModels
- LeadListViewModel: list, filters, favorites, refresh, creation; shared by the navigation owner
- AddLeadViewModel: form fields and events for the Add screen

## UiState fields
`leads: List<Lead>`, `searchQuery: String`, `selectedStatus: LeadStatus?`, `favoriteIds: Set<Int>`, `showFavoritesOnly: Boolean`, `isLoading: Boolean`, `error: String?`; derived `isEmpty`.

## Events
`onSearchChange`, `onStatusSelected`, `onFavoriteClick`, `onFavoritesFilterClick`, `onRetry (refresh)`, `onSimulatedErrorChange`, `addLead`.

## Repository
`LeadRepository`: single in-memory source of truth, emits `StateFlow<List<Lead>>`, simulates network latency with `delay(1200)`, and may throw a simulated error.

## Trace one click
User taps the **Новые** filter in LeadListScreen. UI invokes `onStatusSelected(LeadStatus.NEW)`. LeadListRoute forwards it to `LeadListViewModel.onStatusSelected`. ViewModel updates private `_uiState` with `copy(selectedStatus = ...)`. `combine` recalculates visible leads using repository data; public `uiState` emits; `collectAsStateWithLifecycle()` triggers UI recomposition.

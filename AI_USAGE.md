# AI usage — SIS4

AI assistance was used to propose the MVVM refactor, Repository, StateFlow, stateless lead list, Previews, architecture plan and README. Review and revise this document to truthfully describe **your own work** and which output you understood or changed.

**Example of code in the wrong layer:** In SIS3 `LeadListScreen` used `remember { mutableStateOf<LeadStatus?>(null) }` for the selected filter and filtered the list in the composable. SIS4 moved the filter to `LeadListViewModel.onStatusSelected` and filter computation into the ViewModel's `combine()` chain. The screen now only renders `uiState.leads`.

## Questions to answer yourself (matching the SIS3 AI form)
- Which AI tool/prompt did you use?
- Which generated suggestions did you keep or reject?
- What code did you change and why?
- Which pieces can you explain without AI?

**Important:** This is a starter. Replace generic answers with factual examples from your own edits before submission.

package com.masterfixx.shebercrm.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.masterfixx.shebercrm.presentation.RemoteContactsViewModel
import com.masterfixx.shebercrm.presentation.settings.SettingsViewModel
import com.masterfixx.shebercrm.ui.screens.AddLeadScreen
import com.masterfixx.shebercrm.ui.screens.LeadDetailScreen
import com.masterfixx.shebercrm.ui.screens.LeadListScreen
import com.masterfixx.shebercrm.ui.screens.SettingsScreen
import com.masterfixx.shebercrm.ui.viewmodel.AddLeadViewModel
import com.masterfixx.shebercrm.ui.viewmodel.LeadListViewModel
import org.koin.androidx.compose.koinViewModel

private object Routes {
    const val LIST = "list"
    const val ADD = "add"
    const val SETTINGS = "settings"
    const val LEAD_ID = "leadId"
    const val DETAIL = "detail/{$LEAD_ID}"
    fun detail(id: Int) = "detail/$id"
}

private const val TRANSITION_MS = 280

/** Route owns VM dependency. Pure LeadListScreen has no knowledge of ViewModel. */
@Composable
private fun LeadListRoute(
    viewModel: LeadListViewModel,
    contactsViewModel: RemoteContactsViewModel,
    onLeadClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val remoteState by contactsViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.logScreen("leads") }
    LeadListScreen(
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onStatusSelected = viewModel::onStatusSelected,
        onFavoriteClick = viewModel::onFavoriteClick,
        onFavoritesFilterClick = viewModel::onFavoritesFilterClick,
        onRetry = viewModel::refresh,
        onLeadClick = onLeadClick,
        onAddClick = onAddClick,
        remoteState = remoteState,
        onRemoteOpen = contactsViewModel::showContacts,
        onRemoteClose = contactsViewModel::showLeads,
        onRemoteRetry = contactsViewModel::refresh,
        onSettingsClick = onSettingsClick,
        onOperationErrorShown = viewModel::onOperationErrorShown
    )
}

@Composable
fun SheberNavHost(onSignOut: () -> Unit = {}) {
    val navController = rememberNavController()
    // Activity-owned VM shared by list, detail and add destinations and retained on rotation.
    val leadViewModel: LeadListViewModel = koinViewModel()
    val contactsViewModel: RemoteContactsViewModel = koinViewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST,
        // Forward: new screen slides in from the right; back: it slides out to the right.
        enterTransition = { slideIntoContainer(SlideDirection.Start, tween(TRANSITION_MS)) + fadeIn(tween(TRANSITION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MS)) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End, tween(TRANSITION_MS)) + fadeOut(tween(TRANSITION_MS)) }
    ) {
        composable(Routes.LIST) {
            LeadListRoute(
                leadViewModel, contactsViewModel,
                onLeadClick = { navController.navigate(Routes.detail(it)) },
                onAddClick = { navController.navigate(Routes.ADD) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.SETTINGS) {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val listState by leadViewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { leadViewModel.logScreen("settings") }
            SettingsScreen(
                settings = settings,
                onThemeModeSelected = settingsViewModel::onThemeModeSelected,
                onSortOrderSelected = settingsViewModel::onSortOrderSelected,
                onBackClick = { navController.popBackStack() },
                simulatedError = listState.simulatedError,
                onSimulatedErrorChange = leadViewModel::onSimulatedErrorChange,
                onSignOut = onSignOut
            )
        }
        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument(Routes.LEAD_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.LEAD_ID) ?: -1
            // Collecting the state makes this screen recompose when the lead changes (e.g. new status).
            val listState by leadViewModel.uiState.collectAsStateWithLifecycle()
            val lead = remember(listState) { leadViewModel.findLead(id) }
            LaunchedEffect(Unit) { leadViewModel.logScreen("lead_detail") }
            LeadDetailScreen(
                lead = lead,
                onBackClick = { navController.popBackStack() },
                onStatusChange = { leadViewModel.updateStatus(id, it) },
                onDelete = { leadViewModel.deleteLead(id); navController.popBackStack() }
            )
        }
        composable(Routes.ADD) {
            val addViewModel: AddLeadViewModel = koinViewModel()
            val addState by addViewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { leadViewModel.logScreen("add_lead") }
            AddLeadScreen(
                uiState = addState,
                onNameChange = addViewModel::onNameChange,
                onPhoneChange = addViewModel::onPhoneChange,
                onAddressChange = addViewModel::onAddressChange,
                onObjectTypeChange = addViewModel::onObjectTypeChange,
                onCameraCountChange = addViewModel::onCameraCountChange,
                onCameraTypeChange = addViewModel::onCameraTypeChange,
                onRecorderChange = addViewModel::onRecorderChange,
                onPhotoCaptured = addViewModel::onPhotoCaptured,
                onPhotoRemoved = addViewModel::onPhotoRemoved,
                onBackClick = { navController.popBackStack() },
                onSaveClick = {
                    if (addViewModel.validate()) {
                        with(addState) {
                            leadViewModel.addLead(
                                name.trim(), phone.trim(), address.trim(), objectType,
                                cameraCount, cameraType, recorder, sitePhoto
                            )
                        }
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

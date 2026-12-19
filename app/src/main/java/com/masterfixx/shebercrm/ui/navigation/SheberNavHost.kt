package com.masterfixx.shebercrm.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import org.koin.androidx.compose.koinViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.masterfixx.shebercrm.ui.screens.AddLeadScreen
import com.masterfixx.shebercrm.ui.screens.LeadDetailScreen
import com.masterfixx.shebercrm.ui.screens.LeadListScreen
import com.masterfixx.shebercrm.ui.screens.SettingsScreen
import com.masterfixx.shebercrm.presentation.settings.SettingsViewModel
import com.masterfixx.shebercrm.ui.viewmodel.LeadListViewModel
import com.masterfixx.shebercrm.presentation.RemoteContactsViewModel
import com.masterfixx.shebercrm.ui.viewmodel.AddLeadViewModel

private object Routes {
    const val LIST = "list"
    const val ADD = "add"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{leadId}"
    fun detail(id: Int) = "detail/$id"
}

/** Route owns VM dependency. Pure LeadListScreen has no knowledge of ViewModel. */
@Composable
private fun LeadListRoute(
    viewModel: LeadListViewModel,
    contactsViewModel: RemoteContactsViewModel,
    onLeadClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val remoteState by contactsViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.logScreen("leads") }
    LeadListScreen(
        remoteState = remoteState,
        onRemoteOpen = contactsViewModel::showContacts,
        onRemoteClose = contactsViewModel::showLeads,
        onRemoteRetry = contactsViewModel::refresh,
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onStatusSelected = viewModel::onStatusSelected,
        onFavoriteClick = viewModel::onFavoriteClick,
        onFavoritesFilterClick = viewModel::onFavoritesFilterClick,
        onRetry = viewModel::refresh,
        onSimulatedErrorChange = viewModel::onSimulatedErrorChange,
        onLeadClick = onLeadClick,
        onAddClick = onAddClick,
        onSettingsClick = onSettingsClick,
        onSignOut = onSignOut,
        onOperationErrorShown = viewModel::onOperationErrorShown
    )
}

@Composable
fun SheberNavHost(onSignOut: () -> Unit = {}) {
    val navController = rememberNavController()
    // Activity-owned VM shared by the three destinations and retained on rotation.
    val leadViewModel: LeadListViewModel = koinViewModel()
    val contactsViewModel: RemoteContactsViewModel = koinViewModel()

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            LeadListRoute(leadViewModel, contactsViewModel,
                onLeadClick = { navController.navigate(Routes.detail(it)) },
                onAddClick = { navController.navigate(Routes.ADD) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onSignOut = onSignOut
            )
        }
        composable(Routes.SETTINGS) {
            val settingsViewModel: SettingsViewModel = koinViewModel()
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { leadViewModel.logScreen("settings") }
            SettingsScreen(
                settings = settings,
                onThemeModeSelected = settingsViewModel::onThemeModeSelected,
                onSortOrderSelected = settingsViewModel::onSortOrderSelected,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Routes.DETAIL,
            arguments = listOf(navArgument("leadId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("leadId") ?: -1
            val lead = leadViewModel.findLead(id)
            LaunchedEffect(Unit) { leadViewModel.logScreen("lead_detail") }
            LeadDetailScreen(
                leadId = id,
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
                onSaveClick = { name, phone, address, objectType, cameraCount, cameraType, recorder, sitePhoto ->
                    leadViewModel.addLead(name, phone, address, objectType, cameraCount, cameraType, recorder, sitePhoto)
                    navController.popBackStack()
                }
            )
        }
    }
}

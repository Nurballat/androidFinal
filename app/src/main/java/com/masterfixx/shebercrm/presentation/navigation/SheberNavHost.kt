package com.masterfixx.shebercrm.presentation.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.presentation.auth.LoginScreen
import com.masterfixx.shebercrm.presentation.auth.LoginViewModel
import com.masterfixx.shebercrm.presentation.contacts.RemoteContactsViewModel
import com.masterfixx.shebercrm.presentation.leads.AddLeadScreen
import com.masterfixx.shebercrm.presentation.leads.AddLeadViewModel
import com.masterfixx.shebercrm.presentation.leads.LeadDetailScreen
import com.masterfixx.shebercrm.presentation.leads.LeadDetailViewModel
import com.masterfixx.shebercrm.presentation.leads.LeadListScreen
import com.masterfixx.shebercrm.presentation.leads.LeadListViewModel
import com.masterfixx.shebercrm.presentation.settings.SettingsScreen
import com.masterfixx.shebercrm.presentation.settings.SettingsViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

private object Routes {
    const val LOGIN = "login"
    /** Nested graph of everything behind sign-in. */
    const val MAIN = "main"
    const val LIST = "list"
    const val ADD = "add"
    const val SETTINGS = "settings"
    const val LEAD_ID = LeadDetailViewModel.LEAD_ID_ARG
    const val DETAIL = "detail/{$LEAD_ID}"
    fun detail(id: String) = "detail/${Uri.encode(id)}"
}

private const val TRANSITION_MS = 280

/**
 * ViewModels shared by the destinations of the signed-in graph. They are scoped to the
 * graph's back stack entry, so they survive rotation and moving between list, detail and
 * form, and are cleared on sign-out together with the previous user's data.
 */
@Composable
private inline fun <reified T : androidx.lifecycle.ViewModel> NavBackStackEntry.mainGraphViewModel(
    navController: NavHostController
): T {
    val graphEntry = remember(this) { navController.getBackStackEntry(Routes.MAIN) }
    return koinViewModel(viewModelStoreOwner = graphEntry)
}

/** Route owns VM dependency. Pure LeadListScreen has no knowledge of ViewModel. */
@Composable
private fun LeadListRoute(
    viewModel: LeadListViewModel,
    contactsViewModel: RemoteContactsViewModel,
    onLeadClick: (String) -> Unit,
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
fun SheberNavHost(
    loginViewModel: LoginViewModel,
    isAuthenticated: Boolean,
    navController: NavHostController = rememberNavController()
) {
    // The start destination is chosen once; later session changes navigate and clear the stack,
    // so Back never returns to the login screen after sign-in (or to leads after sign-out).
    val startDestination = remember { if (isAuthenticated) Routes.MAIN else Routes.LOGIN }
    LaunchedEffect(isAuthenticated) {
        val target = if (isAuthenticated) Routes.MAIN else Routes.LOGIN
        val alreadyThere = runCatching { navController.getBackStackEntry(target) }.isSuccess
        if (!alreadyThere) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        // Forward: new screen slides in from the right; back: it slides out to the right.
        enterTransition = { slideIntoContainer(SlideDirection.Start, tween(TRANSITION_MS)) + fadeIn(tween(TRANSITION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MS)) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End, tween(TRANSITION_MS)) + fadeOut(tween(TRANSITION_MS)) }
    ) {
        composable(Routes.LOGIN, enterTransition = { fadeIn(tween(TRANSITION_MS)) }) {
            val authState by loginViewModel.uiState.collectAsStateWithLifecycle()
            val analytics: AnalyticsTracker = koinInject()
            LaunchedEffect(Unit) { analytics.screen("login") }
            LoginScreen(
                uiState = authState,
                onSubmit = loginViewModel::submit,
                onSwitchMode = loginViewModel::switchMode
            )
        }
        navigation(startDestination = Routes.LIST, route = Routes.MAIN) {
            mainGraph(navController, onSignOut = loginViewModel::signOut)
        }
    }
}

private fun androidx.navigation.NavGraphBuilder.mainGraph(
    navController: NavHostController,
    onSignOut: () -> Unit
) {
    composable(Routes.LIST, enterTransition = { fadeIn(tween(TRANSITION_MS)) }) { entry ->
        LeadListRoute(
            viewModel = entry.mainGraphViewModel(navController),
            contactsViewModel = entry.mainGraphViewModel(navController),
            onLeadClick = { navController.navigate(Routes.detail(it)) },
            onAddClick = { navController.navigate(Routes.ADD) },
            onSettingsClick = { navController.navigate(Routes.SETTINGS) }
        )
    }
    composable(Routes.SETTINGS) { entry ->
        val leadViewModel: LeadListViewModel = entry.mainGraphViewModel(navController)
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
        arguments = listOf(navArgument(Routes.LEAD_ID) { type = NavType.StringType })
    ) {
        // The argument reaches LeadDetailViewModel through its SavedStateHandle.
        val viewModel: LeadDetailViewModel = koinViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) { viewModel.logScreen() }
        LaunchedEffect(uiState.isDeleted) { if (uiState.isDeleted) navController.popBackStack() }
        LeadDetailScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onStatusChange = viewModel::onStatusChange,
            onDelete = viewModel::onDelete,
            onRetry = viewModel::retry,
            onOperationErrorShown = viewModel::onOperationErrorShown
        )
    }
    composable(Routes.ADD) { entry ->
        val leadViewModel: LeadListViewModel = entry.mainGraphViewModel(navController)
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
                addViewModel.submit()?.let { lead ->
                    leadViewModel.addLead(lead)
                    navController.popBackStack()
                }
            }
        )
    }
}

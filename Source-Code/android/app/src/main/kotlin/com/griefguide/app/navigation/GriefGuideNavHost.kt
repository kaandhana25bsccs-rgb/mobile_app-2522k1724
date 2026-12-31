package com.griefguide.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.griefguide.app.data.AppContainer
import com.griefguide.app.ui.components.GriefGuideBottomBar
import com.griefguide.app.ui.components.GriefGuideTopBar
import com.griefguide.app.ui.screens.DatesScreen
import com.griefguide.app.ui.screens.DatesViewModel
import com.griefguide.app.ui.screens.ExercisesScreen
import com.griefguide.app.ui.screens.HomeScreen
import com.griefguide.app.ui.screens.HomeViewModel
import com.griefguide.app.ui.screens.JournalScreen
import com.griefguide.app.ui.screens.JournalViewModel
import com.griefguide.app.ui.screens.SettingsScreen
import com.griefguide.app.ui.screens.SettingsViewModel
import com.griefguide.app.ui.screens.SupportScreen
import com.griefguide.app.ui.screens.SupportViewModel
import com.griefguide.app.ui.screens.WelcomeScreen
import kotlinx.coroutines.launch

@Composable
fun GriefGuideNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val onboardingCompleted by appContainer.userPreferencesRepository
        .onboardingCompleted
        .collectAsState(initial = null)

    val resolvedOnboarding = onboardingCompleted ?: return

    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val startDestination = if (resolvedOnboarding) {
        AppDestination.Home.route
    } else {
        AppDestination.Welcome.route
    }

    val showBottomBar = currentRoute in bottomNavItems.map { it.destination.route }
    val showTopBar = currentRoute != AppDestination.Welcome.route

    val navigateToTopLevel: (AppDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            if (showTopBar) {
                val title = AppDestination.entries
                    .firstOrNull { it.route == currentRoute }
                    ?.label ?: "GriefGuide"
                GriefGuideTopBar(
                    title = title,
                    showBackButton = currentRoute == AppDestination.Settings.route,
                    onBackClick = { navController.popBackStack() },
                    showSettingsAction = currentRoute != AppDestination.Settings.route,
                    onSettingsClick = {
                        navController.navigate(AppDestination.Settings.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                GriefGuideBottomBar(
                    currentDestination = currentDestination,
                    onNavigate = navigateToTopLevel
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.Welcome.route) {
                WelcomeScreen(
                    onContinue = {
                        coroutineScope.launch {
                            appContainer.userPreferencesRepository.setOnboardingCompleted(true)
                        }
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(AppDestination.Welcome.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(AppDestination.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(appContainer.journalRepository)
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToJournal = { navigateToTopLevel(AppDestination.Journal) },
                    onNavigateToDates = { navigateToTopLevel(AppDestination.Dates) },
                    onNavigateToExercises = { navigateToTopLevel(AppDestination.Exercises) },
                    onNavigateToSupport = { navigateToTopLevel(AppDestination.Support) }
                )
            }
            composable(AppDestination.Journal.route) {
                val journalViewModel: JournalViewModel = viewModel(
                    factory = JournalViewModel.Factory(appContainer.journalRepository)
                )
                JournalScreen(viewModel = journalViewModel)
            }
            composable(AppDestination.Dates.route) {
                val datesViewModel: DatesViewModel = viewModel(
                    factory = DatesViewModel.Factory(
                        appContainer.importantDateRepository,
                        appContainer.notificationHelper
                    )
                )
                DatesScreen(viewModel = datesViewModel)
            }
            composable(AppDestination.Exercises.route) {
                ExercisesScreen()
            }
            composable(AppDestination.Support.route) {
                val supportViewModel: SupportViewModel = viewModel(
                    factory = SupportViewModel.Factory(appContainer.supportRepository)
                )
                SupportScreen(viewModel = supportViewModel)
            }
            composable(AppDestination.Settings.route) {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(
                        appContainer.userPreferencesRepository,
                        appContainer.journalRepository
                    )
                )
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}

package com.griefguide.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.griefguide.app.data.AppContainer
import com.griefguide.app.ui.screens.DatesScreen
import com.griefguide.app.ui.screens.ExercisesScreen
import com.griefguide.app.ui.screens.HomeScreen
import com.griefguide.app.ui.screens.HomeViewModel
import com.griefguide.app.ui.screens.JournalScreen
import com.griefguide.app.ui.screens.SettingsScreen
import com.griefguide.app.ui.screens.SupportScreen
import com.griefguide.app.ui.screens.WelcomeScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GriefGuideNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val showBottomBar = currentRoute in bottomNavItems.map { it.destination.route }
    val showTopBar = currentRoute != AppDestination.Welcome.route

    Scaffold(
        modifier = modifier,
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = {
                        val title = AppDestination.entries
                            .firstOrNull { it.route == currentRoute }
                            ?.label ?: "GriefGuide"
                        Text(text = title)
                    },
                    navigationIcon = {
                        if (currentRoute == AppDestination.Settings.route) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.outlined.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentRoute != AppDestination.Settings.route) {
                            IconButton(
                                onClick = {
                                    navController.navigate(AppDestination.Settings.route) {
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings"
                                )
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.destination.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.destination.label
                                )
                            },
                            label = { Text(text = item.destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Welcome.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.Welcome.route) {
                WelcomeScreen(
                    onContinue = {
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(AppDestination.Welcome.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(AppDestination.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(appContainer.getWelcomeMessageUseCase)
                )
                HomeScreen(viewModel = homeViewModel)
            }
            composable(AppDestination.Journal.route) {
                JournalScreen()
            }
            composable(AppDestination.Dates.route) {
                DatesScreen()
            }
            composable(AppDestination.Exercises.route) {
                ExercisesScreen()
            }
            composable(AppDestination.Support.route) {
                SupportScreen()
            }
            composable(AppDestination.Settings.route) {
                SettingsScreen()
            }
        }
    }
}

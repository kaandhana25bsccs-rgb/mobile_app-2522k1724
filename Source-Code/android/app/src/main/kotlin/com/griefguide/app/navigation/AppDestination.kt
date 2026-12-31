package com.griefguide.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(val route: String, val label: String) {
    Welcome("welcome", "Welcome"),
    Home("home", "Home"),
    Journal("journal", "Journal"),
    Dates("dates", "Dates"),
    Exercises("exercises", "Exercises"),
    Support("support", "Support"),
    Settings("settings", "Settings")
}

data class BottomNavItem(
    val destination: AppDestination,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(AppDestination.Home, Icons.Outlined.Home),
    BottomNavItem(AppDestination.Journal, Icons.Outlined.Book),
    BottomNavItem(AppDestination.Dates, Icons.Outlined.CalendarToday),
    BottomNavItem(AppDestination.Exercises, Icons.Outlined.SelfImprovement),
    BottomNavItem(AppDestination.Support, Icons.Outlined.FavoriteBorder)
)

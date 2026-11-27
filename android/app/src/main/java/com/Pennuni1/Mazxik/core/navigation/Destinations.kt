package com.Pennuni1.Mazxik.core.navigation

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object Game : Screen
    data object Results : Screen
    data object LevelMap : Screen
    data object Missions : Screen
    data object Collection : Screen
    data object Tutorial : Screen
    data object Settings : Screen
}

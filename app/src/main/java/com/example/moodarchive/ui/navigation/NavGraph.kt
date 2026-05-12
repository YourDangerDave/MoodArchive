package com.example.moodarchive.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moodarchive.ui.screens.splash.SplashScreen
import com.example.moodarchive.ui.screens.home.HomeScreen
import com.example.moodarchive.ui.screens.create.CreateEntryScreen
import com.example.moodarchive.ui.screens.detail.EntryDetailScreen
import com.example.moodarchive.ui.screens.calendar.CalendarScreen
import com.example.moodarchive.ui.screens.statistics.StatisticsScreen
import com.example.moodarchive.ui.screens.settings.SettingsScreen
import com.example.moodarchive.ui.screens.search.SearchScreen
import com.example.moodarchive.ui.screens.share.ShareScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object CreateEntry : Screen("create_entry")
    object Detail : Screen("detail/{entryId}") {
        fun createRoute(entryId: String) = "detail/$entryId"
    }
    object Calendar : Screen("calendar")
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
    object Search : Screen("search")
    object Share : Screen("share")
}

@Composable
fun MoodArchiveNavGraph(
    navController: NavHostController = rememberNavController(),
    isDarkTheme: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToCreate = { navController.navigate(Screen.CreateEntry.route) },
                onNavigateToDetail = { entryId ->
                    navController.navigate(Screen.Detail.createRoute(entryId))
                },
                onNavigateToCalendar = { navController.navigate(Screen.Calendar.route) },
                onNavigateToStatistics = { navController.navigate(Screen.Statistics.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onNavigateToShare = { navController.navigate(Screen.Share.route) }
            )
        }

        composable(Screen.CreateEntry.route) {
            CreateEntryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getString("entryId") ?: return@composable
            EntryDetailScreen(
                entryId = entryId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Calendar.route) {
            CalendarScreen(
                onNavigateToDetail = { entryId ->
                    navController.navigate(Screen.Detail.createRoute(entryId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Statistics.route) {
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onNavigateToDetail = { entryId ->
                    navController.navigate(Screen.Detail.createRoute(entryId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Share.route) {
            ShareScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

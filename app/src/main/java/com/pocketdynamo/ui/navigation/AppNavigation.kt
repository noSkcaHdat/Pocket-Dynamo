package com.pocketdynamo.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.pocketdynamo.ui.catprep.CatPrepScreen
import com.pocketdynamo.ui.home.HomeScreen
import com.pocketdynamo.ui.mockscores.MockScoresScreen
import com.pocketdynamo.ui.motivation.MotivationScreen
import com.pocketdynamo.ui.reminders.AddEditReminderScreen
import com.pocketdynamo.ui.reminders.RemindersScreen
import com.pocketdynamo.ui.settings.SettingsScreen
import com.pocketdynamo.ui.tasks.TasksScreen

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Filled.Home),
    BottomNavItem(Screen.Reminders, "Reminders", Icons.Filled.Notifications),
    BottomNavItem(Screen.Tasks, "Tasks", Icons.Filled.CheckCircle),
    BottomNavItem(Screen.Motivation, "Motivation", Icons.Filled.Star),
)

private const val ANIM_DURATION = 300

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            slideInHorizontally(tween(ANIM_DURATION)) { it / 4 } + fadeIn(tween(ANIM_DURATION))
        },
        exitTransition = {
            slideOutHorizontally(tween(ANIM_DURATION)) { -it / 4 } + fadeOut(tween(ANIM_DURATION))
        },
        popEnterTransition = {
            slideInHorizontally(tween(ANIM_DURATION)) { -it / 4 } + fadeIn(tween(ANIM_DURATION))
        },
        popExitTransition = {
            slideOutHorizontally(tween(ANIM_DURATION)) { it / 4 } + fadeOut(tween(ANIM_DURATION))
        }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onCatPrepClick  = { navController.navigate(Screen.CatPrep.route) }
            )
        }
        composable(Screen.Reminders.route) {
            RemindersScreen(
                onAddClick  = { navController.navigate(Screen.AddEditReminder.createRoute()) },
                onEditClick = { id -> navController.navigate(Screen.AddEditReminder.createRoute(id)) }
            )
        }
        composable(
            route = Screen.AddEditReminder.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id") ?: -1
            AddEditReminderScreen(reminderId = id, onBack = { navController.popBackStack() })
        }
        composable(Screen.Tasks.route) { TasksScreen() }
        composable(Screen.Motivation.route) { MotivationScreen() }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.CatPrep.route) {
            CatPrepScreen(
                onBack = { navController.popBackStack() },
                onMockScoresClick = { navController.navigate(Screen.MockScores.route) }
            )
        }
        composable(Screen.MockScores.route) {
            MockScoresScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun BottomNavBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                onClick = {
                    navController.navigate(item.screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

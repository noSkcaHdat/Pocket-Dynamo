package com.pocketdynamo.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Reminders : Screen("reminders")
    object Tasks : Screen("tasks")
    object Motivation : Screen("motivation")
    object Settings : Screen("settings")
    object AddEditReminder : Screen("add_edit_reminder?id={id}") {
        fun createRoute(id: Int = -1) = "add_edit_reminder?id=$id"
    }
    object CatPrep : Screen("cat_prep")
    object MockScores : Screen("mock_scores")
}

package com.pocketdynamo

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pocketdynamo.ui.login.LoginScreen
import com.pocketdynamo.ui.navigation.AppNavigation
import com.pocketdynamo.ui.navigation.BottomNavBar
import com.pocketdynamo.ui.navigation.Screen
import com.pocketdynamo.ui.theme.PocketDynamoTheme
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — silently handled */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        setContent {
            val context = LocalContext.current
            val app = context.applicationContext as PocketDynamoApp
            val darkTheme by app.userPreferences.darkTheme.collectAsStateWithLifecycle(false)
            val isLoggedIn by app.userPreferences.isLoggedIn.collectAsStateWithLifecycle(false)
            val scope = rememberCoroutineScope()

            PocketDynamoTheme(darkTheme = darkTheme, dynamicColor = false) {
                if (isLoggedIn) {
                    PocketDynamoRoot()
                } else {
                    LoginScreen(
                        onSuccess = {
                            scope.launch { app.userPreferences.setLoggedIn(true) }
                        }
                    )
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
private fun PocketDynamoRoot() {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    val bottomNavRoutes = setOf(
        Screen.Home.route, Screen.Reminders.route,
        Screen.Tasks.route, Screen.Motivation.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavRoutes) {
                BottomNavBar(navController)
            }
        }
    ) { _ ->
        AppNavigation(navController = navController)
    }
}

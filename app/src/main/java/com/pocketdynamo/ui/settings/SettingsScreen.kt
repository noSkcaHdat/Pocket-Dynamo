package com.pocketdynamo.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketdynamo.PocketDynamoApp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as PocketDynamoApp
    val prefs = app.userPreferences
    val scope = rememberCoroutineScope()

    val quietEnabled by prefs.quietHoursEnabled.collectAsStateWithLifecycle(false)
    val quietStart by prefs.quietStartHour.collectAsStateWithLifecycle(22)
    val quietEnd by prefs.quietEndHour.collectAsStateWithLifecycle(7)
    val darkTheme by prefs.darkTheme.collectAsStateWithLifecycle(false)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary)

            SettingsRow(
                title = "Dark theme",
                subtitle = "Use dark color scheme",
                checked = darkTheme,
                onCheckedChange = { scope.launch { prefs.setDarkTheme(it) } }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Notifications", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary)

            SettingsRow(
                title = "Quiet hours",
                subtitle = "Suppress notifications from ${quietStart}:00 to ${quietEnd}:00",
                checked = quietEnabled,
                onCheckedChange = { enabled ->
                    scope.launch { prefs.setQuietHours(enabled, quietStart, quietEnd) }
                }
            )

            if (quietEnabled) {
                QuietHoursSlider(
                    label = "Start hour",
                    hour = quietStart,
                    onHourChange = { scope.launch { prefs.setQuietHours(true, it, quietEnd) } }
                )
                QuietHoursSlider(
                    label = "End hour",
                    hour = quietEnd,
                    onHourChange = { scope.launch { prefs.setQuietHours(true, quietStart, it) } }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Account", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary)

            Spacer(Modifier.height(4.dp))

            OutlinedButton(
                onClick = { scope.launch { prefs.setLoggedIn(false) } },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Sign Out")
            }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun QuietHoursSlider(label: String, hour: Int, onHourChange: (Int) -> Unit) {
    Column(modifier = Modifier.padding(start = 16.dp)) {
        Text("$label: ${hour}:00", style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = hour.toFloat(),
            onValueChange = { onHourChange(it.toInt()) },
            valueRange = 0f..23f,
            steps = 22
        )
    }
}

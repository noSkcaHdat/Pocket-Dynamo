package com.pocketdynamo.ui.motivation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketdynamo.PocketDynamoApp
import com.pocketdynamo.util.QuoteLoader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotivationScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as PocketDynamoApp
    val streak by app.userPreferences.streakCount.collectAsStateWithLifecycle(0)
    val totalCompleted by app.userPreferences.totalCompleted.collectAsStateWithLifecycle(0)
    val quotes = remember { QuoteLoader.all(context) }
    var quoteIndex by remember { mutableIntStateOf(0) }
    val quote = if (quotes.isEmpty()) "Stay motivated!" else quotes[quoteIndex % quotes.size]

    Scaffold(topBar = { TopAppBar(title = { Text("Motivation") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Quote card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Quote of the Day", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "“$quote”",
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(onClick = { quoteIndex++ }) { Text("Next Quote") }
                }
            }

            // Streak card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🔥", style = MaterialTheme.typography.displayMedium)
                    Text(
                        "$streak day streak",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (streak == 0) "Complete tasks to start your streak!"
                        else "Keep going, you're on a roll!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "$totalCompleted tasks completed total",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Badges
            BadgesCard(streak = streak, totalCompleted = totalCompleted)
        }
    }
}

private data class Badge(val emoji: String, val title: String, val desc: String, val earned: Boolean)

@Composable
private fun BadgesCard(streak: Int, totalCompleted: Int) {
    val badges = listOf(
        Badge("🌱", "First Step",       "Complete your first task",     totalCompleted >= 1),
        Badge("💪", "On a Roll",        "3-day streak",                 streak >= 3),
        Badge("🔥", "Week Warrior",     "7-day streak",                 streak >= 7),
        Badge("💎", "Fortnight Fight",  "14-day streak",                streak >= 14),
        Badge("🏆", "Month Master",     "30-day streak",                streak >= 30),
        Badge("⚡", "Centurion",        "100 tasks completed",          totalCompleted >= 100),
    )

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Achievements", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            badges.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { badge ->
                        BadgeItem(badge)
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun BadgeItem(badge: Badge) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp)
    ) {
        Text(
            text = badge.emoji,
            style = MaterialTheme.typography.headlineMedium,
            color = if (badge.earned) LocalContentColor.current
                    else LocalContentColor.current.copy(alpha = 0.25f)
        )
        Text(
            text = badge.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = if (badge.earned) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
        )
        Text(
            text = badge.desc,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                alpha = if (badge.earned) 1f else 0.4f
            )
        )
    }
}

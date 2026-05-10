package com.pocketdynamo.ui.catprep

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketdynamo.PocketDynamoApp
import com.pocketdynamo.domain.model.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatPrepScreen(onBack: () -> Unit, onMockScoresClick: () -> Unit = {}) {
    val context = LocalContext.current
    val app = context.applicationContext as PocketDynamoApp
    val vm: CatPrepViewModel = viewModel(factory = CatPrepViewModel.factory(app.userPreferences))
    val state by vm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CAT Prep") },
                navigationIcon = {
                    IconButton(onClick = { vm.stopTimer(); onBack() }) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Daily total card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Today's Study Time", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    val totalMins = state.varcMins + state.dilrMins + state.qaMins
                    Text(
                        formatTime(totalMins * 60),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Subject timers
            Subject.entries.forEach { subject ->
                val isActive = state.activeSubject == subject
                val savedMins = when (subject) {
                    Subject.VARC -> state.varcMins
                    Subject.DILR -> state.dilrMins
                    Subject.QA   -> state.qaMins
                }
                SubjectTimerCard(
                    subject = subject,
                    savedMinutes = savedMins,
                    isActive = isActive,
                    elapsedSeconds = if (isActive) state.elapsedSeconds else 0,
                    onToggle = { vm.toggleTimer(subject) }
                )
            }

            // Mock scores entry point
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = onMockScoresClick,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Mock Test Scores", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold)
                        Text("Log and track your CAT mock results",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Text("📝", style = MaterialTheme.typography.headlineMedium)
                }
            }

            // Tips
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Study Tips", style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        "📖 VARC — Read editorials daily. Focus on para-jumbles and RC.",
                        "🧩 DILR — Practice 2 sets/day. Speed matters more than accuracy.",
                        "🔢 Quant — Revise formulas. Do 20 questions timed every session."
                    ).forEach { tip ->
                        Text(tip, style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectTimerCard(
    subject: Subject,
    savedMinutes: Int,
    isActive: Boolean,
    elapsedSeconds: Int,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.secondaryContainer
                             else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(subject.emoji, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(subject.label, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Text(
                    if (isActive) "Live: ${formatTime(elapsedSeconds)}"
                    else "Today: ${savedMinutes}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(onClick = onToggle) {
                Icon(
                    if (isActive) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isActive) "Stop" else "Start"
                )
                Spacer(Modifier.width(4.dp))
                Text(if (isActive) "Stop" else "Start")
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

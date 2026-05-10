package com.pocketdynamo.ui.mockscores

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketdynamo.PocketDynamoApp
import com.pocketdynamo.domain.model.MockScore
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockScoresScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as PocketDynamoApp
    val vm: MockScoresViewModel = viewModel(factory = MockScoresViewModel.factory(app.mockScoreRepository))
    val scores by vm.scores.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mock Test Scores") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Score")
            }
        }
    ) { padding ->
        if (scores.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📝", style = MaterialTheme.typography.displayMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("No mock scores yet", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Tap + to log your first mock test",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Column(modifier = Modifier.padding(padding).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(12.dp))
                BestScoreCard(scores = scores)
                Spacer(Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(scores, key = { it.id }) { score ->
                        MockScoreCard(score = score, onDelete = { vm.delete(score) })
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showDialog) {
        AddMockScoreDialog(
            onDismiss = { showDialog = false },
            onConfirm = { varc, dilr, qa, notes ->
                vm.addScore(LocalDate.now(), varc, dilr, qa, notes)
                showDialog = false
            }
        )
    }
}

@Composable
private fun BestScoreCard(scores: List<MockScore>) {
    val best = scores.maxByOrNull { it.total } ?: return
    val avg = scores.map { it.total }.average().toInt()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatChip(label = "Best", value = "${best.total}")
            StatChip(label = "Avg", value = "$avg")
            StatChip(label = "Tests", value = "${scores.size}")
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun MockScoreCard(score: MockScore, onDelete: () -> Unit) {
    val fmt = DateTimeFormatter.ofPattern("d MMM yyyy")
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(score.date.format(fmt), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${score.total}", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionScore("📖 VARC", score.varc)
                    SectionScore("🧩 DILR", score.dilr)
                    SectionScore("🔢 QA", score.qa)
                }
                if (score.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(score.notes, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun SectionScore(label: String, score: Int) {
    Text("$label $score", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun AddMockScoreDialog(
    onDismiss: () -> Unit,
    onConfirm: (varc: Int, dilr: Int, qa: Int, notes: String) -> Unit
) {
    var varc by remember { mutableStateOf("") }
    var dilr by remember { mutableStateOf("") }
    var qa by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val numKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Mock Score") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = varc, onValueChange = { varc = it },
                    label = { Text("VARC score") },
                    keyboardOptions = numKeyboard,
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dilr, onValueChange = { dilr = it },
                    label = { Text("DILR score") },
                    keyboardOptions = numKeyboard,
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = qa, onValueChange = { qa = it },
                    label = { Text("QA score") },
                    keyboardOptions = numKeyboard,
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val varcVal = varc.toIntOrNull() ?: -1
            val dilrVal = dilr.toIntOrNull() ?: -1
            val qaVal = qa.toIntOrNull() ?: -1
            TextButton(
                onClick = { onConfirm(varcVal, dilrVal, qaVal, notes.trim()) },
                enabled = varcVal >= 0 && dilrVal >= 0 && qaVal >= 0
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

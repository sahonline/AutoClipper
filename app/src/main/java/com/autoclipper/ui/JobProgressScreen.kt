package com.autoclipper.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autoclipper.model.AgentCard

/**
 * Progres job + 5 kartu agent.
 * Angka progres dan status agent datang dari backend per job_id
 * (Tahap 2+). Di Chunk 3 ini nilainya contoh.
 */
@Composable
fun JobProgressScreen(
    progress: Float,
    stageText: String,
    agents: List<AgentCard>,
    onShowResult: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Progres Job",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stageText,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )
        agents.forEach { agent ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${agent.name} — ${agent.state.label}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = agent.role,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (agent.summary.isNotBlank()) {
                        Text(
                            text = agent.summary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
        Button(
            onClick = onShowResult,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Lihat Hasil")
        }
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text("Kembali")
        }
    }
}

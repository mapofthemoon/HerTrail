package com.example.hertrail.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hertrail.data.HikeStatus
import com.example.hertrail.ui.theme.Cream
import com.example.hertrail.viewmodel.HerTrailUiState

@Composable
fun StatsScreen(state: HerTrailUiState, onOpenHike: (Long) -> Unit) {
    val history = state.hikes.filter { it.status == HikeStatus.COMPLETED }
        .sortedByDescending { it.completedAt ?: 0 }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { PageHeading("Your milestones", "Adventure progress", "Every completed hike counts.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStat("Planned", state.plannedCount.toString(), Modifier.weight(1f))
                MiniStat("Ready", state.readyCount.toString(), Modifier.weight(1f))
                MiniStat("Done", state.completedCount.toString(), Modifier.weight(1f))
            }
        }
        item { MiniStat("Total completed distance", distanceLabel(state.completedKm)) }
        item { Text("Completed hiking history", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (history.isEmpty()) {
            item { EmptyState("No completed hikes yet", "Make a hiking plan, finish its checklist, then mark it Completed to see it here.") }
        } else {
            items(history, key = { it.id }) { hike ->
                val title = state.trails.firstOrNull { it.id == hike.trailId }?.name ?: "Unknown trail"
                HikeCard(hike, title, onOpen = { onOpenHike(hike.id) })
            }
        }
    }
}

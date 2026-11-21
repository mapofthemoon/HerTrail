package com.example.hertrail.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hertrail.data.HikeEntity
import com.example.hertrail.data.HikeStatus
import com.example.hertrail.data.preparedCount
import com.example.hertrail.data.fullyPrepared
import com.example.hertrail.data.PrepItem
import com.example.hertrail.data.TrailEntity
import com.example.hertrail.ui.theme.Blush
import com.example.hertrail.ui.theme.Cream
import com.example.hertrail.ui.theme.Pink
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun HikesScreen(
    hikes: List<HikeEntity>, trails: List<TrailEntity>,
    onOpen: (Long) -> Unit, onAdd: () -> Unit, onAddTrail: () -> Unit
) {
    val planned = hikes.count { it.status == HikeStatus.PLANNED }
    val ready = hikes.count { it.status == HikeStatus.READY }
    val completed = hikes.count { it.status == HikeStatus.COMPLETED }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { PageHeading("Your adventures", "My hiking plans", "Pack smart, get ready and remember every hike.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStat("Planned", planned.toString(), Modifier.weight(1f))
                MiniStat("Ready", ready.toString(), Modifier.weight(1f))
                MiniStat("Completed", completed.toString(), Modifier.weight(1f))
            }
        }
        item {
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("＋ Create hiking plan") }
        }
        if (hikes.isEmpty()) {
            item {
                EmptyState("No hikes planned yet", "Create a plan, then check off your essentials to unlock Ready status.",
                    if (trails.isEmpty()) "Add your first trail" else "Plan a hike",
                    if (trails.isEmpty()) onAddTrail else onAdd)
            }
        } else {
            items(hikes, key = { it.id }) { hike ->
                val name = trails.firstOrNull { it.id == hike.trailId }?.name ?: "Unknown trail"
                HikeCard(hike, name, onOpen = { onOpen(hike.id) })
            }
        }
    }
}

@Composable
fun MiniStat(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Blush),
        shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun HikeFormScreen(
    trails: List<TrailEntity>, hike: HikeEntity?, isEditing: Boolean,
    suggestedTrailId: Long,
    onSave: (HikeEntity?, Long, String, String) -> String?, onAddTrail: () -> Unit
) {
    if (trails.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            EmptyState("No trails available", "Add a trail first to create a hiking plan.", "Create trail", onAddTrail)
        }
        return
    }
    if (isEditing && hike == null) {
        Column(Modifier.padding(20.dp)) { EmptyState("Plan not found", "Go back and choose another plan.") }
        return
    }
    if (hike?.status == HikeStatus.COMPLETED) {
        Column(Modifier.padding(20.dp)) { EmptyState("Already completed", "Completed hikes form a read-only history record.") }
        return
    }
    val defaultTrailId = hike?.trailId ?: suggestedTrailId.takeIf { id -> trails.any { it.id == id } } ?: trails.first().id
    var selectedTrailId by rememberSaveable(hike?.id) { mutableLongStateOf(defaultTrailId) }
    var date by rememberSaveable(hike?.id) {
        mutableStateOf(hike?.plannedDate ?: LocalDate.now().plusDays(1).toString())
    }
    var notes by rememberSaveable(hike?.id) { mutableStateOf(hike?.notes ?: "") }
    var error by rememberSaveable { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            PageHeading("Plan your adventure", if (isEditing) "Edit hiking plan" else "New hiking plan",
                "Choose your trail and date. Preparation is managed on the next screen.")
        }
        item {
            Text("Select a trail", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                trails.forEach { trail ->
                    FilterChip(
                        selected = selectedTrailId == trail.id,
                        onClick = { selectedTrailId = trail.id },
                        label = { Text("${trail.name} · ${trail.difficulty}") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            OutlinedTextField(date, { date = it }, label = { Text("Hike date (YYYY-MM-DD) *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        item {
            OutlinedTextField(notes, { notes = it }, label = { Text("Your plan / notes") },
                modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        if (error.isNotBlank()) item { Text(error, color = Pink) }
        item {
            Button(onClick = { error = onSave(hike, selectedTrailId, date, notes).orEmpty() },
                modifier = Modifier.fillMaxWidth()) {
                Text(if (isEditing) "Save changes" else "Create plan")
            }
        }
    }
}

@Composable
fun PreparationChecklist(
    hike: HikeEntity, onChecked: (HikeEntity, PrepItem, Boolean) -> Unit
) {
    val items = listOf(
        Triple(PrepItem.WATER, "Water bottle", hike.waterPacked),
        Triple(PrepItem.FOOD, "Snacks / food", hike.foodPacked),
        Triple(PrepItem.FIRST_AID, "First-aid kit", hike.firstAidPacked),
        Triple(PrepItem.MAP, "Offline map", hike.mapSaved)
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (item, label, checked) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked, onCheckedChange = { onChecked(hike, item, it) },
                    enabled = hike.status != HikeStatus.COMPLETED)
                Text(label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun HikeDetailScreen(
    hike: HikeEntity?, trail: TrailEntity?,
    onEdit: (Long) -> Unit,
    onDelete: (HikeEntity) -> Unit,
    onCheck: (HikeEntity, PrepItem, Boolean) -> Unit,
    onReady: (Long, (Boolean) -> Unit) -> Unit,
    onComplete: (Long, (Boolean) -> Unit) -> Unit
) {
    var askDelete by rememberSaveable { mutableStateOf(false) }
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    if (hike == null) {
        Column(Modifier.padding(20.dp)) { EmptyState("Hike not found", "This plan may have been deleted.") }
        return
    }
    if (askDelete) AlertDialog(
        onDismissRequest = { askDelete = false },
        title = { Text("Delete hiking plan?") },
        text = { Text("The plan, checklist and its progress history will be permanently deleted.") },
        confirmButton = { TextButton(onClick = { askDelete = false; onDelete(hike) }) { Text("Delete", color = Pink) } },
        dismissButton = { TextButton(onClick = { askDelete = false }) { Text("Cancel") } }
    )

    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Cream),
            contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Blush),
                    shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("🌸 Hiking adventure", style = MaterialTheme.typography.labelLarge, color = Pink)
                        Text(trail?.name ?: "Your hike", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold)
                        Text("📅 ${hike.plannedDate}")
                        if (trail != null) Text("${distanceLabel(trail.distanceKm)} · ${trail.difficulty}")
                        StatusPill(hike.status)
                        if (hike.notes.isNotBlank()) Text("Notes: ${hike.notes}")
                    }
                }
            }
            item {
                Text("Get Ready · Packing Checklist", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Text("Check all 4 essentials to unlock the Ready status.")
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(progress = { hike.preparedCount / 4f },
                    modifier = Modifier.fillMaxWidth().height(10.dp), trackColor = Blush)
                Text("${hike.preparedCount} of 4 packed", style = MaterialTheme.typography.bodySmall)
                PreparationChecklist(hike, onCheck)
            }
            when (hike.status) {
                HikeStatus.PLANNED -> item {
                    Button(
                        onClick = {
                            onReady(hike.id) { success ->
                                scope.launch {
                                    host.showSnackbar(if (success) "Hike is ready!" else "Check all items first")
                                }
                            }
                        },
                        enabled = hike.fullyPrepared,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("✓ Mark as Ready") }
                }
                HikeStatus.READY -> item {
                    Button(
                        onClick = {
                            onComplete(hike.id) { success ->
                                scope.launch { host.showSnackbar(if (success) "Hike completed! Great work 🌸" else "Status change failed") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("★ Mark as Completed") }
                }
                else -> item {
                    EmptyState("Hike completed!", "This adventure is saved in your history and progress statistics.")
                }
            }
            if (hike.status != HikeStatus.COMPLETED) {
                item {
                    OutlinedButton(onClick = { onEdit(hike.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Edit plan")
                    }
                }
            }
            item {
                TextButton(onClick = { askDelete = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Delete hiking plan", color = Pink)
                }
            }
            item {
                Text("Tip: This is an offline planning checklist, not an emergency monitoring system.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        SnackbarHost(hostState = host, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

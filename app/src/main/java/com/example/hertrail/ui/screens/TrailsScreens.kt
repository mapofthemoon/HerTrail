package com.example.hertrail.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hertrail.data.TrailEntity
import com.example.hertrail.ui.theme.Blush
import com.example.hertrail.ui.theme.Cream
import com.example.hertrail.ui.theme.Forest
import com.example.hertrail.ui.theme.Pink

@Composable
fun WelcomeScreen(onExplore: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Blush, Cream)))
            .padding(26.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("🌸 🏔️ 🌿", style = MaterialTheme.typography.headlineLarge)
            Text("HerTrail", style = MaterialTheme.typography.displayLarge, color = Forest,
                fontWeight = FontWeight.Bold)
            Text("Find your trail. Find your people.", color = Pink,
                style = MaterialTheme.typography.titleMedium)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Cream)
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Your next adventure starts here", style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold)
                    Text("Discover Almaty hiking trails, plan mountain days and track your preparation — all in one place.")
                    Button(onClick = onExplore, modifier = Modifier.fillMaxWidth()) { Text("Explore trails →") }
                }
            }
        }
    }
}

@Composable
fun TrailsScreen(
    trails: List<TrailEntity>, onOpen: (Long) -> Unit, onAdd: () -> Unit, onPlan: (Long) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf("All") }
    val filtered = trails.filter {
        (it.name.contains(query, ignoreCase = true) || it.location.contains(query, ignoreCase = true)) &&
            (difficulty == "All" || it.difficulty == difficulty)
    }

    Box(Modifier.fillMaxSize().background(Cream)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PageHeading("Discover Almaty", "Find your next trail", "Choose a route or add one of your own.")
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    label = { Text("Search by trail or location") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
                )
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Easy", "Moderate", "Hard").forEach { choice ->
                        FilterChip(selected = difficulty == choice, onClick = { difficulty = choice },
                            label = { Text(choice) })
                    }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("${filtered.size} trails · Demo route distances are estimates",
                        style = MaterialTheme.typography.bodySmall)
                }
                if (filtered.isEmpty()) {
                    item { EmptyState("No trails found", "Try another search or add a trail.", "Add a trail", onAdd) }
                } else {
                    items(filtered, key = { it.id }) { trail ->
                        TrailCard(trail, onOpen = { onOpen(trail.id) }, onPlan = { onPlan(trail.id) })
                    }
                }
            }
        }
        FloatingActionButton(onClick = onAdd, modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp)) {
            Text("＋ Add", modifier = Modifier.padding(horizontal = 12.dp))
        }
    }
}

@Composable
fun TrailDetailScreen(
    trail: TrailEntity?, onEdit: (Long) -> Unit, onPlan: (Long) -> Unit,
    onDelete: (TrailEntity) -> Unit
) {
    var askDelete by rememberSaveable { mutableStateOf(false) }
    if (trail == null) {
        Column(Modifier.padding(20.dp)) { EmptyState("Trail not found", "It may have been deleted.") }
        return
    }
    if (askDelete) AlertDialog(
        onDismissRequest = { askDelete = false },
        title = { Text("Delete this trail?") },
        text = { Text("All hiking plans and completed hike history linked to this trail will also be deleted. This cannot be undone.") },
        confirmButton = { TextButton(onClick = { askDelete = false; onDelete(trail) }) { Text("Delete", color = Pink) } },
        dismissButton = { TextButton(onClick = { askDelete = false }) { Text("Keep trail") } }
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Blush), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🏔️", style = MaterialTheme.typography.displayLarge)
                    Text(trail.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("📍 ${trail.location}")
                    Text("${distanceLabel(trail.distanceKm)}    •    ${trail.durationHours} hours    •    ${trail.difficulty}")
                }
            }
        }
        item {
            Text("About this trail", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(trail.description.ifBlank { "No description yet." })
            Text("Route metrics are for demonstration only. Verify conditions before heading out.",
                style = MaterialTheme.typography.bodySmall, color = Pink)
        }
        item { Button(onClick = { onPlan(trail.id) }, modifier = Modifier.fillMaxWidth()) { Text("＋ Plan a hike here") } }
        item { OutlinedButton(onClick = { onEdit(trail.id) }, modifier = Modifier.fillMaxWidth()) { Text("Edit trail") } }
        item { TextButton(onClick = { askDelete = true }, modifier = Modifier.fillMaxWidth()) { Text("Delete trail", color = Pink) } }
    }
}

@Composable
fun TrailFormScreen(
    trail: TrailEntity?, isEditing: Boolean,
    onSave: (Long?, String, String, String, String, String, String) -> String?
) {
    if (isEditing && trail == null) {
        Column(Modifier.padding(20.dp)) { EmptyState("Trail not found", "Go back and choose another trail.") }
        return
    }
    var name by rememberSaveable(trail?.id) { mutableStateOf(trail?.name ?: "") }
    var location by rememberSaveable(trail?.id) { mutableStateOf(trail?.location ?: "Almaty") }
    var difficulty by rememberSaveable(trail?.id) { mutableStateOf(trail?.difficulty ?: "Easy") }
    var km by rememberSaveable(trail?.id) { mutableStateOf(trail?.distanceKm?.toString() ?: "") }
    var duration by rememberSaveable(trail?.id) { mutableStateOf(trail?.durationHours?.toString() ?: "") }
    var description by rememberSaveable(trail?.id) { mutableStateOf(trail?.description ?: "") }
    var error by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item { PageHeading("Trail details", if (isEditing) "Edit trail" else "New trail", "Required fields are validated before saving.") }
        item { OutlinedTextField(name, { name = it }, label = { Text("Trail name *") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(location, { location = it }, label = { Text("Location *") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Text("Difficulty", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("Easy", "Moderate", "Hard").forEach { value ->
                    FilterChip(selected = difficulty == value, onClick = { difficulty = value }, label = { Text(value) })
                }
            }
        }
        item { OutlinedTextField(km, { km = it }, label = { Text("Distance in km *") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(duration, { duration = it }, label = { Text("Duration in hours *") }, modifier = Modifier.fillMaxWidth()) }
        item {
            OutlinedTextField(description, { description = it }, label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        if (error.isNotBlank()) item { Text(error, color = Pink) }
        item {
            Button(onClick = {
                error = onSave(trail?.id, name, location, difficulty, km, duration, description).orEmpty()
            }, modifier = Modifier.fillMaxWidth()) { Text(if (isEditing) "Save changes" else "Create trail") }
        }
    }
}

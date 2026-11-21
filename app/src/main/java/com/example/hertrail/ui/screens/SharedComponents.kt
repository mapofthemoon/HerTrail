package com.example.hertrail.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hertrail.data.HikeEntity
import com.example.hertrail.data.HikeStatus
import com.example.hertrail.data.preparedCount
import com.example.hertrail.data.TrailEntity
import com.example.hertrail.ui.theme.Blush
import com.example.hertrail.ui.theme.Forest
import com.example.hertrail.ui.theme.Pink
import java.util.Locale

fun distanceLabel(km: Double) = "${String.format(Locale.US, "%.1f", km)} km"

@Composable
fun PageHeading(eyebrow: String, title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(eyebrow.uppercase(), color = Pink, style = MaterialTheme.typography.labelMedium)
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5F7169))
    }
}

@Composable
fun EmptyState(title: String, detail: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Blush),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🌿", style = MaterialTheme.typography.headlineLarge)
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(detail)
            if (action != null && onAction != null) Button(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
fun StatusPill(status: String) {
    val (label, color) = when (status) {
        HikeStatus.READY -> "✓ Ready" to Color(0xFFE1F0DB)
        HikeStatus.COMPLETED -> "★ Completed" to Color(0xFFD8E9DC)
        else -> "○ Planned" to Blush
    }
    Text(
        label,
        modifier = Modifier.background(color, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp),
        color = Forest,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.labelMedium
    )
}

@Composable
fun TrailCard(trail: TrailEntity, onOpen: () -> Unit, onPlan: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🏔️", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(trail.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(trail.location, style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🥾 ${distanceLabel(trail.distanceKm)}")
                Text("⏱ ${trail.durationHours}h")
                Text(trail.difficulty, color = Pink, fontWeight = FontWeight.Medium)
            }
            Button(onClick = onPlan, modifier = Modifier.fillMaxWidth()) { Text("Plan this hike") }
        }
    }
}

@Composable
fun HikeCard(hike: HikeEntity, trailName: String, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(trailName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("📅 ${hike.plannedDate}", style = MaterialTheme.typography.bodySmall)
                }
                StatusPill(hike.status)
            }
            LinearProgressIndicator(
                progress = { hike.preparedCount / 4f },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                trackColor = Blush
            )
            Text("Preparation: ${hike.preparedCount}/4 completed", style = MaterialTheme.typography.bodySmall)
            Text("View hike →", color = Pink, fontWeight = FontWeight.SemiBold)
        }
    }
}

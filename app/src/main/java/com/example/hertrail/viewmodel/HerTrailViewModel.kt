package com.example.hertrail.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.hertrail.data.HikeEntity
import com.example.hertrail.data.HikeStatus
import com.example.hertrail.data.PrepItem
import com.example.hertrail.data.TrailEntity
import com.example.hertrail.repository.HerTrailRepository
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HerTrailUiState(
    val trails: List<TrailEntity> = emptyList(),
    val hikes: List<HikeEntity> = emptyList(),
    val loading: Boolean = true
) {
    val completedCount get() = hikes.count { it.status == HikeStatus.COMPLETED }
    val readyCount get() = hikes.count { it.status == HikeStatus.READY }
    val plannedCount get() = hikes.count { it.status == HikeStatus.PLANNED }
    val completedKm get() = hikes.filter { it.status == HikeStatus.COMPLETED }
        .sumOf { hike -> trails.firstOrNull { it.id == hike.trailId }?.distanceKm ?: 0.0 }
}

class HerTrailViewModel(private val repository: HerTrailRepository) : ViewModel() {
    val uiState: StateFlow<HerTrailUiState> = combine(repository.trails, repository.hikes) { trails, hikes ->
        HerTrailUiState(trails = trails, hikes = hikes, loading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HerTrailUiState())

    fun saveTrail(
        id: Long?, name: String, location: String, difficulty: String,
        distance: String, duration: String, description: String, onSaved: () -> Unit
    ): String? {
        if (name.isBlank()) return "Trail name is required"
        if (location.isBlank()) return "Location is required"
        if (difficulty !in listOf("Easy", "Moderate", "Hard")) return "Choose a difficulty"
        val km = distance.trim().toDoubleOrNull()
        if (km == null || !km.isFinite() || km <= 0.0) return "Distance must be greater than 0"
        val hours = duration.trim().toIntOrNull()
        if (hours == null || hours !in 1..48) return "Duration must be 1–48 hours"
        val item = TrailEntity(
            id = id ?: 0, name = name.trim(), location = location.trim(),
            difficulty = difficulty, distanceKm = km, durationHours = hours,
            description = description.trim()
        )
        viewModelScope.launch {
            if (id == null) repository.createTrail(item) else repository.editTrail(item)
            onSaved()
        }
        return null
    }

    fun deleteTrail(trail: TrailEntity, onDeleted: () -> Unit) {
        viewModelScope.launch { repository.deleteTrail(trail); onDeleted() }
    }

    fun saveHike(
        existing: HikeEntity?, trailId: Long, date: String, notes: String,
        onSaved: () -> Unit
    ): String? {
        if (trailId <= 0L) return "Select a trail"
        try { LocalDate.parse(date.trim()) }
        catch (_: DateTimeParseException) { return "Use a valid date: YYYY-MM-DD" }
        if (existing?.status == HikeStatus.COMPLETED) return "Completed hikes cannot be edited"
        val item = if (existing == null) {
            HikeEntity(trailId = trailId, plannedDate = date.trim(), notes = notes.trim())
        } else {
            // A different trail needs fresh preparation; preserve progress if only date/notes change.
            if (trailId != existing.trailId) {
                existing.copy(
                    trailId = trailId, plannedDate = date.trim(), notes = notes.trim(),
                    status = HikeStatus.PLANNED, readyAt = null,
                    waterPacked = false, foodPacked = false,
                    firstAidPacked = false, mapSaved = false
                )
            } else existing.copy(plannedDate = date.trim(), notes = notes.trim())
        }
        viewModelScope.launch {
            if (existing == null) repository.createHike(item) else repository.editHike(item)
            onSaved()
        }
        return null
    }

    fun deleteHike(hike: HikeEntity, onDeleted: () -> Unit) {
        viewModelScope.launch { repository.deleteHike(hike); onDeleted() }
    }

    fun setPreparation(hike: HikeEntity, item: PrepItem, checked: Boolean) {
        if (hike.status == HikeStatus.COMPLETED) return
        viewModelScope.launch { repository.setPreparationItem(hike.id, item.name, checked) }
    }

    fun markReady(hikeId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(repository.markReady(hikeId) > 0) }
    }

    fun markCompleted(hikeId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(repository.markCompleted(hikeId) > 0) }
    }

    class Factory(private val repository: HerTrailRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HerTrailViewModel(repository) as T
        }
    }
}

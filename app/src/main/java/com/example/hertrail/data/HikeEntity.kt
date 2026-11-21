package com.example.hertrail.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object HikeStatus {
    const val PLANNED = "PLANNED"
    const val READY = "READY"
    const val COMPLETED = "COMPLETED"
}

@Entity(
    tableName = "hikes",
    foreignKeys = [ForeignKey(
        entity = TrailEntity::class,
        parentColumns = ["id"],
        childColumns = ["trailId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("trailId")]
)
data class HikeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trailId: Long,
    val plannedDate: String,
    val notes: String = "",
    val status: String = HikeStatus.PLANNED,
    val waterPacked: Boolean = false,
    val foodPacked: Boolean = false,
    val firstAidPacked: Boolean = false,
    val mapSaved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val readyAt: Long? = null,
    val completedAt: Long? = null
)

// Derived UI values are extensions, not additional Room database columns.
val HikeEntity.preparedCount: Int
    get() = listOf(waterPacked, foodPacked, firstAidPacked, mapSaved).count { it }

val HikeEntity.fullyPrepared: Boolean
    get() = preparedCount == 4

enum class PrepItem { WATER, FOOD, FIRST_AID, MAP }

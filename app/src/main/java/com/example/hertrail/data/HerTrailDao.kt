package com.example.hertrail.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HerTrailDao {
    @Query("SELECT * FROM trails ORDER BY name COLLATE NOCASE ASC")
    fun observeTrails(): Flow<List<TrailEntity>>

    @Query("SELECT * FROM hikes ORDER BY createdAt DESC, id DESC")
    fun observeHikes(): Flow<List<HikeEntity>>

    @Insert suspend fun insertTrail(trail: TrailEntity): Long
    @Update suspend fun updateTrail(trail: TrailEntity)
    @Delete suspend fun deleteTrail(trail: TrailEntity)

    @Insert suspend fun insertHike(hike: HikeEntity): Long
    @Update suspend fun updateHike(hike: HikeEntity)
    @Delete suspend fun deleteHike(hike: HikeEntity)

    // One SQL update per checkbox prevents rapid clicks from overwriting each other.
    @Query("""
        UPDATE hikes SET
          waterPacked = CASE WHEN :item = 'WATER' THEN :checked ELSE waterPacked END,
          foodPacked = CASE WHEN :item = 'FOOD' THEN :checked ELSE foodPacked END,
          firstAidPacked = CASE WHEN :item = 'FIRST_AID' THEN :checked ELSE firstAidPacked END,
          mapSaved = CASE WHEN :item = 'MAP' THEN :checked ELSE mapSaved END,
          status = CASE WHEN :checked = 0 AND status = 'READY' THEN 'PLANNED' ELSE status END,
          readyAt = CASE WHEN :checked = 0 AND status = 'READY' THEN NULL ELSE readyAt END
        WHERE id = :id AND status != 'COMPLETED'
    """)
    suspend fun setPreparationItem(id: Long, item: String, checked: Boolean): Int

    // SQL guards the workflow against invalid transitions.
    @Query("""
        UPDATE hikes SET status = 'READY', readyAt = :time
        WHERE id = :id AND status = 'PLANNED' AND waterPacked = 1
            AND foodPacked = 1 AND firstAidPacked = 1 AND mapSaved = 1
    """)
    suspend fun markReady(id: Long, time: Long): Int

    @Query("""
        UPDATE hikes SET status = 'COMPLETED', completedAt = :time
        WHERE id = :id AND status = 'READY'
    """)
    suspend fun markCompleted(id: Long, time: Long): Int
}

package com.example.hertrail.repository

import com.example.hertrail.data.HerTrailDao
import com.example.hertrail.data.HikeEntity
import com.example.hertrail.data.TrailEntity

class HerTrailRepository(private val dao: HerTrailDao) {
    // Observable sources of truth: UI updates automatically after every write.
    val trails = dao.observeTrails()
    val hikes = dao.observeHikes()

    suspend fun createTrail(trail: TrailEntity) = dao.insertTrail(trail)
    suspend fun editTrail(trail: TrailEntity) = dao.updateTrail(trail)
    suspend fun deleteTrail(trail: TrailEntity) = dao.deleteTrail(trail)

    suspend fun createHike(hike: HikeEntity) = dao.insertHike(hike)
    suspend fun editHike(hike: HikeEntity) = dao.updateHike(hike)
    suspend fun deleteHike(hike: HikeEntity) = dao.deleteHike(hike)
    suspend fun setPreparationItem(id: Long, item: String, checked: Boolean) =
        dao.setPreparationItem(id, item, checked)
    suspend fun markReady(id: Long) = dao.markReady(id, System.currentTimeMillis())
    suspend fun markCompleted(id: Long) = dao.markCompleted(id, System.currentTimeMillis())
}

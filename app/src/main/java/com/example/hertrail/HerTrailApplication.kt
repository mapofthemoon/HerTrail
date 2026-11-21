package com.example.hertrail

import android.app.Application
import com.example.hertrail.data.HerTrailDatabase
import com.example.hertrail.repository.HerTrailRepository

class HerTrailApplication : Application() {
    val repository: HerTrailRepository by lazy {
        HerTrailRepository(HerTrailDatabase.getDatabase(this).dao())
    }
}

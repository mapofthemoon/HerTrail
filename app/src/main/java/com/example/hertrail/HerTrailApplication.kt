package com.example.hertrail

import android.app.Application
import com.example.hertrail.data.HerTrailDatabase
import com.example.hertrail.repository.HerTrailRepository
import com.example.hertrail.repository.WeatherRepository
import com.example.hertrail.network.RetrofitClient

class HerTrailApplication : Application() {
    val repository: HerTrailRepository by lazy {
        HerTrailRepository(HerTrailDatabase.getDatabase(this).dao())
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository(RetrofitClient.weatherApi)
    }
}

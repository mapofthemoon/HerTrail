package com.example.hertrail.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TrailEntity::class, HikeEntity::class], version = 1, exportSchema = false)
abstract class HerTrailDatabase : RoomDatabase() {
    abstract fun dao(): HerTrailDao

    companion object {
        @Volatile private var INSTANCE: HerTrailDatabase? = null

        fun getDatabase(context: Context): HerTrailDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HerTrailDatabase::class.java,
                    "hertrail_database"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Demo estimates, deliberately installed ONLY on first database creation.
                        val examples = listOf(
                            arrayOf("Kok Zhailau", "Almaty", "Moderate", "10.5", "5",
                                "Explore a scenic mountain meadow near Almaty. Sample route details."),
                            arrayOf("Butakovka Waterfall", "Almaty", "Easy", "6.0", "3",
                                "A nature walk to a waterfall. Sample route details."),
                            arrayOf("Medeu to Shymbulak", "Almaty", "Hard", "12.0", "6",
                                "A longer mountain outing. Sample route details.")
                        )
                        examples.forEach { row ->
                            db.execSQL(
                                "INSERT INTO trails (name, location, difficulty, distanceKm, durationHours, description) " +
                                    "VALUES (?, ?, ?, ?, ?, ?)",
                                arrayOf(row[0], row[1], row[2], row[3].toDouble(), row[4].toInt(), row[5])
                            )
                        }
                    }
                }).build().also { INSTANCE = it }
            }
    }
}

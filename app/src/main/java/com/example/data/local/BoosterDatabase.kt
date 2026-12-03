package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.BoostOrder
import com.example.data.model.BoosterPackage

@Database(
  entities = [BoosterPackage::class, BoostOrder::class],
  version = 1,
  exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class BoosterDatabase : RoomDatabase() {
  abstract fun packageDao(): PackageDao

  abstract fun orderDao(): OrderDao

  companion object {
    @Volatile private var INSTANCE: BoosterDatabase? = null

    fun getInstance(context: Context): BoosterDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                BoosterDatabase::class.java,
                "followers_booster.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}

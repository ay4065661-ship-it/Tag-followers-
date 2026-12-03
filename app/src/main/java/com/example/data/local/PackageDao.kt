package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BoosterPackage
import kotlinx.coroutines.flow.Flow

@Dao
interface PackageDao {
  @Query("SELECT * FROM packages WHERE isActive = 1 ORDER BY sortOrder ASC, priceInr ASC")
  fun observeActivePackages(): Flow<List<BoosterPackage>>

  @Query("SELECT * FROM packages ORDER BY sortOrder ASC, priceInr ASC")
  fun observeAllPackages(): Flow<List<BoosterPackage>>

  @Query("SELECT COUNT(*) FROM packages")
  suspend fun getPackageCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPackage(pkg: BoosterPackage): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPackages(packages: List<BoosterPackage>)

  @Update
  suspend fun updatePackage(pkg: BoosterPackage)

  @Query("DELETE FROM packages WHERE id = :id")
  suspend fun deletePackageById(id: Long)
}

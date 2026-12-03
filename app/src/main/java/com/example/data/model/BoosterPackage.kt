package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packages")
data class BoosterPackage(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val followersCount: Int,
  val priceInr: Int,
  val badgeText: String,
  val deliveryEstimate: String,
  val isActive: Boolean = true,
  val sortOrder: Int = 0,
)

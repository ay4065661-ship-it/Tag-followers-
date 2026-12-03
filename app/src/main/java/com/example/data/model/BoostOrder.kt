package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class BoostOrder(
  @PrimaryKey val orderId: String,
  val instagramUsername: String,
  val packageId: Long,
  val followersCount: Int,
  val amountInr: Int,
  val orderStatus: OrderStatus = OrderStatus.PENDING,
  val paymentStatus: PaymentStatus = PaymentStatus.UNPAID,
  val upiTransactionId: String? = null,
  val adminNote: String? = null,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

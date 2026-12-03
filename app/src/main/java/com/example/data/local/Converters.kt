package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus

class Converters {
  @TypeConverter
  fun fromOrderStatus(status: OrderStatus): String = status.name

  @TypeConverter
  fun toOrderStatus(value: String): OrderStatus =
    OrderStatus.entries.firstOrNull { it.name == value } ?: OrderStatus.PENDING

  @TypeConverter
  fun fromPaymentStatus(status: PaymentStatus): String = status.name

  @TypeConverter
  fun toPaymentStatus(value: String): PaymentStatus =
    PaymentStatus.entries.firstOrNull { it.name == value } ?: PaymentStatus.UNPAID
}

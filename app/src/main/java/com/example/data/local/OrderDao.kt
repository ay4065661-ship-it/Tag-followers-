package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BoostOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
  @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
  fun observeAllOrders(): Flow<List<BoostOrder>>

  @Query("SELECT * FROM orders WHERE UPPER(orderId) = UPPER(:orderId) LIMIT 1")
  fun observeOrderById(orderId: String): Flow<BoostOrder?>

  @Query("SELECT * FROM orders WHERE UPPER(orderId) = UPPER(:orderId) LIMIT 1")
  suspend fun getOrderById(orderId: String): BoostOrder?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: BoostOrder)

  @Update
  suspend fun updateOrder(order: BoostOrder)

  @Query("DELETE FROM orders WHERE orderId = :orderId")
  suspend fun deleteOrderById(orderId: String)
}

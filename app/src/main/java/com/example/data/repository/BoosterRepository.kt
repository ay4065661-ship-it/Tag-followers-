package com.example.data.repository

import com.example.data.local.OrderDao
import com.example.data.local.PackageDao
import com.example.data.model.BoostOrder
import com.example.data.model.BoosterPackage
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import java.security.SecureRandom
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object AppConstants {
  const val PAYMENT_MOBILE_NUMBER = "9006825709"
  const val UPI_MERCHANT_VPA = "9006825709@upi"
  const val SUPPORT_EMAIL = "support@followersbooster.in"
  const val ADMIN_DEMO_PIN = "1234"
}

class BoosterRepository(
  private val packageDao: PackageDao,
  private val orderDao: OrderDao,
) {
  private val seedMutex = Mutex()
  private val random = SecureRandom()

  val activePackages: Flow<List<BoosterPackage>> = packageDao.observeActivePackages()
  val allPackages: Flow<List<BoosterPackage>> = packageDao.observeAllPackages()
  val allOrders: Flow<List<BoostOrder>> = orderDao.observeAllOrders()

  fun observeOrderById(orderId: String): Flow<BoostOrder?> =
    orderDao.observeOrderById(orderId.trim())

  suspend fun getOrderById(orderId: String): BoostOrder? =
    orderDao.getOrderById(orderId.trim())

  suspend fun ensureDefaultPackagesSeeded() {
    seedMutex.withLock {
      if (packageDao.getPackageCount() == 0) {
        val defaults =
          listOf(
            BoosterPackage(
              followersCount = 200,
              priceInr = 5,
              badgeText = "Starter",
              deliveryEstimate = "Gradual delivery • 6–12 hrs",
              isActive = true,
              sortOrder = 1,
            ),
            BoosterPackage(
              followersCount = 400,
              priceInr = 10,
              badgeText = "Popular",
              deliveryEstimate = "Gradual delivery • 12–24 hrs",
              isActive = true,
              sortOrder = 2,
            ),
            BoosterPackage(
              followersCount = 1000,
              priceInr = 20,
              badgeText = "Best Value",
              deliveryEstimate = "Steady creator boost • 24–48 hrs",
              isActive = true,
              sortOrder = 3,
            ),
            BoosterPackage(
              followersCount = 5000,
              priceInr = 80,
              badgeText = "Pro Boost",
              deliveryEstimate = "Multi-wave growth • 2–4 days",
              isActive = true,
              sortOrder = 4,
            ),
          )
        packageDao.insertPackages(defaults)
      }
    }
  }

  suspend fun placeOrder(rawUsername: String, selectedPackage: BoosterPackage): BoostOrder {
    val cleanUsername = rawUsername.trim().removePrefix("@")
    val uniqueOrderId = generateUniqueOrderId()
    val now = System.currentTimeMillis()
    val order =
      BoostOrder(
        orderId = uniqueOrderId,
        instagramUsername = cleanUsername,
        packageId = selectedPackage.id,
        followersCount = selectedPackage.followersCount,
        amountInr = selectedPackage.priceInr,
        orderStatus = OrderStatus.PENDING,
        paymentStatus = PaymentStatus.UNPAID,
        upiTransactionId = null,
        adminNote = null,
        createdAtMillis = now,
        updatedAtMillis = now,
      )
    orderDao.insertOrder(order)
    return order
  }

  suspend fun submitUpiTransactionId(orderId: String, transactionId: String): BoostOrder? {
    val existing = orderDao.getOrderById(orderId.trim()) ?: return null
    val updated =
      existing.copy(
        upiTransactionId = transactionId.trim().uppercase(),
        paymentStatus = PaymentStatus.PENDING_VERIFICATION,
        adminNote = null,
        updatedAtMillis = System.currentTimeMillis(),
      )
    orderDao.updateOrder(updated)
    return updated
  }

  suspend fun verifyOrderPayment(orderId: String): BoostOrder? {
    val existing = orderDao.getOrderById(orderId.trim()) ?: return null
    val updated =
      existing.copy(
        paymentStatus = PaymentStatus.VERIFIED,
        adminNote = null,
        updatedAtMillis = System.currentTimeMillis(),
      )
    orderDao.updateOrder(updated)
    return updated
  }

  suspend fun rejectOrderPayment(orderId: String, reason: String): BoostOrder? {
    val existing = orderDao.getOrderById(orderId.trim()) ?: return null
    val updated =
      existing.copy(
        paymentStatus = PaymentStatus.REJECTED,
        adminNote = reason.trim().ifEmpty { "Transaction ID could not be matched. Please recheck and submit again." },
        updatedAtMillis = System.currentTimeMillis(),
      )
    orderDao.updateOrder(updated)
    return updated
  }

  suspend fun updateOrderStatus(orderId: String, status: OrderStatus): BoostOrder? {
    val existing = orderDao.getOrderById(orderId.trim()) ?: return null
    val updated =
      existing.copy(
        orderStatus = status,
        updatedAtMillis = System.currentTimeMillis(),
      )
    orderDao.updateOrder(updated)
    return updated
  }

  suspend fun deleteOrder(orderId: String) {
    orderDao.deleteOrderById(orderId.trim())
  }

  suspend fun savePackage(pkg: BoosterPackage) {
    if (pkg.id == 0L) {
      packageDao.insertPackage(pkg)
    } else {
      packageDao.updatePackage(pkg)
    }
  }

  suspend fun deletePackage(id: Long) {
    packageDao.deletePackageById(id)
  }

  private suspend fun generateUniqueOrderId(): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    repeat(10) {
      val code = buildString {
        append("FB-")
        repeat(6) { append(chars[random.nextInt(chars.length)]) }
      }
      if (orderDao.getOrderById(code) == null) {
        return code
      }
    }
    return "FB-${(System.currentTimeMillis() % 900000L) + 100000L}"
  }
}

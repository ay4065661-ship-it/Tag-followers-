package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BoosterDatabase
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.repository.BoosterRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BoosterRepositoryTest {
  private lateinit var db: BoosterDatabase
  private lateinit var repo: BoosterRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db =
      Room.inMemoryDatabaseBuilder(context, BoosterDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repo = BoosterRepository(db.packageDao(), db.orderDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `default four packages are seeded accurately`() = runTest {
    repo.ensureDefaultPackagesSeeded()
    val packages = repo.activePackages.first()
    assertEquals(4, packages.size)
    assertEquals(listOf(5 to 200, 10 to 400, 20 to 1000, 80 to 5000), packages.map { it.priceInr to it.followersCount })
  }

  @Test
  fun `order is never marked paid before manual admin verification`() = runTest {
    repo.ensureDefaultPackagesSeeded()
    val pkg = repo.activePackages.first().first()

    val created = repo.placeOrder("@creator_handle", pkg)
    assertEquals("creator_handle", created.instagramUsername)
    assertTrue(created.orderId.startsWith("FB-"))
    assertEquals(OrderStatus.PENDING, created.orderStatus)
    assertEquals(PaymentStatus.UNPAID, created.paymentStatus)

    val afterUtr = repo.submitUpiTransactionId(created.orderId, "412345678901")
    assertNotNull(afterUtr)
    assertEquals(PaymentStatus.PENDING_VERIFICATION, afterUtr!!.paymentStatus)
    assertNotEquals(PaymentStatus.VERIFIED, afterUtr.paymentStatus)

    val verified = repo.verifyOrderPayment(created.orderId)
    assertEquals(PaymentStatus.VERIFIED, verified!!.paymentStatus)

    val processing = repo.updateOrderStatus(created.orderId, OrderStatus.PROCESSING)
    assertEquals(OrderStatus.PROCESSING, processing!!.orderStatus)

    val completed = repo.updateOrderStatus(created.orderId, OrderStatus.COMPLETED)
    assertEquals(OrderStatus.COMPLETED, completed!!.orderStatus)
  }
}

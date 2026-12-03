package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BoosterDatabase
import com.example.data.model.BoostOrder
import com.example.data.model.BoosterPackage
import com.example.data.model.OrderStatus
import com.example.data.repository.BoosterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
  val usernameInput: String = "",
  val usernameError: String? = null,
  val selectedPackageId: Long? = null,
  val isPlacingOrder: Boolean = false,
)

class BoosterViewModel(application: Application) : AndroidViewModel(application) {
  private val database = BoosterDatabase.getInstance(application)
  private val repository = BoosterRepository(database.packageDao(), database.orderDao())

  val activePackages: StateFlow<List<BoosterPackage>> =
    repository.activePackages.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val allPackages: StateFlow<List<BoosterPackage>> =
    repository.allPackages.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val allOrders: StateFlow<List<BoostOrder>> =
    repository.allOrders.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _homeState = MutableStateFlow(HomeUiState())
  val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

  val selectedPackage: StateFlow<BoosterPackage?> =
    combine(activePackages, _homeState) { packages, home ->
        packages.firstOrNull { it.id == home.selectedPackageId } ?: packages.firstOrNull()
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null,
      )

  private val _orderSearchQuery = MutableStateFlow("")
  val orderSearchQuery: StateFlow<String> = _orderSearchQuery.asStateFlow()

  private val _isAdminUnlocked = MutableStateFlow(false)
  val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

  init {
    viewModelScope.launch { repository.ensureDefaultPackagesSeeded() }
  }

  fun onUsernameChanged(raw: String) {
    val sanitized = raw.replace(" ", "").take(32)
    _homeState.update { it.copy(usernameInput = sanitized, usernameError = null) }
  }

  fun onSelectPackage(packageId: Long) {
    _homeState.update { it.copy(selectedPackageId = packageId) }
  }

  fun placeOrder(onOrderCreated: (String) -> Unit) {
    val currentUsername = _homeState.value.usernameInput.trim().removePrefix("@")
    val validationError = validateInstagramUsername(currentUsername)
    if (validationError != null) {
      _homeState.update { it.copy(usernameError = validationError) }
      return
    }

    val pkg = selectedPackage.value ?: return
    if (_homeState.value.isPlacingOrder) return

    viewModelScope.launch {
      _homeState.update { it.copy(isPlacingOrder = true) }
      val created = repository.placeOrder(currentUsername, pkg)
      _homeState.update { it.copy(usernameInput = "", usernameError = null, isPlacingOrder = false) }
      onOrderCreated(created.orderId)
    }
  }

  fun observeOrder(orderId: String): Flow<BoostOrder?> = repository.observeOrderById(orderId)

  fun submitUpiTransactionId(orderId: String, transactionId: String, onDone: (Boolean) -> Unit) {
    val trimmed = transactionId.trim()
    if (trimmed.length < 6) {
      onDone(false)
      return
    }
    viewModelScope.launch {
      val updated = repository.submitUpiTransactionId(orderId, trimmed)
      onDone(updated != null)
    }
  }

  fun onOrderSearchQueryChanged(query: String) {
    _orderSearchQuery.value = query
  }

  fun findOrderById(orderId: String, onResult: (BoostOrder?) -> Unit) {
    viewModelScope.launch {
      val found = repository.getOrderById(orderId)
      onResult(found)
    }
  }

  fun unlockAdmin() {
    _isAdminUnlocked.value = true
  }

  fun lockAdmin() {
    _isAdminUnlocked.value = false
  }

  fun verifyOrderPayment(orderId: String) {
    viewModelScope.launch { repository.verifyOrderPayment(orderId) }
  }

  fun rejectOrderPayment(orderId: String, reason: String) {
    viewModelScope.launch { repository.rejectOrderPayment(orderId, reason) }
  }

  fun updateOrderStatus(orderId: String, status: OrderStatus) {
    viewModelScope.launch { repository.updateOrderStatus(orderId, status) }
  }

  fun deleteOrder(orderId: String) {
    viewModelScope.launch { repository.deleteOrder(orderId) }
  }

  fun savePackage(pkg: BoosterPackage) {
    viewModelScope.launch { repository.savePackage(pkg) }
  }

  fun deletePackage(id: Long) {
    viewModelScope.launch { repository.deletePackage(id) }
  }

  private fun validateInstagramUsername(username: String): String? {
    if (username.isEmpty()) return "Please enter your Instagram username."
    if (username.length < 2) return "Username must be at least 2 characters."
    if (username.length > 30) return "Instagram usernames are max 30 characters."
    val regex = Regex("^[A-Za-z0-9._]+$")
    if (!regex.matches(username)) {
      return "Use only letters, numbers, dots (.), and underscores (_)."
    }
    if (username.startsWith(".") || username.endsWith(".") || username.contains("..")) {
      return "Username cannot start, end, or contain consecutive dots."
    }
    return null
  }
}

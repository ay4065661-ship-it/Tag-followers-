package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BoostOrder
import com.example.data.model.BoosterPackage
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StatusSuccessText
import com.example.ui.util.copyToClipboard
import com.example.ui.util.formatFollowersCount
import com.example.ui.util.formatTimestamp

private enum class AdminOrderFilter(val label: String) {
  ALL("All"),
  NEEDS_VERIFICATION("Needs Review"),
  PENDING("Pending"),
  PROCESSING("Processing"),
  COMPLETED("Completed"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
  orders: List<BoostOrder>,
  packages: List<BoosterPackage>,
  onBack: () -> Unit,
  onLockAdmin: () -> Unit,
  onVerifyPayment: (String) -> Unit,
  onRejectPayment: (String, String) -> Unit,
  onUpdateOrderStatus: (String, OrderStatus) -> Unit,
  onDeleteOrder: (String) -> Unit,
  onSavePackage: (BoosterPackage) -> Unit,
  onDeletePackage: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var adminSearch by remember { mutableStateOf("") }
  var orderFilter by remember { mutableStateOf(AdminOrderFilter.ALL) }

  var editingPackage by remember { mutableStateOf<BoosterPackage?>(null) }
  var showPackageDialog by remember { mutableStateOf(false) }
  var rejectTargetOrderId by remember { mutableStateOf<String?>(null) }
  var deleteTargetOrderId by remember { mutableStateOf<String?>(null) }

  val pendingVerificationCount =
    orders.count { it.paymentStatus == PaymentStatus.PENDING_VERIFICATION }
  val verifiedRevenue =
    orders.filter { it.paymentStatus == PaymentStatus.VERIFIED }.sumOf { it.amountInr }

  val filteredOrders =
    remember(orders, adminSearch, orderFilter) {
      orders.filter { order ->
        val matchesFilter =
          when (orderFilter) {
            AdminOrderFilter.ALL -> true
            AdminOrderFilter.NEEDS_VERIFICATION ->
              order.paymentStatus == PaymentStatus.PENDING_VERIFICATION
            AdminOrderFilter.PENDING -> order.orderStatus == OrderStatus.PENDING
            AdminOrderFilter.PROCESSING -> order.orderStatus == OrderStatus.PROCESSING
            AdminOrderFilter.COMPLETED -> order.orderStatus == OrderStatus.COMPLETED
          }
        val q = adminSearch.trim()
        val matchesQuery =
          q.isEmpty() ||
            order.orderId.contains(q, ignoreCase = true) ||
            order.instagramUsername.contains(q, ignoreCase = true) ||
            (order.upiTransactionId?.contains(q, ignoreCase = true) == true)
        matchesFilter && matchesQuery
      }
    }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Admin Panel",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
            )
          }
        },
        actions = {
          IconButton(
            onClick = {
              onLockAdmin()
              onBack()
            },
            modifier = Modifier.testTag("admin_lock_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = "Lock Admin Panel",
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
      )
    },
    floatingActionButton = {
      if (selectedTab == 1) {
        FloatingActionButton(
          onClick = {
            editingPackage = null
            showPackageDialog = true
          },
          containerColor = BrandMagenta,
          contentColor = Color.White,
          modifier = Modifier.testTag("admin_add_package_fab"),
        ) {
          Icon(imageVector = Icons.Filled.Add, contentDescription = "Add Package")
        }
      }
    },
    modifier = modifier,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      ) {
        // Admin KPI Strip
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdminStatCard(
            title = "Orders",
            value = "${orders.size}",
            modifier = Modifier.weight(1f),
          )
          AdminStatCard(
            title = "To Verify",
            value = "$pendingVerificationCount",
            highlight = pendingVerificationCount > 0,
            modifier = Modifier.weight(1f),
          )
          AdminStatCard(
            title = "Verified",
            value = "₹$verifiedRevenue",
            modifier = Modifier.weight(1f),
          )
        }

        // Tabs: Orders | Packages
        SecondaryTabRow(selectedTabIndex = selectedTab) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text("Orders (${orders.size})") },
            icon = {
              Icon(
                imageVector = Icons.Filled.ReceiptLong,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier.testTag("admin_orders_tab"),
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("Packages (${packages.size})") },
            icon = {
              Icon(
                imageVector = Icons.Filled.Inventory2,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier.testTag("admin_packages_tab"),
          )
        }

        if (selectedTab == 0) {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              OutlinedTextField(
                value = adminSearch,
                onValueChange = { adminSearch = it },
                placeholder = { Text("Search Order ID, @username, or UTR") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_order_search_input"),
              )
            }

            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AdminOrderFilter.entries) { filter ->
                  FilterChip(
                    selected = orderFilter == filter,
                    onClick = { orderFilter = filter },
                    label = { Text(filter.label) },
                  )
                }
              }
            }

            if (filteredOrders.isEmpty()) {
              item {
                Surface(
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                  shape = RoundedCornerShape(18.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.ReceiptLong,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(40.dp),
                    )
                    Text("No orders to show", style = MaterialTheme.typography.titleMedium)
                    Text(
                      text = "Customer orders placed from the Boost screen will appear here for manual payment verification.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            } else {
              items(filteredOrders, key = { it.orderId }) { order ->
                AdminOrderCard(
                  order = order,
                  onVerifyPayment = { onVerifyPayment(order.orderId) },
                  onRejectPayment = { rejectTargetOrderId = order.orderId },
                  onUpdateStatus = { newStatus -> onUpdateOrderStatus(order.orderId, newStatus) },
                  onDeleteOrder = { deleteTargetOrderId = order.orderId },
                )
              }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(packages, key = { it.id }) { pkg ->
              AdminPackageCard(
                pkg = pkg,
                onToggleActive = { active -> onSavePackage(pkg.copy(isActive = active)) },
                onEdit = {
                  editingPackage = pkg
                  showPackageDialog = true
                },
                onDelete = { onDeletePackage(pkg.id) },
              )
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
          }
        }
      }
    }
  }

  if (showPackageDialog) {
    PackageEditorDialog(
      initial = editingPackage,
      nextSortOrder = (packages.maxOfOrNull { it.sortOrder } ?: 0) + 1,
      onDismiss = { showPackageDialog = false },
      onSave = { saved ->
        onSavePackage(saved)
        showPackageDialog = false
      },
    )
  }

  if (rejectTargetOrderId != null) {
    RejectPaymentDialog(
      orderId = rejectTargetOrderId!!,
      onDismiss = { rejectTargetOrderId = null },
      onConfirmReject = { reason ->
        onRejectPayment(rejectTargetOrderId!!, reason)
        rejectTargetOrderId = null
      },
    )
  }

  if (deleteTargetOrderId != null) {
    AlertDialog(
      onDismissRequest = { deleteTargetOrderId = null },
      title = { Text("Delete Order?") },
      text = {
        Text("Remove order ${deleteTargetOrderId!!} permanently from the order history?")
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteOrder(deleteTargetOrderId!!)
            deleteTargetOrderId = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
          Text("Delete")
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTargetOrderId = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun AdminStatCard(
  title: String,
  value: String,
  highlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Surface(
    color =
      if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
      else MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        fontFamily = OutfitFontFamily,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = if (highlight) BrandMagenta else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun AdminOrderCard(
  order: BoostOrder,
  onVerifyPayment: () -> Unit,
  onRejectPayment: () -> Unit,
  onUpdateStatus: (OrderStatus) -> Unit,
  onDeleteOrder: () -> Unit,
) {
  val context = LocalContext.current

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_order_card_${order.orderId}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = order.orderId,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "@${order.instagramUsername}",
            style = MaterialTheme.typography.titleSmall,
            color = BrandMagenta,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "₹${order.amountInr}",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
          )
          IconButton(onClick = onDeleteOrder) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = "Delete order",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Text(
        text =
          "${formatFollowersCount(order.followersCount)} Followers • ${formatTimestamp(order.createdAtMillis)}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OrderStatusBadge(status = order.orderStatus)
        PaymentStatusBadge(status = order.paymentStatus)
      }

      // Submitted UPI Transaction ID Box
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "UPI Transaction ID (UTR)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = order.upiTransactionId ?: "Not submitted yet",
              fontFamily = JetBrainsMonoFontFamily,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
            )
          }
          if (!order.upiTransactionId.isNullOrBlank()) {
            IconButton(
              onClick = {
                copyToClipboard(
                  context,
                  "UTR",
                  order.upiTransactionId,
                  "UTR ${order.upiTransactionId} copied",
                )
              }
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy UTR",
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      // Payment Verification Buttons
      if (order.paymentStatus != PaymentStatus.VERIFIED) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onVerifyPayment,
            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccessText),
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.weight(1f)
                .height(44.dp)
                .testTag("admin_verify_payment_${order.orderId}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Verify Payment")
          }
          OutlinedButton(
            onClick = onRejectPayment,
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.weight(1f)
                .height(44.dp)
                .testTag("admin_reject_payment_${order.orderId}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Reject")
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

      // Update Order Status Controls
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Update Order Status",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OrderStatus.entries.forEach { statusOption ->
            FilterChip(
              selected = order.orderStatus == statusOption,
              onClick = { onUpdateStatus(statusOption) },
              label = { Text(statusOption.label) },
              modifier =
                Modifier.weight(1f).testTag("admin_status_${order.orderId}_${statusOption.name}"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdminPackageCard(
  pkg: BoosterPackage,
  onToggleActive: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "${formatFollowersCount(pkg.followersCount)} Followers",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = "₹${pkg.priceInr}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = "${pkg.badgeText} • ${pkg.deliveryEstimate}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Switch(
        checked = pkg.isActive,
        onCheckedChange = onToggleActive,
      )

      IconButton(onClick = onEdit) {
        Icon(imageVector = Icons.Filled.Edit, contentDescription = "Edit package")
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Filled.Delete,
          contentDescription = "Delete package",
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
private fun PackageEditorDialog(
  initial: BoosterPackage?,
  nextSortOrder: Int,
  onDismiss: () -> Unit,
  onSave: (BoosterPackage) -> Unit,
) {
  var followersText by remember { mutableStateOf(initial?.followersCount?.toString() ?: "") }
  var priceText by remember { mutableStateOf(initial?.priceInr?.toString() ?: "") }
  var badgeText by remember { mutableStateOf(initial?.badgeText ?: "Special") }
  var deliveryEstimate by remember {
    mutableStateOf(initial?.deliveryEstimate ?: "Gradual organic delivery • 12–24 hrs")
  }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Add Followers Package" else "Edit Package") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = followersText,
          onValueChange = {
            followersText = it.filter { ch -> ch.isDigit() }
            error = null
          },
          label = { Text("Followers Count") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("pkg_followers_input"),
        )
        OutlinedTextField(
          value = priceText,
          onValueChange = {
            priceText = it.filter { ch -> ch.isDigit() }
            error = null
          },
          label = { Text("Price (₹ INR)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("pkg_price_input"),
        )
        OutlinedTextField(
          value = badgeText,
          onValueChange = { badgeText = it.take(18) },
          label = { Text("Badge Label (e.g. Popular)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = deliveryEstimate,
          onValueChange = { deliveryEstimate = it.take(60) },
          label = { Text("Delivery Info") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (error != null) {
          Text(
            text = error!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val followers = followersText.toIntOrNull()
          val price = priceText.toIntOrNull()
          if (followers == null || followers <= 0 || price == null || price <= 0) {
            error = "Enter valid positive numbers for followers and price."
            return@Button
          }
          onSave(
            BoosterPackage(
              id = initial?.id ?: 0L,
              followersCount = followers,
              priceInr = price,
              badgeText = badgeText.trim().ifEmpty { "Boost" },
              deliveryEstimate =
                deliveryEstimate.trim().ifEmpty { "Gradual delivery • 12–24 hrs" },
              isActive = initial?.isActive ?: true,
              sortOrder = initial?.sortOrder ?: nextSortOrder,
            )
          )
        },
        modifier = Modifier.testTag("pkg_save_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun RejectPaymentDialog(
  orderId: String,
  onDismiss: () -> Unit,
  onConfirmReject: (String) -> Unit,
) {
  var reason by remember { mutableStateOf("UTR not found in UPI statement.") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Reject Payment ($orderId)") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Explain why this payment could not be verified so the customer can submit a valid UTR.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it },
          label = { Text("Reason") },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmReject(reason) },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
      ) {
        Text("Reject Payment")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

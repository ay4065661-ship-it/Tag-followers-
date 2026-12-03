package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.data.model.BoostOrder
import com.example.data.model.OrderStatus
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.util.formatFollowersCount
import com.example.ui.util.formatTimestamp

@Composable
fun TrackOrdersScreen(
  orders: List<BoostOrder>,
  searchQuery: String,
  onSearchQueryChanged: (String) -> Unit,
  onLookupOrderById: (String, (BoostOrder?) -> Unit) -> Unit,
  onOpenOrder: (String) -> Unit,
  onNavigateHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  var selectedFilter by remember { mutableStateOf<OrderStatus?>(null) }
  var lookupError by remember { mutableStateOf<String?>(null) }

  val filteredOrders =
    remember(orders, searchQuery, selectedFilter) {
      orders.filter { order ->
        val matchesStatus = selectedFilter == null || order.orderStatus == selectedFilter
        val q = searchQuery.trim()
        val matchesQuery =
          q.isEmpty() ||
            order.orderId.contains(q, ignoreCase = true) ||
            order.instagramUsername.contains(q, ignoreCase = true)
        matchesStatus && matchesQuery
      }
    }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Order ID Lookup Box
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Track Order History by Order ID",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Enter your unique Order ID (e.g. FB-482910) or Instagram username to inspect payment & delivery progress.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
              value = searchQuery,
              onValueChange = {
                onSearchQueryChanged(it)
                lookupError = null
              },
              placeholder = { Text("Enter Order ID (e.g. FB-...)") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.Search,
                  contentDescription = "Search Order ID",
                  tint = BrandMagenta,
                )
              },
              isError = lookupError != null,
              supportingText = lookupError?.let { err -> { Text(err) } },
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(
                  capitalization = KeyboardCapitalization.Characters,
                  imeAction = ImeAction.Search,
                ),
              keyboardActions =
                KeyboardActions(
                  onSearch = {
                    focusManager.clearFocus()
                    if (searchQuery.isNotBlank()) {
                      onLookupOrderById(searchQuery) { found ->
                        if (found != null) {
                          onOpenOrder(found.orderId)
                        } else {
                          lookupError = "No order found with ID \"$searchQuery\"."
                        }
                      }
                    }
                  }
                ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("order_lookup_input"),
            )

            Button(
              onClick = {
                focusManager.clearFocus()
                val query = searchQuery.trim()
                if (query.isEmpty()) {
                  lookupError = "Please enter an Order ID first."
                } else {
                  onLookupOrderById(query) { found ->
                    if (found != null) {
                      onOpenOrder(found.orderId)
                    } else {
                      lookupError = "No order found with ID \"$query\"."
                    }
                  }
                }
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("lookup_order_button"),
            ) {
              Text("Find Order", fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // Status Filter Chips
      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          item {
            FilterChip(
              selected = selectedFilter == null,
              onClick = { selectedFilter = null },
              label = { Text("All (${orders.size})") },
            )
          }
          items(OrderStatus.entries) { status ->
            val count = orders.count { it.orderStatus == status }
            FilterChip(
              selected = selectedFilter == status,
              onClick = {
                selectedFilter = if (selectedFilter == status) null else status
              },
              label = { Text("${status.label} ($count)") },
            )
          }
        }
      }

      // Order List or Empty State
      if (filteredOrders.isEmpty()) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
              )
              Text(
                text = if (orders.isEmpty()) "No orders placed yet" else "No matching orders",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text =
                  if (orders.isEmpty()) {
                    "Pick a followers package on the Boost tab to generate your first Order ID."
                  } else {
                    "Try clearing the filter or checking your Order ID."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (orders.isEmpty()) {
                Button(
                  onClick = onNavigateHome,
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.RocketLaunch,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Browse Packages")
                }
              }
            }
          }
        }
      } else {
        items(filteredOrders, key = { it.orderId }) { order ->
          OrderHistoryCard(
            order = order,
            onClick = { onOpenOrder(order.orderId) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun OrderHistoryCard(
  order: BoostOrder,
  onClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("order_card_${order.orderId}"),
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
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "₹${order.amountInr}",
            fontFamily = OutfitFontFamily,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BrandMagenta,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open order details",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OrderStatusBadge(status = order.orderStatus)
        PaymentStatusBadge(status = order.paymentStatus)
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "${formatFollowersCount(order.followersCount)} Followers",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = formatTimestamp(order.createdAtMillis),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

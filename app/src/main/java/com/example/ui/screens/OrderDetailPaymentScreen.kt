package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BoostOrder
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.repository.AppConstants
import com.example.ui.components.GradientButton
import com.example.ui.components.OrderIdPill
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.theme.StatusSuccessText
import com.example.ui.theme.WarmSunsetGradient
import com.example.ui.util.copyToClipboard
import com.example.ui.util.formatFollowersCount
import com.example.ui.util.formatTimestamp
import com.example.ui.util.launchUpiPaymentIntent
import com.example.ui.util.launchWhatsAppSupport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailPaymentScreen(
  order: BoostOrder?,
  onBack: () -> Unit,
  onSubmitUpiTransactionId: (String, (Boolean) -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current

  var utrInput by remember(order?.orderId) { mutableStateOf(order?.upiTransactionId ?: "") }
  var utrError by remember { mutableStateOf<String?>(null) }
  var showSubmitSuccessBanner by remember { mutableStateOf(false) }
  var showNoUpiAppDialog by remember { mutableStateOf(false) }

  LaunchedEffect(order?.upiTransactionId) {
    if (!order?.upiTransactionId.isNullOrBlank() && utrInput.isBlank()) {
      utrInput = order?.upiTransactionId.orEmpty()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = if (order != null) "Order ${order.orderId}" else "Order Details",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("order_detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
      )
    },
    modifier = modifier,
  ) { innerPadding ->
    if (order == null) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp),
          )
          Text("Order not found", style = MaterialTheme.typography.headlineSmall)
          Text(
            text = "Please verify your Order ID and try again.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(onClick = onBack) { Text("Go Back") }
        }
      }
      return@Scaffold
    }

    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Order Summary & Badges Card
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "Order ID (Tap to Copy)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  OrderIdPill(
                    orderId = order.orderId,
                    onCopy = {
                      copyToClipboard(
                        context,
                        "Order ID",
                        order.orderId,
                        "Order ID ${order.orderId} copied",
                      )
                    },
                    modifier = Modifier.testTag("order_id_pill"),
                  )
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "Amount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = "₹${order.amountInr}",
                    fontFamily = OutfitFontFamily,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandMagenta,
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

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

              DetailKeyValueRow("Instagram Username", "@${order.instagramUsername}")
              DetailKeyValueRow(
                "Package",
                "${formatFollowersCount(order.followersCount)} Followers",
              )
              DetailKeyValueRow("Created", formatTimestamp(order.createdAtMillis))
            }
          }
        }

        // Order Status Timeline (Pending -> Processing -> Completed)
        item {
          OrderStatusTimelineCard(currentStatus = order.orderStatus)
        }

        // Payment Section: NEVER show Paid before manual verification!
        item {
          if (order.paymentStatus == PaymentStatus.VERIFIED) {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(22.dp),
              border = BorderStroke(1.5.dp, StatusSuccessText.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(44.dp)
                      .clip(CircleShape)
                      .background(StatusSuccessText.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = StatusSuccessText,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Payment Verified by Admin",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = StatusSuccessText,
                  )
                  Text(
                    text = "Verified UPI Ref: ${order.upiTransactionId ?: "Confirmed"}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            UpiPaymentAndVerificationCard(
              order = order,
              utrInput = utrInput,
              utrError = utrError,
              showSubmitSuccessBanner = showSubmitSuccessBanner,
              onUtrChanged = {
                utrInput = it.replace(" ", "").take(36)
                utrError = null
                showSubmitSuccessBanner = false
              },
              onCopyNumber = {
                copyToClipboard(
                  context,
                  "UPI Number",
                  AppConstants.PAYMENT_MOBILE_NUMBER,
                  "Payment number ${AppConstants.PAYMENT_MOBILE_NUMBER} copied",
                )
              },
              onPayNow = {
                val opened =
                  launchUpiPaymentIntent(
                    context = context,
                    amountInr = order.amountInr,
                    orderId = order.orderId,
                  )
                if (!opened) {
                  showNoUpiAppDialog = true
                }
              },
              onSubmitUtr = {
                focusManager.clearFocus()
                onSubmitUpiTransactionId(utrInput) { valid ->
                  if (valid) {
                    showSubmitSuccessBanner = true
                    utrError = null
                  } else {
                    utrError = "Please enter a valid UPI Transaction ID / UTR (min 6 characters)."
                  }
                }
              },
            )
          }
        }

        // Delivery Disclaimer & Contact Support
        item {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Info,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Delivery & Verification Info",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text = stringResource(R.string.delivery_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedButton(
                onClick = { launchWhatsAppSupport(context, order.orderId) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("order_contact_support_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.SupportAgent,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Contact Support About This Order")
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }

  if (showNoUpiAppDialog && order != null) {
    AlertDialog(
      onDismissRequest = { showNoUpiAppDialog = false },
      icon = {
        Icon(
          imageVector = Icons.Filled.PhoneAndroid,
          contentDescription = null,
          tint = BrandMagenta,
        )
      },
      title = { Text("Pay via Any UPI App") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "No UPI payment app was found directly on this device. You can pay from any phone using PhonePe, Google Pay, Paytm, or BHIM:",
            style = MaterialTheme.typography.bodyMedium,
          )
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Mobile Number: ${AppConstants.PAYMENT_MOBILE_NUMBER}", fontWeight = FontWeight.Bold)
              Text("Amount: ₹${order.amountInr}")
              Text("Remark / Note: ${order.orderId}")
            }
          }
          Text(
            text = "After completing payment, enter your 12-digit UPI Transaction ID (UTR) below for manual admin verification.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            copyToClipboard(
              context,
              "UPI Number",
              AppConstants.PAYMENT_MOBILE_NUMBER,
              "Payment number ${AppConstants.PAYMENT_MOBILE_NUMBER} copied",
            )
            showNoUpiAppDialog = false
          }
        ) {
          Text("Copy Number")
        }
      },
      dismissButton = {
        TextButton(onClick = { showNoUpiAppDialog = false }) { Text("Close") }
      },
    )
  }
}

@Composable
private fun OrderStatusTimelineCard(currentStatus: OrderStatus) {
  val steps = listOf(OrderStatus.PENDING, OrderStatus.PROCESSING, OrderStatus.COMPLETED)
  val activeIndex = steps.indexOf(currentStatus)

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Order Progress",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        steps.forEachIndexed { index, step ->
          val reached = index <= activeIndex
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .then(
                    if (reached) Modifier.background(PrimaryBrandGradient)
                    else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (reached) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = step.label,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              } else {
                Text(
                  text = "${index + 1}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = step.label,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
              color =
                if (reached) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (index < steps.lastIndex) {
            Box(
              modifier =
                Modifier.width(24.dp)
                  .height(3.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .then(
                    if (index < activeIndex) Modifier.background(PrimaryBrandGradient)
                    else Modifier.background(MaterialTheme.colorScheme.outline)
                  )
            )
          }
        }
      }
    }
  }
}

@Composable
private fun UpiPaymentAndVerificationCard(
  order: BoostOrder,
  utrInput: String,
  utrError: String?,
  showSubmitSuccessBanner: Boolean,
  onUtrChanged: (String) -> Unit,
  onCopyNumber: () -> Unit,
  onPayNow: () -> Unit,
  onSubmitUtr: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp).clip(CircleShape).background(WarmSunsetGradient),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Payment,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        }
        Column {
          Text(
            text = "Complete UPI Payment",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Pay ₹${order.amountInr} and submit your Transaction ID",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Highlighted Payment Mobile Number Box
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DeepIndigo)
            .padding(16.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = stringResource(R.string.label_payment_number),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.78f),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = AppConstants.PAYMENT_MOBILE_NUMBER,
              fontFamily = JetBrainsMonoFontFamily,
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.testTag("payment_mobile_number_text"),
            )
            Button(
              onClick = onCopyNumber,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = Color.White.copy(alpha = 0.16f),
                  contentColor = Color.White,
                ),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier.testTag("copy_number_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy payment number",
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.btn_copy_number))
            }
          }
          Text(
            text = "UPI Apps: PhonePe • Google Pay • Paytm • BHIM",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
          )
        }
      }

      // Pay Now Button
      GradientButton(
        text = "${stringResource(R.string.btn_pay_now)} (₹${order.amountInr})",
        icon = Icons.Filled.Payment,
        brush = WarmSunsetGradient,
        onClick = onPayNow,
        modifier = Modifier.fillMaxWidth().testTag("pay_now_button"),
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

      // Rejection note if rejected by admin
      if (order.paymentStatus == PaymentStatus.REJECTED && !order.adminNote.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
              text = "Rejected: ${order.adminNote}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }

      // Notice that order is NEVER marked paid before manual admin verification
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = stringResource(R.string.unverified_payment_notice),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(12.dp),
        )
      }

      // Submit UTR Form
      OutlinedTextField(
        value = utrInput,
        onValueChange = onUtrChanged,
        label = { Text(stringResource(R.string.label_upi_tx_id)) },
        placeholder = { Text("Enter 12-digit UTR / Reference ID") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Receipt,
            contentDescription = null,
            tint = BrandMagenta,
          )
        },
        isError = utrError != null,
        supportingText = {
          if (utrError != null) {
            Text(utrError)
          } else if (order.paymentStatus == PaymentStatus.PENDING_VERIFICATION) {
            Text("Submitted UTR is waiting for manual admin verification (not marked Paid yet).")
          }
        },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            imeAction = ImeAction.Done,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("upi_utr_input"),
      )

      AnimatedVisibility(visible = showSubmitSuccessBanner) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Transaction ID submitted! Status is now Pending Verification until admin confirms.",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Button(
        onClick = onSubmitUtr,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_utr_button"),
      ) {
        Text(
          text =
            if (order.paymentStatus == PaymentStatus.PENDING_VERIFICATION) {
              "Update UPI Transaction ID"
            } else {
              stringResource(R.string.btn_submit_utr)
            },
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

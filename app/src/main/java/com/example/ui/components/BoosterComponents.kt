package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BoosterPackage
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.repository.AppConstants
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.theme.StatusErrorBg
import com.example.ui.theme.StatusErrorBgDark
import com.example.ui.theme.StatusErrorText
import com.example.ui.theme.StatusErrorTextDark
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingBgDark
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusPendingTextDark
import com.example.ui.theme.StatusProcessingBg
import com.example.ui.theme.StatusProcessingBgDark
import com.example.ui.theme.StatusProcessingText
import com.example.ui.theme.StatusProcessingTextDark
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBgDark
import com.example.ui.theme.StatusSuccessText
import com.example.ui.theme.StatusSuccessTextDark
import com.example.ui.theme.WarmSunsetGradient
import com.example.ui.util.formatFollowersCount

@Composable
fun GradientButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
  brush: Brush = PrimaryBrandGradient,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.97f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "gradient_btn_scale",
    )

  Button(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interactionSource,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = Color.White,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      ),
    contentPadding = PaddingValues(0.dp),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier.heightIn(min = 52.dp).scale(scale),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 52.dp)
          .then(
            if (enabled) Modifier.background(brush, RoundedCornerShape(16.dp))
            else
              Modifier.background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(16.dp),
              )
          )
          .padding(horizontal = 20.dp, vertical = 14.dp),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun PackageSelectionCard(
  pkg: BoosterPackage,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scale by
    animateFloatAsState(
      targetValue = if (isSelected) 1.02f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "package_scale",
    )
  val containerColor by
    animateColorAsState(
      targetValue =
        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        else MaterialTheme.colorScheme.surface,
      label = "package_bg",
    )

  val borderModifier =
    if (isSelected) {
      Modifier.border(2.dp, WarmSunsetGradient, RoundedCornerShape(20.dp))
    } else {
      Modifier.border(
        1.dp,
        MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
        RoundedCornerShape(20.dp),
      )
    }

  Surface(
    color = containerColor,
    shape = RoundedCornerShape(20.dp),
    tonalElevation = if (isSelected) 4.dp else 1.dp,
    shadowElevation = if (isSelected) 6.dp else 0.dp,
    modifier =
      modifier
        .scale(scale)
        .clip(RoundedCornerShape(20.dp))
        .then(borderModifier)
        .clickable(onClick = onClick)
        .testTag("package_card_${pkg.priceInr}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (pkg.badgeText.isNotBlank()) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .background(
                  if (isSelected) WarmSunsetGradient
                  else
                    Brush.linearGradient(
                      listOf(
                        BrandViolet.copy(alpha = 0.14f),
                        BrandMagenta.copy(alpha = 0.14f),
                      )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = pkg.badgeText,
              style = MaterialTheme.typography.labelSmall,
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        } else {
          Spacer(modifier = Modifier.width(1.dp))
        }

        if (isSelected) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Selected package",
            tint = BrandMagenta,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Column {
        Text(
          text = formatFollowersCount(pkg.followersCount),
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Followers",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(2.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Text(
          text = "₹${pkg.priceInr}",
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = if (isSelected) BrandMagenta else MaterialTheme.colorScheme.primary,
        )
      }

      Text(
        text = pkg.deliveryEstimate,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun OrderStatusBadge(status: OrderStatus, modifier: Modifier = Modifier) {
  val isDark = isSystemInDarkTheme()
  val (bg, fg, icon) =
    when (status) {
      OrderStatus.PENDING ->
        Triple(
          if (isDark) StatusPendingBgDark else StatusPendingBg,
          if (isDark) StatusPendingTextDark else StatusPendingText,
          Icons.Filled.Schedule,
        )
      OrderStatus.PROCESSING ->
        Triple(
          if (isDark) StatusProcessingBgDark else StatusProcessingBg,
          if (isDark) StatusProcessingTextDark else StatusProcessingText,
          Icons.Filled.Sync,
        )
      OrderStatus.COMPLETED ->
        Triple(
          if (isDark) StatusSuccessBgDark else StatusSuccessBg,
          if (isDark) StatusSuccessTextDark else StatusSuccessText,
          Icons.Filled.CheckCircle,
        )
    }
  StatusChip(label = status.label, containerColor = bg, contentColor = fg, icon = icon, modifier = modifier)
}

@Composable
fun PaymentStatusBadge(status: PaymentStatus, modifier: Modifier = Modifier) {
  val isDark = isSystemInDarkTheme()
  val (bg, fg, icon) =
    when (status) {
      PaymentStatus.UNPAID ->
        Triple(
          if (isDark) StatusPendingBgDark else StatusPendingBg,
          if (isDark) StatusPendingTextDark else StatusPendingText,
          Icons.Filled.HourglassTop,
        )
      PaymentStatus.PENDING_VERIFICATION ->
        Triple(
          if (isDark) StatusProcessingBgDark else StatusProcessingBg,
          if (isDark) StatusProcessingTextDark else StatusProcessingText,
          Icons.Filled.PendingActions,
        )
      PaymentStatus.VERIFIED ->
        Triple(
          if (isDark) StatusSuccessBgDark else StatusSuccessBg,
          if (isDark) StatusSuccessTextDark else StatusSuccessText,
          Icons.Filled.Verified,
        )
      PaymentStatus.REJECTED ->
        Triple(
          if (isDark) StatusErrorBgDark else StatusErrorBg,
          if (isDark) StatusErrorTextDark else StatusErrorText,
          Icons.Filled.ErrorOutline,
        )
    }
  StatusChip(label = status.label, containerColor = bg, contentColor = fg, icon = icon, modifier = modifier)
}

@Composable
private fun StatusChip(
  label: String,
  containerColor: Color,
  contentColor: Color,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun OrderIdPill(orderId: String, onCopy: () -> Unit, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.clickable(onClick = onCopy),
  ) {
    Text(
      text = orderId,
      fontFamily = JetBrainsMonoFontFamily,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}

@Composable
fun AdminPinDialog(
  onDismiss: () -> Unit,
  onUnlocked: () -> Unit,
) {
  var pin by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Box(
        modifier =
          Modifier.size(48.dp).clip(CircleShape).background(PrimaryBrandGradient),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.AdminPanelSettings,
          contentDescription = null,
          tint = Color.White,
        )
      }
    },
    title = {
      Text(
        text = "Admin Access",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Enter the admin PIN to verify payments, update order statuses, and manage follower packages.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = pin,
          onValueChange = {
            pin = it.filter { ch -> ch.isDigit() }.take(6)
            error = null
          },
          label = { Text("Admin PIN") },
          singleLine = true,
          isError = error != null,
          supportingText = error?.let { msg -> { Text(msg) } },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          modifier = Modifier.fillMaxWidth().testTag("admin_pin_input"),
        )
        AssistChip(
          onClick = {
            pin = AppConstants.ADMIN_DEMO_PIN
            error = null
          },
          label = { Text("Fill Demo PIN (${AppConstants.ADMIN_DEMO_PIN})") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.LockOpen,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          modifier = Modifier.testTag("fill_demo_pin_chip"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (pin == AppConstants.ADMIN_DEMO_PIN) {
            onUnlocked()
          } else {
            error = "Incorrect PIN. Try ${AppConstants.ADMIN_DEMO_PIN}."
          }
        },
        modifier = Modifier.testTag("admin_unlock_button"),
      ) {
        Text("Unlock")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BoosterPackage
import com.example.ui.HomeUiState
import com.example.ui.components.GradientButton
import com.example.ui.components.PackageSelectionCard
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.HeroDarkOverlayGradient
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.util.formatFollowersCount

@Composable
fun HomeScreen(
  homeState: HomeUiState,
  packages: List<BoosterPackage>,
  selectedPackage: BoosterPackage?,
  onUsernameChanged: (String) -> Unit,
  onSelectPackage: (Long) -> Unit,
  onPlaceOrder: () -> Unit,
  onQuickTrackOrders: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onOpenTerms: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  var showContent by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) { showContent = true }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Banner Card
      item {
        AnimatedVisibility(
          visible = showContent,
          enter = fadeIn() + slideInVertically { -it / 4 },
        ) {
          HeroBannerCard(onQuickTrackOrders = onQuickTrackOrders)
        }
      }

      // Trust & No-Password Assurance Pill
      item {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(PrimaryBrandGradient),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "100% Password-Free & Safe",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.trust_no_password),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Step 1: Enter Instagram Username
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StepNumberBadge(number = "1")
              Text(
                text = stringResource(R.string.label_instagram_username),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }

            OutlinedTextField(
              value = homeState.usernameInput,
              onValueChange = onUsernameChanged,
              placeholder = { Text(stringResource(R.string.placeholder_instagram_username)) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.AlternateEmail,
                  contentDescription = "Instagram Handle",
                  tint = BrandMagenta,
                )
              },
              isError = homeState.usernameError != null,
              supportingText = {
                if (homeState.usernameError != null) {
                  Text(homeState.usernameError)
                } else {
                  Text("Make sure your Instagram account is Public before ordering.")
                }
              },
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(
                  keyboardType = KeyboardType.Ascii,
                  imeAction = ImeAction.Done,
                ),
              keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = BrandMagenta,
                  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
              modifier = Modifier.fillMaxWidth().testTag("instagram_username_input"),
            )
          }
        }
      }

      // Step 2: Select Followers Package
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
          ) {
            StepNumberBadge(number = "2")
            Text(
              text = stringResource(R.string.label_select_package),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }

          if (packages.isEmpty()) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "No active packages available",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Admins can enable or add packages from the Admin Panel.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          } else {
            val rows = packages.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              rows.forEach { rowPackages ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  rowPackages.forEach { pkg ->
                    PackageSelectionCard(
                      pkg = pkg,
                      isSelected = selectedPackage?.id == pkg.id,
                      onClick = { onSelectPackage(pkg.id) },
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (rowPackages.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }
      }

      // Step 3: Order Summary, Total Payment & Place Order Button
      if (selectedPackage != null) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                StepNumberBadge(number = "3")
                Text(
                  text = "Order Summary",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }

              SummaryRow(
                label = "Target Account",
                value =
                  homeState.usernameInput.trim().removePrefix("@").let {
                    if (it.isEmpty()) "Enter @username above" else "@$it"
                  },
              )
              SummaryRow(
                label = "Selected Package",
                value = "${formatFollowersCount(selectedPackage.followersCount)} Followers",
              )
              SummaryRow(
                label = "Payment Method",
                value = "UPI (Manual Verification)",
              )

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(R.string.label_total_payment),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "₹${selectedPackage.priceInr}",
                  fontFamily = OutfitFontFamily,
                  style = MaterialTheme.typography.displaySmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = BrandMagenta,
                  modifier = Modifier.testTag("total_payment_text"),
                )
              }

              GradientButton(
                text =
                  if (homeState.isPlacingOrder) "Creating Order..."
                  else stringResource(R.string.btn_place_order),
                icon = Icons.Filled.RocketLaunch,
                enabled = !homeState.isPlacingOrder,
                onClick = {
                  focusManager.clearFocus()
                  onPlaceOrder()
                },
                modifier = Modifier.fillMaxWidth().testTag("place_order_button"),
              )
            }
          }
        }
      }

      // Legitimate Growth & Delivery Service Explanation + Legal Links
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                text = "Legitimate Growth & Delivery Notice",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text =
                "We use only legitimate promotional Instagram growth methods. " +
                  stringResource(R.string.delivery_disclaimer),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              TextButton(
                onClick = onOpenPrivacy,
                modifier = Modifier.testTag("home_privacy_link"),
              ) {
                Text("Privacy Policy")
              }
              TextButton(
                onClick = onOpenTerms,
                modifier = Modifier.testTag("home_terms_link"),
              ) {
                Text("Terms & Conditions")
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun HeroBannerCard(onQuickTrackOrders: () -> Unit) {
  Card(
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_banner),
        contentDescription = "Followers Booster gradient background",
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier = Modifier.matchParentSize().background(HeroDarkOverlayGradient),
      )

      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          color = Color.White.copy(alpha = 0.14f),
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = BrandAmber,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = stringResource(R.string.hero_badge),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
            )
          }
        }

        Text(
          text = stringResource(R.string.hero_title),
          fontFamily = OutfitFontFamily,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )

        Text(
          text = stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.85f),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = Color.White.copy(alpha = 0.12f),
            shape = RoundedCornerShape(12.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = Color(0xFF34D399),
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "No Login Needed",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }

          OutlinedButton(
            onClick = onQuickTrackOrders,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.testTag("hero_track_order_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Track Order ID",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StepNumberBadge(number: String) {
  Box(
    modifier = Modifier.size(26.dp).clip(CircleShape).background(PrimaryBrandGradient),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = number,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = Color.White,
    )
  }
}

@Composable
private fun SummaryRow(label: String, value: String) {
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
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

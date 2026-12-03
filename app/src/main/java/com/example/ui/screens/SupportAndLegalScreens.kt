package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.AppConstants
import com.example.ui.components.GradientButton
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.theme.WarmSunsetGradient
import com.example.ui.util.copyToClipboard
import com.example.ui.util.launchDialSupport
import com.example.ui.util.launchEmailSupport
import com.example.ui.util.launchWhatsAppSupport

@Composable
fun SupportScreen(
  onOpenPrivacyPolicy: () -> Unit,
  onOpenTerms: () -> Unit,
  onOpenAdminPanel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Contact Support Hero Card
      item {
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
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(46.dp).clip(CircleShape).background(PrimaryBrandGradient),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.SupportAgent,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(24.dp),
                )
              }
              Column {
                Text(
                  text = "Need Help With an Order?",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Reach our support team anytime with your Order ID.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            GradientButton(
              text = "${stringResource(R.string.btn_contact_support)} (WhatsApp)",
              icon = Icons.AutoMirrored.Filled.Chat,
              brush = WarmSunsetGradient,
              onClick = { launchWhatsAppSupport(context) },
              modifier = Modifier.fillMaxWidth().testTag("contact_support_whatsapp_button"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { launchDialSupport(context) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("contact_support_call_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Call,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Call")
              }

              OutlinedButton(
                onClick = { launchEmailSupport(context) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("contact_support_email_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Email,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Email")
              }
            }

            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.fillMaxWidth().clickable {
                  copyToClipboard(
                    context,
                    "Support Mobile",
                    AppConstants.PAYMENT_MOBILE_NUMBER,
                    "Support number ${AppConstants.PAYMENT_MOBILE_NUMBER} copied",
                  )
                },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "Official Support & Payment Number",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = AppConstants.PAYMENT_MOBILE_NUMBER,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = "Copy support number",
                  tint = BrandMagenta,
                )
              }
            }
          }
        }
      }

      // Growth Safety & FAQ Card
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
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = BrandMagenta,
              )
              Text(
                text = "Safe & Legitimate Growth Policy",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            FaqPoint(
              title = "No Password Required",
              body = "We never ask for your Instagram password or account login. Only your public @username is needed.",
            )
            FaqPoint(
              title = "Manual UPI Verification",
              body = "Orders are never marked as paid automatically. After paying ₹5–₹80 to 9006825709 and submitting your UPI Transaction ID, an admin manually verifies your payment.",
            )
            FaqPoint(
              title = "Service-Dependent Delivery",
              body = "Follower delivery speed and completion depend on the selected service package and your profile remaining public during the campaign.",
            )
          }
        }
      }

      // Legal & Admin Section
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            ActionMenuRow(
              icon = Icons.Filled.PrivacyTip,
              title = stringResource(R.string.title_privacy_policy),
              subtitle = "How we handle public usernames & order records",
              onClick = onOpenPrivacyPolicy,
              testTag = "support_privacy_row",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ActionMenuRow(
              icon = Icons.Filled.Description,
              title = stringResource(R.string.title_terms_conditions),
              subtitle = "Service delivery rules, UPI verification & refunds",
              onClick = onOpenTerms,
              testTag = "support_terms_row",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ActionMenuRow(
              icon = Icons.Filled.AdminPanelSettings,
              title = stringResource(R.string.title_admin_panel),
              subtitle = "Manage orders, verify UPI payments & edit packages",
              onClick = onOpenAdminPanel,
              testTag = "support_admin_row",
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun FaqPoint(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun ActionMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 18.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = BrandMagenta,
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentScreen(
  isPrivacyPolicy: Boolean,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val title =
    if (isPrivacyPolicy) stringResource(R.string.title_privacy_policy)
    else stringResource(R.string.title_terms_conditions)

  val sections =
    if (isPrivacyPolicy) {
      listOf(
        "1. Zero-Login & No Password Policy" to
          "Followers Booster does not require customer registration or login. We never ask for, collect, or store your Instagram password or private account credentials.",
        "2. Data We Process" to
          "We only store the public Instagram username you enter, your selected follower package, generated Order ID, and submitted UPI Transaction ID (UTR) so our team can verify payment and process your campaign.",
        "3. Payment Information" to
          "Payments are initiated externally via your preferred UPI application to ${AppConstants.PAYMENT_MOBILE_NUMBER}. We do not collect or store bank passwords, UPI PINs, or card numbers.",
        "4. Local Order History" to
          "Your order records are stored on your device so you can check order status using your unique Order ID at any time without creating an account.",
        "5. Contact & Data Requests" to
          "For support or order inquiries, contact our team at ${AppConstants.SUPPORT_EMAIL} or ${AppConstants.PAYMENT_MOBILE_NUMBER}.",
      )
    } else {
      listOf(
        "1. Legitimate Growth Methods Only" to
          "Followers Booster promotes public Instagram accounts exclusively through legitimate promotional and creator discovery methods. Accounts must remain set to Public during order processing.",
        "2. Service-Dependent Delivery" to
          "Follower delivery timelines and results depend on the selected service package (e.g., 200, 400, 1,000, or 5,000 followers). Estimated delivery windows are provided per package.",
        "3. Manual UPI Payment Verification" to
          "All UPI payments made to ${AppConstants.PAYMENT_MOBILE_NUMBER} require manual verification by an administrator. Orders are never marked as paid until your submitted UPI Transaction ID (UTR) is verified.",
        "4. Order Status Lifecycle" to
          "Every order progresses through Pending, Processing, and Completed stages. Submitting an invalid or mismatched UTR may result in payment rejection until a valid UTR is provided.",
        "5. Customer Responsibility" to
          "Ensure your Instagram @username is typed accurately and your profile is public before placing an order. Contact support with your Order ID if you need assistance.",
      )
    }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(title) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("legal_back_button")) {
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
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        sections.forEach { (heading, body) ->
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = heading,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = body,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }
}

package com.example.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.repository.AppConstants
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatFollowersCount(count: Int): String {
  return NumberFormat.getNumberInstance(Locale.US).format(count)
}

fun formatTimestamp(millis: Long): String {
  val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
  return sdf.format(Date(millis))
}

fun copyToClipboard(context: Context, label: String, text: String, toastMessage: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
  Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}

/**
 * Launches a UPI payment intent for the configured merchant number.
 * Returns true if a UPI app was found and opened, false otherwise.
 */
fun launchUpiPaymentIntent(
  context: Context,
  amountInr: Int,
  orderId: String,
): Boolean {
  val uri =
    Uri.Builder()
      .scheme("upi")
      .authority("pay")
      .appendQueryParameter("pa", AppConstants.UPI_MERCHANT_VPA)
      .appendQueryParameter("pn", "Followers Booster")
      .appendQueryParameter("tn", "Order $orderId")
      .appendQueryParameter("am", "$amountInr.00")
      .appendQueryParameter("cu", "INR")
      .build()

  val intent = Intent(Intent.ACTION_VIEW, uri)
  return try {
    val chooser = Intent.createChooser(intent, "Pay ₹$amountInr via UPI")
    context.startActivity(chooser)
    true
  } catch (_: Exception) {
    false
  }
}

fun launchDialSupport(context: Context) {
  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${AppConstants.PAYMENT_MOBILE_NUMBER}"))
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    copyToClipboard(
      context,
      "Support Number",
      AppConstants.PAYMENT_MOBILE_NUMBER,
      "Support number ${AppConstants.PAYMENT_MOBILE_NUMBER} copied",
    )
  }
}

fun launchWhatsAppSupport(context: Context, orderId: String? = null) {
  val message =
    if (!orderId.isNullOrBlank()) {
      "Hello Followers Booster Support, I need help with my Order ID: $orderId"
    } else {
      "Hello Followers Booster Support, I have a question about a follower package."
    }
  val encoded = Uri.encode(message)
  val uri = Uri.parse("https://wa.me/91${AppConstants.PAYMENT_MOBILE_NUMBER}?text=$encoded")
  val intent = Intent(Intent.ACTION_VIEW, uri)
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    launchDialSupport(context)
  }
}

fun launchEmailSupport(context: Context, orderId: String? = null) {
  val subject =
    if (!orderId.isNullOrBlank()) "Support Request - Order $orderId"
    else "Followers Booster Support"
  val intent =
    Intent(Intent.ACTION_SENDTO).apply {
      data = Uri.parse("mailto:${AppConstants.SUPPORT_EMAIL}")
      putExtra(Intent.EXTRA_SUBJECT, subject)
    }
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    copyToClipboard(
      context,
      "Support Email",
      AppConstants.SUPPORT_EMAIL,
      "Email ${AppConstants.SUPPORT_EMAIL} copied",
    )
  }
}

package com.example.data.model

enum class OrderStatus(val label: String) {
  PENDING("Pending"),
  PROCESSING("Processing"),
  COMPLETED("Completed"),
}

enum class PaymentStatus(val label: String) {
  UNPAID("Unpaid"),
  PENDING_VERIFICATION("Pending Verification"),
  VERIFIED("Verified & Paid"),
  REJECTED("Verification Rejected"),
}

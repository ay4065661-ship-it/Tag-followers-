package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Brand Signature Palette (Creator Violet -> Coral Rose -> Sunset Amber)
val BrandViolet = Color(0xFF7B2CBF)
val BrandMagenta = Color(0xFFE1306C)
val BrandCoral = Color(0xFFFF5E62)
val BrandAmber = Color(0xFFFF9966)
val DeepIndigo = Color(0xFF150D34)
val NightSurface = Color(0xFF0E091E)
val NightCard = Color(0xFF1A1333)
val NightCardElevated = Color(0xFF241B46)

// Light Surface Tokens
val LightBackground = Color(0xFFF9F7FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1ECF8)
val LightOutline = Color(0xFFE0D7EC)
val LightTextPrimary = Color(0xFF160F29)
val LightTextSecondary = Color(0xFF5D5375)

// Dark Surface Tokens
val DarkBackground = NightSurface
val DarkSurface = NightCard
val DarkSurfaceVariant = NightCardElevated
val DarkOutline = Color(0xFF352B59)
val DarkTextPrimary = Color(0xFFF6F3FF)
val DarkTextSecondary = Color(0xFFB8AED2)

// Semantic Status Colors
val StatusPendingBg = Color(0xFFFEF3C7)
val StatusPendingText = Color(0xFFB45309)
val StatusPendingBgDark = Color(0xFF3B2806)
val StatusPendingTextDark = Color(0xFFFBBF24)

val StatusProcessingBg = Color(0xFFDBEAFE)
val StatusProcessingText = Color(0xFF1D4ED8)
val StatusProcessingBgDark = Color(0xFF0F2647)
val StatusProcessingTextDark = Color(0xFF60A5FA)

val StatusSuccessBg = Color(0xFFD1FAE5)
val StatusSuccessText = Color(0xFF047857)
val StatusSuccessBgDark = Color(0xFF063525)
val StatusSuccessTextDark = Color(0xFF34D399)

val StatusErrorBg = Color(0xFFFEE2E2)
val StatusErrorText = Color(0xFFB91C1C)
val StatusErrorBgDark = Color(0xFF3F1013)
val StatusErrorTextDark = Color(0xFFF87171)

// Reusable Brand Gradient Brushes
val PrimaryBrandGradient =
  Brush.linearGradient(colors = listOf(BrandViolet, BrandMagenta, BrandCoral))

val WarmSunsetGradient =
  Brush.linearGradient(colors = listOf(BrandMagenta, BrandCoral, BrandAmber))

val HeroDarkOverlayGradient =
  Brush.horizontalGradient(
    colors = listOf(
      DeepIndigo.copy(alpha = 0.96f),
      DeepIndigo.copy(alpha = 0.85f),
      DeepIndigo.copy(alpha = 0.55f),
    )
  )

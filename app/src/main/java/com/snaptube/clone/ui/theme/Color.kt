package com.snaptube.clone.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────
//  "Aurora" premium palette
//  Deep midnight surfaces + violet → pink → cyan light accents
// ─────────────────────────────────────────────────────────────

// Brand accents
val BrandViolet = Color(0xFF8B6CFF)
val BrandVioletDeep = Color(0xFF6A4DFF)
val BrandVioletSoft = Color(0xFFC9BCFF)
val BrandPink = Color(0xFFFF5FA2)
val BrandCyan = Color(0xFF3DDCFF)
val BrandMint = Color(0xFF45E3B0)
val BrandAmber = Color(0xFFFFC24D)

// Legacy names kept so every existing screen picks up the new look automatically.
// (SnapYellow is now the primary brand accent – violet.)
val SnapYellow = BrandViolet
val SnapYellowDark = BrandVioletDeep
val SnapYellowLight = BrandVioletSoft

val SnapBlue = BrandCyan
val SnapRed = Color(0xFFFF5C7A)
val SnapGreen = BrandMint

// Dark surfaces (midnight ink)
val DarkBackground = Color(0xFF0A0A14)
val DarkSurface = Color(0xFF11111F)
val DarkCard = Color(0xFF1A1A2E)
val DarkBorder = Color(0xFF2B2B45)

// Light surfaces (soft lavender mist)
val LightBackground = Color(0xFFF5F4FF)
val LightSurface = Color(0xFFFFFFFF)
val LightCard = Color(0xFFFFFFFF)
val LightBorder = Color(0xFFE4E1F7)

val TextPrimaryDark = Color(0xFFF4F3FF)
val TextSecondaryDark = Color(0xFFA6A4C2)
val TextPrimaryLight = Color(0xFF14122B)
val TextSecondaryLight = Color(0xFF6B6888)

val AccentRed = SnapRed
val AccentGreen = SnapGreen
val AccentBlue = SnapBlue

// Signature gradients
val BrandGradient = Brush.linearGradient(listOf(BrandVioletDeep, BrandViolet, BrandPink))
val BrandGradientSoft = Brush.linearGradient(
    listOf(BrandViolet.copy(alpha = 0.22f), BrandPink.copy(alpha = 0.16f))
)
val CoolGradient = Brush.linearGradient(listOf(BrandViolet, BrandCyan))
val WarmGradient = Brush.linearGradient(listOf(BrandPink, BrandAmber))
val MintGradient = Brush.linearGradient(listOf(BrandCyan, BrandMint))

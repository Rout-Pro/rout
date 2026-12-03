package com.gyan.rout.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// --- Liquid glass palette (matches the approved Rout concept) ---
val Abyss = Color(0xFF05070D)
val AbyssDeep = Color(0xFF030409)
val GlassWhite = Color(0xFFFFFFFF)
val AuroraBlue = Color(0xFF38BDF8)
val AuroraCyan = Color(0xFF22D3EE)
val AuroraViolet = Color(0xFF8B5CF6)
val AuroraPink = Color(0xFFEC4899)
val AuroraTeal = Color(0xFF2DD4BF)
val AuroraGreen = Color(0xFF4ADE80)
val AuroraAmber = Color(0xFFFBBF24)
val TextPrimary = Color(0xFFF2F5FA)
val TextSecondary = Color(0xFF9AA7BD)
val TextMuted = Color(0xFF64748B)
val Danger = Color(0xFFF43F5E)

/** Frosted-glass fills: translucent white over the aurora background. */
val GlassFill = Color(0x14FFFFFF)          // ~8% white
val GlassFillStrong = Color(0x1FFFFFFF)    // ~12% white
val GlassFillUser = Color(0x33A78BFA)      // user bubble tint
val GlassBorder = Color(0x40FFFFFF)        // ~25% white edge
val GlassBorderBright = Color(0x66FFFFFF)  // ~40% white edge

/** Aurora blobs drifting behind the glass. */
val AuroraBlobs = listOf(
    AuroraViolet to 0.55f,
    AuroraCyan to 0.45f,
    AuroraPink to 0.50f,
    AuroraBlue to 0.40f
)

private val RoutColorScheme = darkColorScheme(
    primary = AuroraCyan,
    secondary = AuroraViolet,
    tertiary = AuroraPink,
    background = Abyss,
    surface = Color(0xFF0B1220),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF111A2E),
    onSurfaceVariant = TextSecondary,
    error = Danger
)

@Composable
fun RoutTheme(content: @Composable () -> Unit) {
    // Rout is dark-only by design (aurora liquid glass).
    MaterialTheme(
        colorScheme = RoutColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}

/** System font stack — clean, iOS-like. */
val RoutFontFamily: FontFamily = FontFamily.Default

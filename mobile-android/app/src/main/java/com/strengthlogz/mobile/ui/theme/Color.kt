package com.strengthlogz.mobile.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * GlassDesign token contract derived from StrengthLogz's Graphite-Iron Obsidian
 * & Ember Orange palette.
 */
object GlassTokens {
    // Base canvas triad (3 subtle luminance steps for liquid obsidian backdrop)
    val CanvasDeep: Color = Color(0xFF090A0D)
    val CanvasBase: Color = Color(0xFF0E0F12)
    val CanvasElevated: Color = Color(0xFF161920)

    // 4 ambient mesh orb hues harmonized from Ember Orange, Peach, Burnt Ember, and PR Gold
    val MeshOrb1: Color = Color(0xFFFF7A45)
    val MeshOrb2: Color = Color(0xFFFF9A6B)
    val MeshOrb3: Color = Color(0xFFE5581F)
    val MeshOrb4: Color = Color(0xFFFFD166)

    // Translucent frosted-glass surfaces & specular borders
    val GlassSurfaceFill: Color = Color(0xFF1A1D24)
    val GlassSurfaceElevated: Color = Color(0xFF232732)
    val GlassDockTop: Color = Color(0xFF181B22)
    val GlassDockBottom: Color = Color(0xFF101217)
    val GlassHighlightBorder: Color = Color(0xFFFFFFFF)
    val GlassSubtleBorder: Color = Color(0xFF2B303B)

    // Accent, CTA & ink hierarchy (>= 7:1 contrast for PrimaryInk & InkOnCta)
    val PrimaryAccent: Color = Color(0xFFFF7A45)
    val SecondaryAccent: Color = Color(0xFFFF9A6B)
    val CtaFill: Color = Color(0xFFFF7A45)
    val InkOnCta: Color = Color(0xFF160B05)
    val PrimaryInk: Color = Color(0xFFF2F3F5)
    val SecondaryInk: Color = Color(0xFFA7ACB8)
    val MutedInk: Color = Color(0xFF777D8A)

    // Harmonized semantic containers
    val PrimaryContainer: Color = Color(0xFF2B1912)
    val OnPrimaryContainer: Color = Color(0xFFFFA57E)
    val SecondaryContainer: Color = Color(0xFF1E222B)
    val OnSecondaryContainer: Color = Color(0xFFD5D9E2)
    val SuccessContainer: Color = Color(0xFF12281E)
    val OnSuccessContainer: Color = Color(0xFF7BE0AD)
    val WarningContainer: Color = Color(0xFF2B2212)
    val OnWarningContainer: Color = Color(0xFFFFD166)
    val Danger: Color = Color(0xFFE5484D)
    val DangerContainer: Color = Color(0xFF2B1417)
    val OnDangerContainer: Color = Color(0xFFFF8A8E)
}

// Graphite-Iron Dark Theme Palette (harmonized with GlassTokens)
val BgDark = GlassTokens.CanvasBase
val SurfaceDark = Color(0xFF14161B)
val SurfaceCard = GlassTokens.GlassSurfaceFill
val SurfaceCardElevated = GlassTokens.GlassSurfaceElevated
val SurfaceHighlight = Color(0xFF282D38)
val BorderDark = GlassTokens.GlassSubtleBorder
val BorderSubtle = Color(0xFF1F232C)

// Text Tokens
val TextPrimary = GlassTokens.PrimaryInk
val TextSecondary = GlassTokens.SecondaryInk
val TextMuted = GlassTokens.MutedInk

// Accent Colors
val AccentOrange = GlassTokens.PrimaryAccent
val AccentOrangeDark = Color(0xFFE5581F)
val AccentOrangeGlow = Color(0x29FF7A45)
val AccentPeach = GlassTokens.SecondaryAccent
val IncreaseGreen = Color(0xFF4CC38A)
val IncreaseGreenDark = Color(0xFF16A34A)
val IncreaseGreenGlow = Color(0x264CC38A)
val DecreaseRed = GlassTokens.Danger
val DecreaseRedGlow = Color(0x26E5484D)
val GoldPR = Color(0xFFFFD166)
val GoldPRGlow = Color(0x33FFD166)
val BlueAccent = Color(0xFF60A5FA)
val PurpleAccent = Color(0xFFA78BFA)

// Subtle Tonal Surfaces (compatibility tokens kept for callers)
val OrangeGradient = Brush.horizontalGradient(
    listOf(AccentOrange, AccentPeach)
)

val GoldGradient = Brush.horizontalGradient(
    listOf(GoldPR, Color(0xFFFFB74D))
)

val PrCardGradient = Brush.verticalGradient(
    listOf(
        GlassTokens.GlassSurfaceElevated.copy(alpha = 0.44f),
        GlassTokens.CanvasDeep.copy(alpha = 0.28f)
    )
)

val HeroHeaderGradient = Brush.verticalGradient(
    listOf(
        GlassTokens.GlassSurfaceElevated.copy(alpha = 0.40f),
        GlassTokens.CanvasDeep.copy(alpha = 0.24f)
    )
)

val CardSurfaceGradient = Brush.verticalGradient(
    listOf(
        GlassTokens.GlassSurfaceFill.copy(alpha = 0.38f),
        GlassTokens.CanvasDeep.copy(alpha = 0.22f)
    )
)

val StrengthDarkColorScheme = darkColorScheme(
    primary = GlassTokens.PrimaryAccent,
    onPrimary = GlassTokens.InkOnCta,
    primaryContainer = GlassTokens.PrimaryContainer,
    onPrimaryContainer = GlassTokens.OnPrimaryContainer,
    secondary = GlassTokens.SecondaryAccent,
    onSecondary = GlassTokens.InkOnCta,
    secondaryContainer = GlassTokens.SecondaryContainer,
    onSecondaryContainer = GlassTokens.OnSecondaryContainer,
    background = GlassTokens.CanvasBase,
    onBackground = GlassTokens.PrimaryInk,
    surface = SurfaceDark,
    onSurface = GlassTokens.PrimaryInk,
    surfaceVariant = SurfaceHighlight,
    onSurfaceVariant = GlassTokens.SecondaryInk,
    outline = GlassTokens.GlassSubtleBorder,
    outlineVariant = BorderSubtle,
    error = GlassTokens.Danger,
    onError = Color(0xFFFFFFFF),
    errorContainer = GlassTokens.DangerContainer,
    onErrorContainer = GlassTokens.OnDangerContainer
)

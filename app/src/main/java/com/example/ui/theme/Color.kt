package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light Palette — Warm Ivory Scholarly Surface + Emerald Teal + Royal Indigo + Saffron Gold
val EmeraldPrimaryLight = Color(0xFF0B7A6E)
val OnEmeraldPrimaryLight = Color(0xFFFFFFFF)
val EmeraldContainerLight = Color(0xFFCCFBF1)
val OnEmeraldContainerLight = Color(0xFF042F2E)

val IndigoSecondaryLight = Color(0xFF282568)
val OnIndigoSecondaryLight = Color(0xFFFFFFFF)
val IndigoContainerLight = Color(0xFFE0E7FF)
val OnIndigoContainerLight = Color(0xFF1E1B4B)

val SaffronTertiaryLight = Color(0xFFD97706)
val OnSaffronTertiaryLight = Color(0xFFFFFFFF)
val SaffronContainerLight = Color(0xFFFEF3C7)
val OnSaffronContainerLight = Color(0xFF451A03)

val IvoryBackgroundLight = Color(0xFFFBF9F4)
val OnIvoryBackgroundLight = Color(0xFF141B22)
val CardSurfaceLight = Color(0xFFFFFFFF)
val OnCardSurfaceLight = Color(0xFF141B22)
val WarmSurfaceVariantLight = Color(0xFFF1EDE4)
val OnWarmSurfaceVariantLight = Color(0xFF4B5563)
val OutlineLight = Color(0xFFD6CFC2)
val OutlineVariantLight = Color(0xFFE9E3D7)

val ErrorLight = Color(0xFFDC2626)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFEE2E2)
val OnErrorContainerLight = Color(0xFF7F1D1D)

// Dark Palette — Deep Obsidian Slate + Luminous Mint Teal + Soft Lavender Indigo + Warm Amber
val EmeraldPrimaryDark = Color(0xFF4FD1C5)
val OnEmeraldPrimaryDark = Color(0xFF003731)
val EmeraldContainerDark = Color(0xFF0F4C46)
val OnEmeraldContainerDark = Color(0xFFA7F3D0)

val IndigoSecondaryDark = Color(0xFFB8B5FF)
val OnIndigoSecondaryDark = Color(0xFF1C1954)
val IndigoContainerDark = Color(0xFF2B2870)
val OnIndigoContainerDark = Color(0xFFE0E7FF)

val SaffronTertiaryDark = Color(0xFFFBBF24)
val OnSaffronTertiaryDark = Color(0xFF451A03)
val SaffronContainerDark = Color(0xFF59380C)
val OnSaffronContainerDark = Color(0xFFFEF3C7)

val SlateBackgroundDark = Color(0xFF0E141B)
val OnSlateBackgroundDark = Color(0xFFF3F4F6)
val CardSurfaceDark = Color(0xFF17202A)
val OnCardSurfaceDark = Color(0xFFF3F4F6)
val SlateSurfaceVariantDark = Color(0xFF212D3B)
val OnSlateSurfaceVariantDark = Color(0xFFB6C2CF)
val OutlineDark = Color(0xFF334155)
val OutlineVariantDark = Color(0xFF263241)

val ErrorDark = Color(0xFFFCA5A5)
val OnErrorDark = Color(0xFF7F1D1D)
val ErrorContainerDark = Color(0xFF5C1919)
val OnErrorContainerDark = Color(0xFFFEE2E2)

@Immutable
data class LanguitoExtendedColors(
    val streakFlame: Color,
    val streakContainer: Color,
    val diamondCyan: Color,
    val diamondContainer: Color,
    val xpGold: Color,
    val vipPurple: Color,
    val vipContainer: Color,
    val successEmerald: Color,
    val successContainer: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
)

val LightExtendedColors = LanguitoExtendedColors(
    streakFlame = Color(0xFFEA580C),
    streakContainer = Color(0xFFFFEDD5),
    diamondCyan = Color(0xFF0284C7),
    diamondContainer = Color(0xFFE0F2FE),
    xpGold = Color(0xFFD97706),
    vipPurple = Color(0xFF6D28D9),
    vipContainer = Color(0xFFEDE9FE),
    successEmerald = Color(0xFF059669),
    successContainer = Color(0xFFD1FAE5),
    heroGradientStart = Color(0xFF1E1B4B),
    heroGradientEnd = Color(0xFF0B7A6E),
)

val DarkExtendedColors = LanguitoExtendedColors(
    streakFlame = Color(0xFFFB923C),
    streakContainer = Color(0xFF4A2511),
    diamondCyan = Color(0xFF38BDF8),
    diamondContainer = Color(0xFF0C354D),
    xpGold = Color(0xFFFBBF24),
    vipPurple = Color(0xFFA78BFA),
    vipContainer = Color(0xFF2E1E59),
    successEmerald = Color(0xFF34D399),
    successContainer = Color(0xFF064E3B),
    heroGradientStart = Color(0xFF151238),
    heroGradientEnd = Color(0xFF094E47),
)

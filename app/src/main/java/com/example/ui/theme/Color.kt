package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Fresh Aurora — Light, Vibrant & Trustworthy Palette
val AuroraBgTop = Color(0xFFF4F7FC)
val AuroraBgBottom = Color(0xFFEEF6F4)
val AuroraSurfaceWhite = Color(0xFFFFFFFF)
val AuroraSurfaceSoft = Color(0xFFF8FAFC)
val AuroraSurfaceTint = Color(0xFFF1F5F9)
val AuroraBorder = Color(0xFFE2E8F0)
val AuroraBorderStrong = Color(0xFFCBD5E1)

val AuroraTextPrimary = Color(0xFF1E293B)   // Deep Slate (no harsh pure black)
val AuroraTextSecondary = Color(0xFF64748B) // Cool Slate subtitle

// Primary Brand Accent — Royal Indigo -> Electric Blue
val AuroraIndigo = Color(0xFF4F46E5)
val AuroraElectricBlue = Color(0xFF3B82F6)
val AuroraIndigoSoft = Color(0xFFEEF2FF)
val AuroraIndigoContainer = Color(0xFFE0E7FF)
val AuroraOnIndigoContainer = Color(0xFF312E81)

// Success / Vote Button — Fresh Emerald -> Mint / Teal
val AuroraEmerald = Color(0xFF10B981)
val AuroraEmeraldDeep = Color(0xFF059669)
val AuroraTeal = Color(0xFF0D9488)
val AuroraTealDeep = Color(0xFF0F766E)
val AuroraMintGlow = Color(0xFF6EE7B7)
val AuroraEmeraldSoft = Color(0xFFECFDF5)
val AuroraEmeraldContainer = Color(0xFFD1FAE5)
val AuroraOnEmeraldContainer = Color(0xFF065F46)

// Playful Secondary Accents
val AuroraCoral = Color(0xFFFF6B6B)
val AuroraSunsetOrange = Color(0xFFF97316)
val AuroraCoralSoft = Color(0xFFFFF1F2)

val AuroraAmber = Color(0xFFF59E0B)
val AuroraAmberDeep = Color(0xFFD97706)
val AuroraAmberSoft = Color(0xFFFFFBEB)
val AuroraAmberContainer = Color(0xFFFEF3C7)
val AuroraOnAmberContainer = Color(0xFF78350F)

val AuroraViolet = Color(0xFF8B5CF6)
val AuroraVioletDeep = Color(0xFF7C3AED)
val AuroraVioletSoft = Color(0xFFF5F3FF)

val AuroraAqua = Color(0xFF06B6D4)
val AuroraAquaDeep = Color(0xFF0891B2)
val AuroraAquaSoft = Color(0xFFECFEFF)

val AuroraError = Color(0xFFE11D48)
val AuroraErrorContainer = Color(0xFFFFE4E6)
val AuroraOnErrorContainer = Color(0xFF881337)

val NotaSlate = Color(0xFF64748B)
val NotaSlateLight = Color(0xFFF1F5F9)

// Optional Soft Twilight Dark Mode (kept airy & readable, never harsh black)
val TwilightBgTop = Color(0xFF162033)
val TwilightBgBottom = Color(0xFF13252A)
val TwilightSurface = Color(0xFF1E293B)
val TwilightSurfaceLow = Color(0xFF172133)
val TwilightSurfaceHigh = Color(0xFF283548)
val TwilightBorder = Color(0xFF334155)
val TwilightBorderStrong = Color(0xFF475569)
val TwilightTextPrimary = Color(0xFFF8FAFC)
val TwilightTextSecondary = Color(0xFFCBD5E1)
val TwilightPrimary = Color(0xFF818CF8)
val TwilightEmerald = Color(0xFF34D399)
val TwilightAmberContainer = Color(0xFF452A08)
val TwilightOnAmberContainer = Color(0xFFFDE68A)
val TwilightErrorContainer = Color(0xFF4C1D24)
val TwilightOnErrorContainer = Color(0xFFFECDD3)

// Candidate badge preset palette (Vibrant Aurora Accents)
val CandidateBadgeColors = listOf(
    0xFF4F46E5, // Royal Indigo
    0xFF10B981, // Fresh Emerald
    0xFFFF6B6B, // Coral
    0xFFF59E0B, // Sunny Amber
    0xFF8B5CF6, // Soft Violet
    0xFF06B6D4, // Aqua Teal
    0xFFF97316, // Sunset Orange
    0xFF3B82F6, // Electric Blue
    0xFFEC4899, // Rose Pink
    0xFF64748B, // Cool Slate
)

data class AuroraAccentPair(
    val start: Color,
    val end: Color,
    val pastelBg: Color,
)

val AuroraAccentCycle: List<AuroraAccentPair> = listOf(
    AuroraAccentPair(AuroraIndigo, AuroraElectricBlue, AuroraIndigoSoft),
    AuroraAccentPair(AuroraEmerald, AuroraEmeraldDeep, AuroraEmeraldSoft),
    AuroraAccentPair(AuroraCoral, AuroraSunsetOrange, AuroraCoralSoft),
    AuroraAccentPair(AuroraAmber, AuroraAmberDeep, AuroraAmberSoft),
    AuroraAccentPair(AuroraViolet, AuroraVioletDeep, AuroraVioletSoft),
    AuroraAccentPair(AuroraAqua, AuroraAquaDeep, AuroraAquaSoft),
)

fun auroraAccentForColor(colorHex: Long, fallbackIndex: Int = 0): AuroraAccentPair {
    return when (colorHex) {
        0xFF4F46E5, 0xFF2563EB, 0xFF3B82F6 -> AuroraAccentCycle[0]
        0xFF10B981, 0xFF059669 -> AuroraAccentCycle[1]
        0xFFFF6B6B, 0xFFF97316, 0xFFDC2626 -> AuroraAccentCycle[2]
        0xFFF59E0B, 0xFFD97706 -> AuroraAccentCycle[3]
        0xFF8B5CF6, 0xFF7C3AED, 0xFFEC4899, 0xFFDB2777 -> AuroraAccentCycle[4]
        0xFF06B6D4, 0xFF0891B2 -> AuroraAccentCycle[5]
        0xFF64748B, 0xFF475569, 0xFF334155 -> AuroraAccentPair(NotaSlate, Color(0xFF475569), NotaSlateLight)
        else -> AuroraAccentCycle[fallbackIndex.mod(AuroraAccentCycle.size)]
    }
}

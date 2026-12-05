package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Shared status colors with strong contrast in both Light and Dark modes
val EmeraldSuccess = Color(0xFF1F9D55)
val AmberWarning = Color(0xFFD97706)
val CrimsonError = Color(0xFFDC2626)

// Default accents
val GoldPrimary = Color(0xFFD4AF37)
val GoldLight = Color(0xFFF3E2A9)
val GoldDeep = Color(0xFF9C7A19)

data class NdaoThemeSpec(
    val id: Int,
    val name: String,
    val swatchColor: Color,
    val headerContainer: Color,
    val onHeaderContainer: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkBackground: Color,
    val darkSurface: Color,
    val darkSurfaceVariant: Color,
    val darkOnBackground: Color,
    val darkOnSurfaceVariant: Color,
    val darkOutline: Color,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightSurfaceVariant: Color,
    val lightOnBackground: Color,
    val lightOnSurfaceVariant: Color,
    val lightOutline: Color
)

val NdaoThemes: List<NdaoThemeSpec> = listOf(
    NdaoThemeSpec(
        id = 0, name = "Émeraude NDAO'AUTO", swatchColor = Color(0xFF00A884),
        headerContainer = Color(0xFF082B36), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFF10C49E), darkOnPrimary = Color(0xFF03211A),
        darkPrimaryContainer = Color(0xFF0C3B34), darkOnPrimaryContainer = Color(0xFFC8F7EC),
        darkBackground = Color(0xFF05181F), darkSurface = Color(0xFF0B2732),
        darkSurfaceVariant = Color(0xFF123644), darkOnBackground = Color(0xFFF4F9FA),
        darkOnSurfaceVariant = Color(0xFFB3CBD2), darkOutline = Color(0xFF234D5C),
        lightPrimary = Color(0xFF009B7D), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFD7F5EE), lightOnPrimaryContainer = Color(0xFF052E26),
        lightBackground = Color(0xFFF3F6F8), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFEAF0F3), lightOnBackground = Color(0xFF0B222A),
        lightOnSurfaceVariant = Color(0xFF4A626D), lightOutline = Color(0xFFD0DCE2)
    ),
    NdaoThemeSpec(
        id = 1, name = "Platine & Acier", swatchColor = Color(0xFF94A3B8),
        headerContainer = Color(0xFF16202F), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFFCBD5E1), darkOnPrimary = Color(0xFF0F172A),
        darkPrimaryContainer = Color(0xFF263142), darkOnPrimaryContainer = Color(0xFFF1F5F9),
        darkBackground = Color(0xFF0B0F17), darkSurface = Color(0xFF131924),
        darkSurfaceVariant = Color(0xFF1C2433), darkOnBackground = Color(0xFFF8FAFC),
        darkOnSurfaceVariant = Color(0xFFBCC7D6), darkOutline = Color(0xFF364257),
        lightPrimary = Color(0xFF334155), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFE2E8F0), lightOnPrimaryContainer = Color(0xFF0F172A),
        lightBackground = Color(0xFFF8FAFC), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFEBF0F6), lightOnBackground = Color(0xFF0F172A),
        lightOnSurfaceVariant = Color(0xFF475569), lightOutline = Color(0xFFCBD5E1)
    ),
    NdaoThemeSpec(
        id = 2, name = "Émeraude Impériale", swatchColor = Color(0xFF10B981),
        headerContainer = Color(0xFF0A291E), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFF34D399), darkOnPrimary = Color(0xFF052E16),
        darkPrimaryContainer = Color(0xFF0D3B2A), darkOnPrimaryContainer = Color(0xFFD1FAE5),
        darkBackground = Color(0xFF07110D), darkSurface = Color(0xFF0F1E17),
        darkSurfaceVariant = Color(0xFF172B22), darkOnBackground = Color(0xFFF2FBF7),
        darkOnSurfaceVariant = Color(0xFFB4D3C4), darkOutline = Color(0xFF2B4B3C),
        lightPrimary = Color(0xFF047857), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFD1FAE5), lightOnPrimaryContainer = Color(0xFF022C22),
        lightBackground = Color(0xFFF4FBF7), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE5F4EC), lightOnBackground = Color(0xFF0A1F16),
        lightOnSurfaceVariant = Color(0xFF365446), lightOutline = Color(0xFFB7D8C7)
    ),
    NdaoThemeSpec(
        id = 3, name = "Saphir Royal", swatchColor = Color(0xFF3B82F6),
        headerContainer = Color(0xFF0D1F42), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFF60A5FA), darkOnPrimary = Color(0xFF091B3A),
        darkPrimaryContainer = Color(0xFF172E59), darkOnPrimaryContainer = Color(0xFFDBEAFE),
        darkBackground = Color(0xFF070C18), darkSurface = Color(0xFF101829),
        darkSurfaceVariant = Color(0xFF18243B), darkOnBackground = Color(0xFFF5F8FF),
        darkOnSurfaceVariant = Color(0xFFB6C5E3), darkOutline = Color(0xFF2D4066),
        lightPrimary = Color(0xFF1D4ED8), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDBEAFE), lightOnPrimaryContainer = Color(0xFF1E3A8A),
        lightBackground = Color(0xFFF5F8FF), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE7EFFD), lightOnBackground = Color(0xFF0E172B),
        lightOnSurfaceVariant = Color(0xFF3B4B6B), lightOutline = Color(0xFFBFD0F0)
    ),
    NdaoThemeSpec(
        id = 4, name = "Rubis Sport", swatchColor = Color(0xFFEF4444),
        headerContainer = Color(0xFF2D0E12), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFFF87171), darkOnPrimary = Color(0xFF2B0707),
        darkPrimaryContainer = Color(0xFF4C1414), darkOnPrimaryContainer = Color(0xFFFEE2E2),
        darkBackground = Color(0xFF11090A), darkSurface = Color(0xFF1D1113),
        darkSurfaceVariant = Color(0xFF29181B), darkOnBackground = Color(0xFFFFF6F6),
        darkOnSurfaceVariant = Color(0xFFD9B8BC), darkOutline = Color(0xFF4E2D32),
        lightPrimary = Color(0xFFB91C1C), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFEE2E2), lightOnPrimaryContainer = Color(0xFF450A0A),
        lightBackground = Color(0xFFFFF8F8), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFFBEBEB), lightOnBackground = Color(0xFF1F0D0E),
        lightOnSurfaceVariant = Color(0xFF5C3A3D), lightOutline = Color(0xFFE4C0C3)
    ),
    NdaoThemeSpec(
        id = 5, name = "Cuivre & Bronze", swatchColor = Color(0xFFD97706),
        headerContainer = Color(0xFF26190B), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFFF59E0B), darkOnPrimary = Color(0xFF241400),
        darkPrimaryContainer = Color(0xFF452707), darkOnPrimaryContainer = Color(0xFFFEF3C7),
        darkBackground = Color(0xFF100C08), darkSurface = Color(0xFF1B150E),
        darkSurfaceVariant = Color(0xFF271F15), darkOnBackground = Color(0xFFFFF9F2),
        darkOnSurfaceVariant = Color(0xFFD6C5B0), darkOutline = Color(0xFF4A3A28),
        lightPrimary = Color(0xFFB45309), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFEF3C7), lightOnPrimaryContainer = Color(0xFF451A03),
        lightBackground = Color(0xFFFFFAF4), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF7EFE4), lightOnBackground = Color(0xFF1F160C),
        lightOnSurfaceVariant = Color(0xFF574431), lightOutline = Color(0xFFE0CEB8)
    ),
    NdaoThemeSpec(
        id = 6, name = "Ivoire & Ébène", swatchColor = Color(0xFFE5E7EB),
        headerContainer = Color(0xFF121214), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFFFFFFFF), darkOnPrimary = Color(0xFF000000),
        darkPrimaryContainer = Color(0xFF2B2B2E), darkOnPrimaryContainer = Color(0xFFFFFFFF),
        darkBackground = Color(0xFF050505), darkSurface = Color(0xFF121212),
        darkSurfaceVariant = Color(0xFF1E1E1E), darkOnBackground = Color(0xFFFFFFFF),
        darkOnSurfaceVariant = Color(0xFFCCCCCC), darkOutline = Color(0xFF404040),
        lightPrimary = Color(0xFF111111), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFE5E5E5), lightOnPrimaryContainer = Color(0xFF111111),
        lightBackground = Color(0xFFFFFFFF), lightSurface = Color(0xFFFAFAFA),
        lightSurfaceVariant = Color(0xFFEFEFEF), lightOnBackground = Color(0xFF0A0A0A),
        lightOnSurfaceVariant = Color(0xFF444444), lightOutline = Color(0xFFC8C8C8)
    ),
    NdaoThemeSpec(
        id = 7, name = "Cobalt GT", swatchColor = Color(0xFF0284C7),
        headerContainer = Color(0xFF092233), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFF38BDF8), darkOnPrimary = Color(0xFF052132),
        darkPrimaryContainer = Color(0xFF0F3852), darkOnPrimaryContainer = Color(0xFFE0F2FE),
        darkBackground = Color(0xFF060E14), darkSurface = Color(0xFF0F1B24),
        darkSurfaceVariant = Color(0xFF172734), darkOnBackground = Color(0xFFF2FAFF),
        darkOnSurfaceVariant = Color(0xFFB5CCDC), darkOutline = Color(0xFF2C4659),
        lightPrimary = Color(0xFF0369A1), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFE0F2FE), lightOnPrimaryContainer = Color(0xFF0C4A6E),
        lightBackground = Color(0xFFF3FAFF), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE4F2FB), lightOnBackground = Color(0xFF0A1D29),
        lightOnSurfaceVariant = Color(0xFF355061), lightOutline = Color(0xFFB6D4E7)
    ),
    NdaoThemeSpec(
        id = 8, name = "Améthyste Prestige", swatchColor = Color(0xFFA855F7),
        headerContainer = Color(0xFF1E1133), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFFC084FC), darkOnPrimary = Color(0xFF230A3B),
        darkPrimaryContainer = Color(0xFF3B1B5E), darkOnPrimaryContainer = Color(0xFFF3E8FF),
        darkBackground = Color(0xFF0C0812), darkSurface = Color(0xFF161020),
        darkSurfaceVariant = Color(0xFF211830), darkOnBackground = Color(0xFFFAF5FF),
        darkOnSurfaceVariant = Color(0xFFCBBBD9), darkOutline = Color(0xFF42315C),
        lightPrimary = Color(0xFF7E22CE), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF3E8FF), lightOnPrimaryContainer = Color(0xFF3B0764),
        lightBackground = Color(0xFFFAF5FF), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF0E6FA), lightOnBackground = Color(0xFF1D0E2B),
        lightOnSurfaceVariant = Color(0xFF4E3763), lightOutline = Color(0xFFD5BEEB)
    ),
    NdaoThemeSpec(
        id = 9, name = "Sable du Sahara", swatchColor = Color(0xFFC27849),
        headerContainer = Color(0xFF291A10), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFFE6A173), darkOnPrimary = Color(0xFF2B1304),
        darkPrimaryContainer = Color(0xFF4A2812), darkOnPrimaryContainer = Color(0xFFFFE8D6),
        darkBackground = Color(0xFF110D0A), darkSurface = Color(0xFF1D1611),
        darkSurfaceVariant = Color(0xFF2A2019), darkOnBackground = Color(0xFFFFF8F2),
        darkOnSurfaceVariant = Color(0xFFD8C4B6), darkOutline = Color(0xFF4D3B2F),
        lightPrimary = Color(0xFF9A4E1F), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFE4D1), lightOnPrimaryContainer = Color(0xFF3D1A05),
        lightBackground = Color(0xFFFCF7F2), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF4E9DF), lightOnBackground = Color(0xFF21150E),
        lightOnSurfaceVariant = Color(0xFF594233), lightOutline = Color(0xFFDEC8B8)
    ),
    NdaoThemeSpec(
        id = 10, name = "Obsidienne & Or", swatchColor = Color(0xFFD4AF37),
        headerContainer = Color(0xFF111116), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFFE0BC46), darkOnPrimary = Color(0xFF101012),
        darkPrimaryContainer = Color(0xFF332808), darkOnPrimaryContainer = Color(0xFFFFEBA8),
        darkBackground = Color(0xFF0A0A0D), darkSurface = Color(0xFF141418),
        darkSurfaceVariant = Color(0xFF1D1D24), darkOnBackground = Color(0xFFF9F8F5),
        darkOnSurfaceVariant = Color(0xFFC4C4CE), darkOutline = Color(0xFF3A3A46),
        lightPrimary = Color(0xFF8C6A08), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF7E7B4), lightOnPrimaryContainer = Color(0xFF231900),
        lightBackground = Color(0xFFFAF8F3), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF0ECE1), lightOnBackground = Color(0xFF111116),
        lightOnSurfaceVariant = Color(0xFF474752), lightOutline = Color(0xFFCBC3AF)
    ),
    NdaoThemeSpec(
        id = 11, name = "Nuit Polaire", swatchColor = Color(0xFF6366F1),
        headerContainer = Color(0xFF141738), onHeaderContainer = Color(0xFFFFFFFF),
        darkPrimary = Color(0xFF818CF8), darkOnPrimary = Color(0xFF0E1038),
        darkPrimaryContainer = Color(0xFF222661), darkOnPrimaryContainer = Color(0xFFE0E7FF),
        darkBackground = Color(0xFF080914), darkSurface = Color(0xFF111326),
        darkSurfaceVariant = Color(0xFF1A1D38), darkOnBackground = Color(0xFFF5F7FF),
        darkOnSurfaceVariant = Color(0xFFBCC0DE), darkOutline = Color(0xFF333863),
        lightPrimary = Color(0xFF4338CA), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFE0E7FF), lightOnPrimaryContainer = Color(0xFF1E1B4B),
        lightBackground = Color(0xFFF6F7FF), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE9ECFC), lightOnBackground = Color(0xFF10122B),
        lightOnSurfaceVariant = Color(0xFF3E426B), lightOutline = Color(0xFFC2C7EB)
    )
)

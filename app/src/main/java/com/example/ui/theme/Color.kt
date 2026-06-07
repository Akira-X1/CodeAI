package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CodeAiColors(
    val cyberLime: Color,
    val cyberLimeDim: Color,
    val onCyberLime: Color,
    val onCyberLimeContainer: Color,
    val backgroundObsidian: Color,
    val surfaceObsidian: Color,
    val deepBlack: Color,
    val surfaceContainerLow: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurfaceWhite: Color,
    val onSurfaceMuted: Color,
    val electricBlue: Color,
    val electricBlueContainer: Color,
    val onElectricBlue: Color,
    val securityGreen: Color,
    val warningAmber: Color,
    val errorRed: Color,
    val glassBorder: Color,
    val isDark: Boolean
)

val DarkCodeAiColors = CodeAiColors(
    cyberLime = Color(0xFFC3F400),
    cyberLimeDim = Color(0xFFABD600),
    onCyberLime = Color(0xFF283500),
    onCyberLimeContainer = Color(0xFF556D00),
    backgroundObsidian = Color(0xFF131313),
    surfaceObsidian = Color(0xFF131313),
    deepBlack = Color(0xFF050505),
    surfaceContainerLow = Color(0xFF1C1B1B),
    surfaceContainerLowest = Color(0xFF0E0E0E),
    surfaceContainer = Color(0xFF201F1F),
    surfaceContainerHigh = Color(0xFF2A2A2A),
    surfaceContainerHighest = Color(0xFF353534),
    onSurfaceWhite = Color(0xFFE5E2E1),
    onSurfaceMuted = Color(0xFFC4C9AC),
    electricBlue = Color(0xFF4B8EFF),
    electricBlueContainer = Color(0xFFADC6FF),
    onElectricBlue = Color(0xFF002E69),
    securityGreen = Color(0xFF00FF41),
    warningAmber = Color(0xFFFFB800),
    errorRed = Color(0xFFFF3B30),
    glassBorder = Color(0x1AFFFFFF),
    isDark = true
)

val LightCodeAiColors = CodeAiColors(
    cyberLime = Color(0xFF4C6A00),
    cyberLimeDim = Color(0xFF3B5200),
    onCyberLime = Color(0xFFFFFFFF),
    onCyberLimeContainer = Color(0xFF202F00),
    backgroundObsidian = Color(0xFFF7F9FC),
    surfaceObsidian = Color(0xFFFFFFFF),
    deepBlack = Color(0xFFFAFAFA),
    surfaceContainerLow = Color(0xFFEDF1F5),
    surfaceContainerLowest = Color(0xFFE2E6EA),
    surfaceContainer = Color(0xFFF8F9FA),
    surfaceContainerHigh = Color(0xFFDEE2E6),
    surfaceContainerHighest = Color(0xFFCED4DA),
    onSurfaceWhite = Color(0xFF1A1D20),
    onSurfaceMuted = Color(0xFF5A626A),
    electricBlue = Color(0xFF0056B3),
    electricBlueContainer = Color(0xFFD6E4FF),
    onElectricBlue = Color(0xFFFFFFFF),
    securityGreen = Color(0xFF0A7F26),
    warningAmber = Color(0xFFD48200),
    errorRed = Color(0xFFD32F2F),
    glassBorder = Color(0x1D000000),
    isDark = false
)

val LocalCodeAiColors = staticCompositionLocalOf { DarkCodeAiColors }

// Theme property lookup helpers
val CyberLime: Color @Composable get() = LocalCodeAiColors.current.cyberLime
val CyberLimeDim: Color @Composable get() = LocalCodeAiColors.current.cyberLimeDim
val OnCyberLime: Color @Composable get() = LocalCodeAiColors.current.onCyberLime
val OnCyberLimeContainer: Color @Composable get() = LocalCodeAiColors.current.onCyberLimeContainer
val BackgroundObsidian: Color @Composable get() = LocalCodeAiColors.current.backgroundObsidian
val SurfaceObsidian: Color @Composable get() = LocalCodeAiColors.current.surfaceObsidian
val DeepBlack: Color @Composable get() = LocalCodeAiColors.current.deepBlack
val SurfaceContainerLow: Color @Composable get() = LocalCodeAiColors.current.surfaceContainerLow
val SurfaceContainerLowest: Color @Composable get() = LocalCodeAiColors.current.surfaceContainerLowest
val SurfaceContainer: Color @Composable get() = LocalCodeAiColors.current.surfaceContainer
val SurfaceContainerHigh: Color @Composable get() = LocalCodeAiColors.current.surfaceContainerHigh
val SurfaceContainerHighest: Color @Composable get() = LocalCodeAiColors.current.surfaceContainerHighest
val OnSurfaceWhite: Color @Composable get() = LocalCodeAiColors.current.onSurfaceWhite
val OnSurfaceMuted: Color @Composable get() = LocalCodeAiColors.current.onSurfaceMuted
val ElectricBlue: Color @Composable get() = LocalCodeAiColors.current.electricBlue
val ElectricBlueContainer: Color @Composable get() = LocalCodeAiColors.current.electricBlueContainer
val OnElectricBlue: Color @Composable get() = LocalCodeAiColors.current.onElectricBlue
val SecurityGreen: Color @Composable get() = LocalCodeAiColors.current.securityGreen
val WarningAmber: Color @Composable get() = LocalCodeAiColors.current.warningAmber
val ErrorRed: Color @Composable get() = LocalCodeAiColors.current.errorRed
val GlassBorder: Color @Composable get() = LocalCodeAiColors.current.glassBorder

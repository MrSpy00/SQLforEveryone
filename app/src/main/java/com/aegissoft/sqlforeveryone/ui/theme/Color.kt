package com.aegissoft.sqlforeveryone.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Precision Matte Carbon Modern IDE Palette
val CarbonBg = Color(0xFF090B0F)
val CarbonSurface = Color(0xFF11151C)
val CarbonSurfaceHigh = Color(0xFF171D27)
val CarbonSurfaceHighest = Color(0xFF1F2734)
val CarbonBorder = Color(0xFF222A37)
val CarbonBorderStrong = Color(0xFF333E52)

val AmberPrimary = Color(0xFFF59E0B)
val AmberBright = Color(0xFFFBBF24)
val AmberContainerDark = Color(0xFF2B1F09)
val OnAmberDark = Color(0xFF140D02)

val SkyAccent = Color(0xFF38BDF8)
val SkyContainerDark = Color(0xFF0B2233)
val EmeraldSuccess = Color(0xFF34D399)
val EmeraldContainerDark = Color(0xFF09261D)
val CoralError = Color(0xFFFB7185)
val CoralContainerDark = Color(0xFF330F18)

val SlateTextPrimary = Color(0xFFF1F5F9)
val SlateTextSecondary = Color(0xFF94A3B8)
val SlateTextMuted = Color(0xFF64748B)

// Light Studio Counterpart Palette
val StoneBg = Color(0xFFF6F4EE)
val StoneSurface = Color(0xFFFFFFFF)
val StoneSurfaceHigh = Color(0xFFEEEAE1)
val StoneSurfaceHighest = Color(0xFFE4DDD0)
val StoneBorder = Color(0xFFDDD6C9)
val StoneBorderStrong = Color(0xFFC5BCAE)

val AmberPrimaryLight = Color(0xFFB45309)
val AmberContainerLight = Color(0xFFFEF3C7)
val SkyAccentLight = Color(0xFF0284C7)
val SkyContainerLight = Color(0xFFE0F2FE)
val EmeraldSuccessLight = Color(0xFF059669)
val EmeraldContainerLight = Color(0xFFD1FAE5)
val CoralErrorLight = Color(0xFFDC2626)
val CoralContainerLight = Color(0xFFFEE2E2)

val InkTextPrimary = Color(0xFF111827)
val InkTextSecondary = Color(0xFF4B5563)
val InkTextMuted = Color(0xFF6B7280)

@Immutable
data class SqlStudioColors(
    val codeBackground: Color,
    val codeGutterBg: Color,
    val codeLineNumber: Color,
    val syntaxKeyword: Color,
    val syntaxFunction: Color,
    val syntaxString: Color,
    val syntaxNumber: Color,
    val syntaxComment: Color,
    val syntaxDefault: Color,
    val success: Color,
    val successContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val hairlineBorder: Color,
    val strongBorder: Color,
    val specularTop: Color,
    val dotGrid: Color,
    val floatingDockBg: Color,
    val floatingDockBorder: Color,
    val floatingDockPill: Color,
    val tableHeaderBg: Color,
    val tableRowAltBg: Color,
    val isDark: Boolean
)

val DarkSqlStudioColors = SqlStudioColors(
    codeBackground = Color(0xFF07090D),
    codeGutterBg = Color(0xFF0E1219),
    codeLineNumber = Color(0xFF526075),
    syntaxKeyword = Color(0xFF38BDF8),
    syntaxFunction = Color(0xFFFBBF24),
    syntaxString = Color(0xFF34D399),
    syntaxNumber = Color(0xFFF59E0B),
    syntaxComment = Color(0xFF64748B),
    syntaxDefault = Color(0xFFE2E8F0),
    success = EmeraldSuccess,
    successContainer = EmeraldContainerDark,
    info = SkyAccent,
    infoContainer = SkyContainerDark,
    warning = AmberBright,
    warningContainer = AmberContainerDark,
    hairlineBorder = CarbonBorder,
    strongBorder = CarbonBorderStrong,
    specularTop = Color(0x16FFFFFF),
    dotGrid = Color(0x1494A3B8),
    floatingDockBg = Color(0xF212161F),
    floatingDockBorder = Color(0xFF2B3548),
    floatingDockPill = Color(0x28F59E0B),
    tableHeaderBg = Color(0xFF151B26),
    tableRowAltBg = Color(0xFF0E121A),
    isDark = true
)

val LightSqlStudioColors = SqlStudioColors(
    codeBackground = Color(0xFF11151E),
    codeGutterBg = Color(0xFF181D29),
    codeLineNumber = Color(0xFF64748B),
    syntaxKeyword = Color(0xFF38BDF8),
    syntaxFunction = Color(0xFFFBBF24),
    syntaxString = Color(0xFF34D399),
    syntaxNumber = Color(0xFFF59E0B),
    syntaxComment = Color(0xFF64748B),
    syntaxDefault = Color(0xFFE2E8F0),
    success = EmeraldSuccessLight,
    successContainer = EmeraldContainerLight,
    info = SkyAccentLight,
    infoContainer = SkyContainerLight,
    warning = AmberPrimaryLight,
    warningContainer = AmberContainerLight,
    hairlineBorder = StoneBorder,
    strongBorder = StoneBorderStrong,
    specularTop = Color(0xB3FFFFFF),
    dotGrid = Color(0x1A64748B),
    floatingDockBg = Color(0xF5FFFFFF),
    floatingDockBorder = Color(0xFFD6CFC2),
    floatingDockPill = Color(0x22B45309),
    tableHeaderBg = Color(0xFFECE7DD),
    tableRowAltBg = Color(0xFFF9F7F2),
    isDark = false
)

val LocalSqlColors = staticCompositionLocalOf { DarkSqlStudioColors }
val LocalReducedMotion = staticCompositionLocalOf { false }

package com.aegissoft.sqlforeveryone.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/** Resolved strings for the current language, provided at the app root. */
val LocalStrings = staticCompositionLocalOf<AppStrings> {
    error("LocalStrings not provided")
}

/** Shortcut used inside composables: `strings.tabAcademy`, `strings.practiceTitle`, ... */
val strings: AppStrings
    @Composable
    @ReadOnlyComposable
    get() = LocalStrings.current

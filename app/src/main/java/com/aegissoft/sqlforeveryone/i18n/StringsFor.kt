package com.aegissoft.sqlforeveryone.i18n

import com.aegissoft.sqlforeveryone.viewmodel.AppTab

/** Resolves the string table for a language. */
fun stringsFor(language: Language): AppStrings = when (language) {
    Language.TURKISH -> TrStrings
    Language.ENGLISH -> EnStrings
}

/** Localized label for a bottom-dock destination. */
fun AppTab.label(strings: AppStrings): String = when (this) {
    AppTab.ACADEMY -> strings.tabAcademy
    AppTab.GENERATOR -> strings.tabGenerator
    AppTab.STUDIO -> strings.tabStudio
    AppTab.PRACTICE -> strings.tabPractice
    AppTab.SETTINGS -> strings.tabSettings
}
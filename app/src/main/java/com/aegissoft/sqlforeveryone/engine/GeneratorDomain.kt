package com.aegissoft.sqlforeveryone.engine

import com.aegissoft.sqlforeveryone.i18n.AppStrings
import com.aegissoft.sqlforeveryone.i18n.EnStrings
import com.aegissoft.sqlforeveryone.i18n.Language
import com.aegissoft.sqlforeveryone.i18n.TrStrings

/** Localized label/description pairs for the generator domain picker. */
enum class GeneratorDomain(val defaultTablePrefix: String) {
    UNIVERSITE("akademi_tablo"),
    E_TICARET("magaza_urunler"),
    KUTUPHANE("kutuphane_arsiv"),
    SAGLIK("klinik_kayitlar"),
    KURUMSAL("personel_tablo"),
    OZEL("ozel_veritabani");

    fun displayName(strings: AppStrings): String = when (this) {
        UNIVERSITE -> strings.domainUniversity
        E_TICARET -> strings.domainEcommerce
        KUTUPHANE -> strings.domainLibrary
        SAGLIK -> strings.domainHealth
        KURUMSAL -> strings.domainCorporate
        OZEL -> strings.domainCustom
    }

    fun description(strings: AppStrings): String = when (this) {
        UNIVERSITE -> strings.domainUniversityDesc
        E_TICARET -> strings.domainEcommerceDesc
        KUTUPHANE -> strings.domainLibraryDesc
        SAGLIK -> strings.domainHealthDesc
        KURUMSAL -> strings.domainCorporateDesc
        OZEL -> strings.domainCustomDesc
    }

    companion object {
        fun forLanguage(language: Language): AppStrings = when (language) {
            Language.TURKISH -> TrStrings
            Language.ENGLISH -> EnStrings
        }
    }
}

package com.dossierdz.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortBadge: String,
    val isRtl: Boolean
) {
    AR(code = "ar", nativeLabel = "العربية", shortBadge = "ع", isRtl = true),
    FR(code = "fr", nativeLabel = "Français", shortBadge = "FR", isRtl = false),
    EN(code = "en", nativeLabel = "English", shortBadge = "EN", isRtl = false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AR
    }
}

@Serializable
data class LocalizedText(
    val ar: String,
    val fr: String,
    val en: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.AR -> ar
        AppLanguage.FR -> fr
        AppLanguage.EN -> en
    }

    fun allValues(): List<String> = listOf(ar, fr, en)
}

@Serializable
data class RequiredDocument(
    val id: String,
    val ar: String,
    val fr: String,
    val en: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.AR -> ar
        AppLanguage.FR -> fr
        AppLanguage.EN -> en
    }

    fun allValues(): List<String> = listOf(ar, fr, en)
}

@Serializable
data class DossierCatalog(
    val version: String = "1.0.0",
    @SerialName("last_updated")
    val lastUpdated: String = "",
    val dossiers: List<Dossier> = emptyList()
)

@Serializable
data class Dossier(
    val id: String,
    @SerialName("category_id")
    val categoryId: String = "",
    val category: LocalizedText,
    val title: LocalizedText,
    val summary: LocalizedText,
    @SerialName("required_documents")
    val requiredDocuments: List<RequiredDocument>,
    val steps: List<LocalizedText>,
    @SerialName("estimated_fees_dzd")
    val estimatedFeesDzd: Int,
    @SerialName("fees_note")
    val feesNote: LocalizedText? = null,
    @SerialName("processing_time")
    val processingTime: LocalizedText,
    @SerialName("official_source_name")
    val officialSourceName: LocalizedText,
    @SerialName("official_source_url")
    val officialSourceUrl: String,
    val keywords: List<String> = emptyList()
)

data class OfficialPortal(
    val id: String,
    val title: LocalizedText,
    val authority: LocalizedText,
    val description: LocalizedText,
    val url: String,
    val isPrimary: Boolean
)

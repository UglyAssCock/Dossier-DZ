package com.dossierdz.app.wilaya

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WilayaDirectoryPayload(
    val version: String = "1.0.0",
    @SerialName("last_updated")
    val lastUpdated: String = "2026-12-07",
    @SerialName("remote_sync_url")
    val remoteSyncUrl: String = "",
    @SerialName("emergency_directory")
    val emergencyDirectory: List<EmergencyNumberEntry> = emptyList(),
    val categories: List<DirectoryCategoryDef> = emptyList(),
    val wilayas: List<WilayaFullProfile> = emptyList()
)

@Serializable
data class EmergencyNumberEntry(
    val id: String,
    val name: String,
    val number: String,
    val note: String = "",
    val verified: Boolean = true
)

@Serializable
data class DirectoryCategoryDef(
    val id: String,
    val title: String,
    val subcategories: List<String> = emptyList()
)

@Serializable
data class CommuneEntry(
    val name: String,
    val daira: String,
    @SerialName("postal_code")
    val postalCode: String = ""
)

@Serializable
data class PostOfficeEntry(
    val code: String,
    val name: String,
    val address: String,
    val commune: String = ""
)

@Serializable
data class DirectoryFacilityEntry(
    val id: String,
    @SerialName("wilaya_code")
    val wilayaCode: String = "",
    @SerialName("category_id")
    val categoryId: String,
    val subcategory: String,
    val name: String,
    val address: String = "",
    val phone: String = "",
    val email: String = "",
    val website: String = "",
    val hours: String = "",
    val lat: Double? = null,
    val lon: Double? = null,
    val verified: Boolean = false,
    val description: String = "",
    @SerialName("photo_uri")
    val photoUri: String = "",
    @SerialName("routes_info")
    val routesInfo: String = "",
    @SerialName("entry_fee")
    val entryFee: String = "",
    @SerialName("updated_at")
    val updatedAt: String = "2026-12-07"
)

@Serializable
data class WilayaFullProfile(
    val code: String,
    @SerialName("name_ar")
    val nameAr: String,
    @SerialName("name_latin")
    val nameLatin: String = "",
    val latitude: Double,
    val longitude: Double,
    @SerialName("is_coastal")
    val isCoastal: Boolean = false,
    @SerialName("area_label")
    val areaLabel: String = "",
    @SerialName("population_note")
    val populationNote: String = "",
    @SerialName("dairas_count")
    val dairasCount: Int = 0,
    @SerialName("communes_count")
    val communesCount: Int = 0,
    val dairas: List<String> = emptyList(),
    val communes: List<CommuneEntry> = emptyList(),
    @SerialName("post_offices")
    val postOffices: List<PostOfficeEntry> = emptyList(),
    @SerialName("neighboring_wilayas")
    val neighboringWilayas: List<String> = emptyList(),
    @SerialName("postal_code")
    val postalCode: String = "",
    @SerialName("phone_prefix")
    val phonePrefix: String = "",
    @SerialName("distance_from_algiers_km")
    val distanceFromAlgiersKm: Int = 0,
    @SerialName("creation_date")
    val creationDate: String = "",
    @SerialName("historical_overview")
    val historicalOverview: String = "",
    val landmarks: List<String> = emptyList(),
    @SerialName("natural_landmarks")
    val naturalLandmarks: List<String> = emptyList(),
    @SerialName("local_products")
    val localProducts: List<String> = emptyList(),
    @SerialName("local_industries")
    val localIndustries: List<String> = emptyList(),
    val traditions: List<String> = emptyList(),
    @SerialName("traditional_dishes")
    val traditionalDishes: List<String> = emptyList(),
    @SerialName("local_festivals")
    val localFestivals: List<String> = emptyList(),
    @SerialName("sports_clubs")
    val sportsClubs: List<String> = emptyList(),
    @SerialName("major_economic_institutions")
    val majorEconomicInstitutions: List<String> = emptyList(),
    @SerialName("unavailable_subcategories")
    val unavailableSubcategories: List<String> = emptyList(),
    @SerialName("verified_entries")
    val verifiedEntries: List<DirectoryFacilityEntry> = emptyList()
)

@Serializable
data class RemoteDirectoryOverrides(
    @SerialName("schema_version")
    val schemaVersion: Int = 1,
    @SerialName("last_updated")
    val lastUpdated: String = "2026-12-07",
    @SerialName("notice_ar")
    val noticeAr: String = "",
    @SerialName("custom_sync_url")
    val customSyncUrl: String = "",
    @SerialName("added_or_updated_entries")
    val addedOrUpdatedEntries: List<DirectoryFacilityEntry> = emptyList(),
    @SerialName("deleted_entry_ids")
    val deletedEntryIds: Set<String> = emptySet()
)

enum class SubcategoryDataStatus {
    AVAILABLE_WITH_RECORDS,
    MISSING_DETAILED_RECORDS,
    SERVICE_UNAVAILABLE_IN_WILAYA
}

enum class GlobalSearchFilter(val labelAr: String) {
    ALL("الكل"),
    WILAYAS("الولايات"),
    COMMUNES_DAIRAS("البلديات والدوائر"),
    POST_OFFICES("مكاتب البريد"),
    ADMIN("الإدارات"),
    HEALTH("الصحة"),
    EDUCATION("التعليم"),
    SECURITY_JUSTICE("الأمن والعدالة"),
    TRANSPORT("النقل"),
    TOURISM("السياحة"),
    SERVICES_COMMERCE("الخدمات والتجارة")
}

data class GlobalDirectoryHit(
    val id: String,
    val wilayaCode: String,
    val wilayaNameAr: String,
    val badgeAr: String,
    val titleAr: String,
    val subtitleAr: String,
    val verified: Boolean,
    val phone: String = "",
    val lat: Double? = null,
    val lon: Double? = null,
    val distanceKm: Int? = null,
    val facilityEntry: DirectoryFacilityEntry? = null
)

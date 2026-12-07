package com.dossierdz.app.wilaya

import android.content.Context
import com.dossierdz.app.data.DossierRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WilayaDirectoryRepository(private val context: Context? = null) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
    }

    fun parseDirectoryJson(rawJson: String): WilayaDirectoryPayload {
        return json.decodeFromString<WilayaDirectoryPayload>(rawJson)
    }

    fun loadBaseDirectory(): WilayaDirectoryPayload {
        val ctx = requireNotNull(context) { "Context required to load wilayas_directory.json" }
        val raw = ctx.assets.open(ASSETS_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseDirectoryJson(raw)
    }

    fun loadRemoteCachedOverrides(): RemoteDirectoryOverrides {
        val file = context?.let { File(it.filesDir, REMOTE_CACHE_FILE) } ?: return RemoteDirectoryOverrides()
        if (!file.exists()) return RemoteDirectoryOverrides()
        return runCatching {
            json.decodeFromString<RemoteDirectoryOverrides>(file.readText(Charsets.UTF_8))
        }.getOrDefault(RemoteDirectoryOverrides())
    }

    fun loadLocalAdminOverrides(): RemoteDirectoryOverrides {
        val file = context?.let { File(it.filesDir, LOCAL_ADMIN_FILE) } ?: return RemoteDirectoryOverrides()
        if (!file.exists()) return RemoteDirectoryOverrides()
        return runCatching {
            json.decodeFromString<RemoteDirectoryOverrides>(file.readText(Charsets.UTF_8))
        }.getOrDefault(RemoteDirectoryOverrides())
    }

    fun saveLocalAdminOverrides(overrides: RemoteDirectoryOverrides) {
        val ctx = context ?: return
        val file = File(ctx.filesDir, LOCAL_ADMIN_FILE)
        file.writeText(json.encodeToString(overrides), Charsets.UTF_8)
    }

    fun exportAdminOverridesAsJson(overrides: RemoteDirectoryOverrides): String {
        return json.encodeToString(overrides)
    }

    /**
     * Fetches centralized remote JSON updates over HTTPS without requiring a new APK.
     */
    suspend fun syncFromRemoteServer(endpointUrl: String): Result<RemoteDirectoryOverrides> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL(endpointUrl.trim())
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 7000
                    readTimeout = 7000
                    requestMethod = "GET"
                }
                if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                    error("فشل الاتصال بالخادم المركزي (HTTP ${conn.responseCode})")
                }
                val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val parsed = json.decodeFromString<RemoteDirectoryOverrides>(raw)
                context?.let { ctx ->
                    File(ctx.filesDir, REMOTE_CACHE_FILE).writeText(raw, Charsets.UTF_8)
                }
                parsed
            }
        }

    fun mergeWilayaFacilities(
        wilaya: WilayaFullProfile,
        remote: RemoteDirectoryOverrides,
        localAdmin: RemoteDirectoryOverrides
    ): List<DirectoryFacilityEntry> {
        val deletedIds = remote.deletedEntryIds + localAdmin.deletedEntryIds
        val byId = LinkedHashMap<String, DirectoryFacilityEntry>()

        // 1. Seed verified entries
        wilaya.verifiedEntries.forEach { entry ->
            val withCode = if (entry.wilayaCode.isBlank()) entry.copy(wilayaCode = wilaya.code) else entry
            if (withCode.id !in deletedIds) {
                byId[withCode.id] = withCode
            }
        }

        // 2. Remote OTA updates for this wilaya
        remote.addedOrUpdatedEntries
            .filter { it.wilayaCode == wilaya.code && it.id !in deletedIds }
            .forEach { entry -> byId[entry.id] = entry }

        // 3. Local Admin edits/additions for this wilaya
        localAdmin.addedOrUpdatedEntries
            .filter { it.wilayaCode == wilaya.code && it.id !in deletedIds }
            .forEach { entry -> byId[entry.id] = entry }

        return byId.values.toList()
    }

    fun subcategoryStatus(
        wilaya: WilayaFullProfile,
        subcategory: String,
        mergedFacilities: List<DirectoryFacilityEntry>
    ): SubcategoryDataStatus {
        if (subcategory in wilaya.unavailableSubcategories) {
            return SubcategoryDataStatus.SERVICE_UNAVAILABLE_IN_WILAYA
        }
        // Special dynamic lists backed by verified administrative/post data
        if (subcategory == "الدوائر" && wilaya.dairas.isNotEmpty()) {
            return SubcategoryDataStatus.AVAILABLE_WITH_RECORDS
        }
        if (subcategory == "البلديات" && wilaya.communes.isNotEmpty()) {
            return SubcategoryDataStatus.AVAILABLE_WITH_RECORDS
        }
        if (subcategory == "مديرية البريد والاتصالات" && wilaya.postOffices.isNotEmpty()) {
            return SubcategoryDataStatus.AVAILABLE_WITH_RECORDS
        }
        val hasMatches = mergedFacilities.any { it.subcategory == subcategory }
        return if (hasMatches) {
            SubcategoryDataStatus.AVAILABLE_WITH_RECORDS
        } else {
            SubcategoryDataStatus.MISSING_DETAILED_RECORDS
        }
    }

    fun searchGlobalDirectory(
        payload: WilayaDirectoryPayload,
        remote: RemoteDirectoryOverrides,
        localAdmin: RemoteDirectoryOverrides,
        rawQuery: String,
        filter: GlobalSearchFilter,
        refLat: Double?,
        refLon: Double?,
        sortByNearest: Boolean
    ): List<GlobalDirectoryHit> {
        val normQuery = DossierRepository.normalizeForSearch(rawQuery)
        if (normQuery.isBlank() && filter == GlobalSearchFilter.ALL && !sortByNearest) {
            return emptyList()
        }
        val tokens = normQuery.split(" ").filter { it.isNotBlank() }

        fun matchesText(vararg parts: String): Boolean {
            if (tokens.isEmpty()) return true
            val corpus = DossierRepository.normalizeForSearch(parts.joinToString(" "))
            return tokens.all { corpus.contains(it) }
        }

        fun distTo(lat: Double?, lon: Double?): Int? {
            if (refLat == null || refLon == null || lat == null || lon == null) return null
            return WilayaLocalCalculators.haversineKm(refLat, refLon, lat, lon)
        }

        val hits = ArrayList<GlobalDirectoryHit>(160)

        for (w in payload.wilayas) {
            val wDist = distTo(w.latitude, w.longitude)

            // 1. Wilaya match
            if (filter == GlobalSearchFilter.ALL || filter == GlobalSearchFilter.WILAYAS) {
                if (matchesText(w.code, w.nameAr, w.nameLatin, "ولاية ${w.nameAr}")) {
                    hits.add(
                        GlobalDirectoryHit(
                            id = "wilaya_${w.code}",
                            wilayaCode = w.code,
                            wilayaNameAr = w.nameAr,
                            badgeAr = "ولاية (${w.code})",
                            titleAr = "${w.code} - ولاية ${w.nameAr}",
                            subtitleAr = "${w.dairasCount} دوائر • ${w.communesCount} بلدية • الرمز البريدي ${w.postalCode}",
                            verified = true,
                            lat = w.latitude,
                            lon = w.longitude,
                            distanceKm = wDist
                        )
                    )
                }
            }

            // 2. Dairas & Communes match
            if (filter == GlobalSearchFilter.ALL || filter == GlobalSearchFilter.COMMUNES_DAIRAS) {
                if (tokens.isNotEmpty() || filter == GlobalSearchFilter.COMMUNES_DAIRAS) {
                    for (daira in w.dairas) {
                        if (matchesText("دائرة", daira, w.nameAr, w.code)) {
                            hits.add(
                                GlobalDirectoryHit(
                                    id = "daira_${w.code}_$daira",
                                    wilayaCode = w.code,
                                    wilayaNameAr = w.nameAr,
                                    badgeAr = "دائرة رسمية",
                                    titleAr = "دائرة $daira",
                                    subtitleAr = "ولاية ${w.nameAr} (${w.code})",
                                    verified = true,
                                    lat = w.latitude,
                                    lon = w.longitude,
                                    distanceKm = wDist
                                )
                            )
                            if (hits.size >= MAX_SEARCH_HITS) break
                        }
                    }
                    for (commune in w.communes) {
                        if (matchesText("بلدية", commune.name, commune.daira, commune.postalCode, w.nameAr)) {
                            hits.add(
                                GlobalDirectoryHit(
                                    id = "commune_${w.code}_${commune.name}",
                                    wilayaCode = w.code,
                                    wilayaNameAr = w.nameAr,
                                    badgeAr = "بلدية رسمية",
                                    titleAr = "بلدية ${commune.name}",
                                    subtitleAr = "دائرة ${commune.daira} • ولاية ${w.nameAr} • الرمز البريدي ${commune.postalCode}",
                                    verified = true,
                                    lat = w.latitude,
                                    lon = w.longitude,
                                    distanceKm = wDist
                                )
                            )
                            if (hits.size >= MAX_SEARCH_HITS) break
                        }
                    }
                }
            }

            // 3. Official Algérie Poste Offices match
            if (filter == GlobalSearchFilter.ALL || filter == GlobalSearchFilter.POST_OFFICES) {
                if (tokens.isNotEmpty() || filter == GlobalSearchFilter.POST_OFFICES) {
                    for (po in w.postOffices) {
                        if (matchesText("بريد", "مكتب بريد", po.name, po.code, po.address, po.commune, w.nameAr)) {
                            hits.add(
                                GlobalDirectoryHit(
                                    id = "post_${w.code}_${po.code}_${po.name}",
                                    wilayaCode = w.code,
                                    wilayaNameAr = w.nameAr,
                                    badgeAr = "مكتب بريد (${po.code})",
                                    titleAr = po.name,
                                    subtitleAr = "${po.address} — ولاية ${w.nameAr}",
                                    verified = true,
                                    lat = w.latitude,
                                    lon = w.longitude,
                                    distanceKm = wDist
                                )
                            )
                            if (hits.size >= MAX_SEARCH_HITS) break
                        }
                    }
                }
            }

            // 4. Merged Facilities & Institutions match
            val merged = mergeWilayaFacilities(w, remote, localAdmin)
            for (fac in merged) {
                if (!facilityMatchesFilter(fac.categoryId, filter)) continue
                if (matchesText(fac.name, fac.subcategory, fac.address, fac.description, w.nameAr, w.code)) {
                    val fLat = fac.lat ?: w.latitude
                    val fLon = fac.lon ?: w.longitude
                    hits.add(
                        GlobalDirectoryHit(
                            id = fac.id,
                            wilayaCode = w.code,
                            wilayaNameAr = w.nameAr,
                            badgeAr = fac.subcategory,
                            titleAr = fac.name,
                            subtitleAr = "${fac.address.ifBlank { "ولاية ${w.nameAr}" }} (${w.nameAr})",
                            verified = fac.verified,
                            phone = fac.phone,
                            lat = fLat,
                            lon = fLon,
                            distanceKm = distTo(fLat, fLon),
                            facilityEntry = fac
                        )
                    )
                }
            }
            if (hits.size >= MAX_SEARCH_HITS) break
        }

        return if (sortByNearest && refLat != null && refLon != null) {
            hits.sortedBy { it.distanceKm ?: Int.MAX_VALUE }.take(120)
        } else {
            hits.take(120)
        }
    }

    private fun facilityMatchesFilter(categoryId: String, filter: GlobalSearchFilter): Boolean =
        when (filter) {
            GlobalSearchFilter.ALL -> true
            GlobalSearchFilter.ADMIN -> categoryId == "admin_offices"
            GlobalSearchFilter.HEALTH -> categoryId == "healthcare"
            GlobalSearchFilter.EDUCATION -> categoryId == "education"
            GlobalSearchFilter.SECURITY_JUSTICE -> categoryId == "security" || categoryId == "justice"
            GlobalSearchFilter.TRANSPORT -> categoryId == "transport"
            GlobalSearchFilter.TOURISM -> categoryId == "tourism"
            GlobalSearchFilter.SERVICES_COMMERCE ->
                categoryId in setOf("professional", "daily_commerce", "employment_invest")
            else -> false
        }

    companion object {
        const val ASSETS_FILE = "wilayas_directory.json"
        private const val REMOTE_CACHE_FILE = "wilayas_remote_ota.json"
        private const val LOCAL_ADMIN_FILE = "wilayas_admin_local.json"
        private const val MAX_SEARCH_HITS = 250

        fun todayIsoDate(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}

package com.dossierdz.app.wilaya

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class WilayaSubScreen {
    DIRECTORY_HOME,
    WILAYA_DETAIL,
    EMERGENCY_DIRECTORY,
    MAP_AND_NEARBY,
    ADMIN_DATA_MANAGEMENT
}

data class NearbyServiceType(
    val id: String,
    val labelAr: String,
    val googleMapsQueryAr: String,
    val categoryMatch: String
)

data class WilayaDirectoryUiState(
    val isLoaded: Boolean = false,
    val payload: WilayaDirectoryPayload = WilayaDirectoryPayload(),
    val remoteOverrides: RemoteDirectoryOverrides = RemoteDirectoryOverrides(),
    val localAdminOverrides: RemoteDirectoryOverrides = RemoteDirectoryOverrides(),
    val effectiveLastUpdated: String = "2026-12-07",
    val activeSubScreen: WilayaSubScreen = WilayaSubScreen.DIRECTORY_HOME,
    val selectedWilayaCode: String? = null,
    val globalQuery: String = "",
    val globalFilter: GlobalSearchFilter = GlobalSearchFilter.ALL,
    val sortByNearest: Boolean = false,
    val userLat: Double = 36.7538,
    val userLon: Double = 3.0588,
    val userLocationLabelAr: String = "الجزائر العاصمة (الموقع المرجعي الافتراضي)",
    val hasLiveGpsFix: Boolean = false,
    val globalHits: List<GlobalDirectoryHit> = emptyList(),
    val weatherByWilaya: Map<String, WilayaWeatherState> = emptyMap(),
    val syncStatusMessageAr: String = "",
    val isSyncingRemote: Boolean = false
) {
    val selectedWilaya: WilayaFullProfile?
        get() = payload.wilayas.firstOrNull { it.code == selectedWilayaCode }
}

private data class DirectoryNavAndSearchState(
    val subScreen: WilayaSubScreen = WilayaSubScreen.DIRECTORY_HOME,
    val selectedWilayaCode: String? = null,
    val query: String = "",
    val filter: GlobalSearchFilter = GlobalSearchFilter.ALL,
    val sortByNearest: Boolean = false,
    val userLat: Double = 36.7538,
    val userLon: Double = 3.0588,
    val locationLabel: String = "الجزائر العاصمة (الموقع المرجعي الافتراضي)",
    val hasGps: Boolean = false
)

private data class SyncUiMeta(
    val weatherMap: Map<String, WilayaWeatherState> = emptyMap(),
    val syncMessage: String = "",
    val isSyncing: Boolean = false
)

class WilayaDirectoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WilayaDirectoryRepository(application.applicationContext)

    private val payloadFlow = MutableStateFlow(WilayaDirectoryPayload())
    private val remoteOverridesFlow = MutableStateFlow(RemoteDirectoryOverrides())
    private val localAdminFlow = MutableStateFlow(RemoteDirectoryOverrides())
    private val navSearchFlow = MutableStateFlow(DirectoryNavAndSearchState())
    private val syncMetaFlow = MutableStateFlow(SyncUiMeta())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val base = runCatching { repository.loadBaseDirectory() }
                .getOrDefault(WilayaDirectoryPayload())
            val remote = repository.loadRemoteCachedOverrides()
            val admin = repository.loadLocalAdminOverrides()
            payloadFlow.value = base
            remoteOverridesFlow.value = remote
            localAdminFlow.value = admin
        }
    }

    val uiState: StateFlow<WilayaDirectoryUiState> = combine(
        payloadFlow,
        remoteOverridesFlow,
        localAdminFlow,
        navSearchFlow,
        syncMetaFlow
    ) { payload, remote, localAdmin, nav, meta ->
        val hits = if (payload.wilayas.isEmpty()) {
            emptyList()
        } else {
            repository.searchGlobalDirectory(
                payload = payload,
                remote = remote,
                localAdmin = localAdmin,
                rawQuery = nav.query,
                filter = nav.filter,
                refLat = nav.userLat,
                refLon = nav.userLon,
                sortByNearest = nav.sortByNearest
            )
        }

        val latestDate = listOf(payload.lastUpdated, remote.lastUpdated, localAdmin.lastUpdated)
            .filter { it.isNotBlank() }
            .maxOrNull() ?: "2026-12-07"

        WilayaDirectoryUiState(
            isLoaded = payload.wilayas.isNotEmpty(),
            payload = payload,
            remoteOverrides = remote,
            localAdminOverrides = localAdmin,
            effectiveLastUpdated = latestDate,
            activeSubScreen = nav.subScreen,
            selectedWilayaCode = nav.selectedWilayaCode,
            globalQuery = nav.query,
            globalFilter = nav.filter,
            sortByNearest = nav.sortByNearest,
            userLat = nav.userLat,
            userLon = nav.userLon,
            userLocationLabelAr = nav.locationLabel,
            hasLiveGpsFix = nav.hasGps,
            globalHits = hits,
            weatherByWilaya = meta.weatherMap,
            syncStatusMessageAr = meta.syncMessage,
            isSyncingRemote = meta.isSyncing
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WilayaDirectoryUiState()
        )

    fun mergedFacilitiesFor(wilaya: WilayaFullProfile): List<DirectoryFacilityEntry> {
        return repository.mergeWilayaFacilities(
            wilaya = wilaya,
            remote = remoteOverridesFlow.value,
            localAdmin = localAdminFlow.value
        )
    }

    fun subcategoryStatusFor(
        wilaya: WilayaFullProfile,
        subcategory: String,
        facilities: List<DirectoryFacilityEntry>
    ): SubcategoryDataStatus {
        return repository.subcategoryStatus(wilaya, subcategory, facilities)
    }

    fun openWilayaDetail(code: String) {
        navSearchFlow.value = navSearchFlow.value.copy(
            subScreen = WilayaSubScreen.WILAYA_DETAIL,
            selectedWilayaCode = code
        )
        loadWeatherForWilaya(code)
    }

    fun navigateToSubScreen(subScreen: WilayaSubScreen) {
        navSearchFlow.value = navSearchFlow.value.copy(subScreen = subScreen)
    }

    fun navigateUpOrExit(onExitWilayasSection: () -> Unit) {
        val current = navSearchFlow.value.subScreen
        if (current == WilayaSubScreen.DIRECTORY_HOME) {
            onExitWilayasSection()
        } else {
            navSearchFlow.value = navSearchFlow.value.copy(
                subScreen = WilayaSubScreen.DIRECTORY_HOME
            )
        }
    }

    fun onGlobalQueryChange(query: String) {
        navSearchFlow.value = navSearchFlow.value.copy(query = query)
    }

    fun onGlobalFilterChange(filter: GlobalSearchFilter) {
        navSearchFlow.value = navSearchFlow.value.copy(filter = filter)
    }

    fun toggleSortByNearest() {
        navSearchFlow.value = navSearchFlow.value.copy(
            sortByNearest = !navSearchFlow.value.sortByNearest
        )
    }

    fun setReferenceWilayaLocation(wilaya: WilayaFullProfile) {
        navSearchFlow.value = navSearchFlow.value.copy(
            userLat = wilaya.latitude,
            userLon = wilaya.longitude,
            locationLabel = "ولاية ${wilaya.nameAr} (${wilaya.code})",
            hasGps = false
        )
    }

    @SuppressLint("MissingPermission")
    fun refreshDeviceGpsLocation(context: Context) {
        runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
            val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            val loc = providers.firstNotNullOfOrNull { p ->
                runCatching { lm.getLastKnownLocation(p) }.getOrNull()
            }
            if (loc != null) {
                navSearchFlow.value = navSearchFlow.value.copy(
                    userLat = loc.latitude,
                    userLon = loc.longitude,
                    locationLabel = "موقعي الجغرافي الحالي (%.4f, %.4f)".format(loc.latitude, loc.longitude),
                    hasGps = true
                )
            }
        }
    }

    private fun loadWeatherForWilaya(code: String) {
        val wilaya = payloadFlow.value.wilayas.firstOrNull { it.code == code } ?: return
        if (syncMetaFlow.value.weatherMap[code]?.isOnlineData == true) return

        syncMetaFlow.value = syncMetaFlow.value.copy(
            weatherMap = syncMetaFlow.value.weatherMap + (code to WilayaWeatherState(isLoading = true))
        )
        viewModelScope.launch {
            val weather = WilayaLocalCalculators.fetchLiveWeather(wilaya.latitude, wilaya.longitude)
            syncMetaFlow.value = syncMetaFlow.value.copy(
                weatherMap = syncMetaFlow.value.weatherMap + (code to weather)
            )
        }
    }

    // ==================================================
    // SECTION 14: ADMINISTRATIVE DATA MANAGEMENT & OTA SYNC
    // ==================================================

    fun syncRemoteDatabase(customEndpointUrl: String) {
        val targetUrl = customEndpointUrl.ifBlank { payloadFlow.value.remoteSyncUrl }
        if (targetUrl.isBlank()) return

        syncMetaFlow.value = syncMetaFlow.value.copy(
            isSyncing = true,
            syncMessage = "جاري الاتصال بقاعدة البيانات المركزية وجلب التحديثات..."
        )
        viewModelScope.launch {
            val result = repository.syncFromRemoteServer(targetUrl)
            result.fold(
                onSuccess = { remote ->
                    remoteOverridesFlow.value = remote
                    syncMetaFlow.value = syncMetaFlow.value.copy(
                        isSyncing = false,
                        syncMessage = "تم تحديث قاعدة البيانات بنجاح بدون الحاجة لتحديث التطبيق (آخر تحديث: ${remote.lastUpdated} • السجلات المحدثة: ${remote.addedOrUpdatedEntries.size})"
                    )
                },
                onFailure = { err ->
                    syncMetaFlow.value = syncMetaFlow.value.copy(
                        isSyncing = false,
                        syncMessage = "تعذّر التحديث المباشر حالياً (${err.message ?: "تحقق من الاتصال بالإنترنت"}). يعمل الدليل بالبيانات المحفوظة محلياً."
                    )
                }
            )
        }
    }

    fun upsertFacilityEntry(
        existingId: String?,
        wilayaCode: String,
        categoryId: String,
        subcategory: String,
        name: String,
        address: String,
        phone: String,
        email: String,
        website: String,
        hours: String,
        latText: String,
        lonText: String,
        description: String,
        photoUri: String,
        routesInfo: String,
        entryFee: String,
        verified: Boolean
    ) {
        val today = WilayaDirectoryRepository.todayIsoDate()
        val id = existingId?.takeIf { it.isNotBlank() }
            ?: "admin_${wilayaCode}_${UUID.randomUUID().toString().take(8)}"

        val newEntry = DirectoryFacilityEntry(
            id = id,
            wilayaCode = wilayaCode,
            categoryId = categoryId,
            subcategory = subcategory,
            name = name.trim(),
            address = address.trim(),
            phone = phone.trim(),
            email = email.trim(),
            website = website.trim(),
            hours = hours.trim(),
            lat = latText.toDoubleOrNull(),
            lon = lonText.toDoubleOrNull(),
            verified = verified,
            description = description.trim(),
            photoUri = photoUri.trim(),
            routesInfo = routesInfo.trim(),
            entryFee = entryFee.trim(),
            updatedAt = today
        )

        val current = localAdminFlow.value
        val updatedList = current.addedOrUpdatedEntries.filterNot { it.id == id } + newEntry
        val updatedOverrides = current.copy(
            lastUpdated = today,
            addedOrUpdatedEntries = updatedList,
            deletedEntryIds = current.deletedEntryIds - id
        )
        localAdminFlow.value = updatedOverrides
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveLocalAdminOverrides(updatedOverrides)
        }
    }

    fun deleteFacilityEntry(entryId: String) {
        val today = WilayaDirectoryRepository.todayIsoDate()
        val current = localAdminFlow.value
        val updatedOverrides = current.copy(
            lastUpdated = today,
            addedOrUpdatedEntries = current.addedOrUpdatedEntries.filterNot { it.id == entryId },
            deletedEntryIds = current.deletedEntryIds + entryId
        )
        localAdminFlow.value = updatedOverrides
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveLocalAdminOverrides(updatedOverrides)
        }
    }

    fun exportCentralizedJsonString(): String {
        return repository.exportAdminOverridesAsJson(localAdminFlow.value)
    }

    companion object {
        // All 12 Nearby Services requested in Section 12
        val NEARBY_SERVICE_TYPES = listOf(
            NearbyServiceType("hospitals", "المستشفيات القريبة", "مستشفى", "healthcare"),
            NearbyServiceType("pharmacies", "الصيدليات القريبة", "صيدلية", "professional"),
            NearbyServiceType("police", "مراكز الشرطة القريبة", "الأمن الوطني الشرطة", "security"),
            NearbyServiceType("gendarme", "مراكز الدرك القريبة", "الدرك الوطني", "security"),
            NearbyServiceType("civil_prot", "الحماية المدنية القريبة", "الحماية المدنية", "security"),
            NearbyServiceType("post", "مكاتب البريد القريبة", "بريد الجزائر", "post"),
            NearbyServiceType("communes", "البلديات القريبة", "مقر البلدية APC", "communes"),
            NearbyServiceType("admins", "الإدارات العمومية القريبة", "مديرية إدارة عمومية", "admin_offices"),
            NearbyServiceType("bus", "محطات الحافلات القريبة", "محطة حافلات المسافرين", "transport"),
            NearbyServiceType("fuel", "محطات الوقود القريبة", "محطة وقود نفطال", "daily_commerce"),
            NearbyServiceType("universities", "الجامعات القريبة", "جامعة", "education"),
            NearbyServiceType("restaurants", "المطاعم القريبة", "مطعم", "tourism")
        )
    }
}

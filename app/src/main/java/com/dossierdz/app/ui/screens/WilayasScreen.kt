package com.dossierdz.app.ui.screens

import com.dossierdz.app.ui.motion.popOnActivate
import com.dossierdz.app.ui.motion.pressScale
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dossierdz.app.ads.AdMobConfig
import com.dossierdz.app.ads.AdaptiveBannerAdBar
import com.dossierdz.app.ads.DossierNativeAdCard
import com.dossierdz.app.data.UserPreferencesState
import com.dossierdz.app.data.Wilaya
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.theme.DzCrimsonRed
import com.dossierdz.app.ui.theme.DzForestGreen
import com.dossierdz.app.wilaya.DirectoryFacilityEntry
import com.dossierdz.app.wilaya.EmergencyDirectoryView
import com.dossierdz.app.wilaya.FacilityEditorDialog
import com.dossierdz.app.wilaya.GlobalSearchFilter
import com.dossierdz.app.wilaya.WilayaAdminManagementView
import com.dossierdz.app.wilaya.WilayaDetailSubView
import com.dossierdz.app.wilaya.WilayaDirectoryViewModel
import com.dossierdz.app.wilaya.WilayaMapAndNearbyView
import com.dossierdz.app.wilaya.WilayaSubScreen
import com.dossierdz.app.wilaya.dialPhoneNumber
import com.dossierdz.app.wilaya.openInGoogleMaps

@Composable
fun WilayasScreen(
    wilayas: List<Wilaya>,
    preferences: UserPreferencesState,
    onToggleWilayaFavorite: (String) -> Unit,
    onBack: () -> Unit,
    directoryViewModel: WilayaDirectoryViewModel = viewModel()
) {
    val dirState by directoryViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Modal state for adding or editing any institution/facility (Section 14)
    var showEditorDialog by remember { mutableStateOf(false) }
    var editorWilayaCode by remember { mutableStateOf("16") }
    var editorCategoryId by remember { mutableStateOf("admin_offices") }
    var editorSubcategory by remember { mutableStateOf("") }
    var editingFacility by remember { mutableStateOf<DirectoryFacilityEntry?>(null) }

    BackHandler {
        directoryViewModel.navigateUpOrExit(onExitWilayasSection = onBack)
    }

    // Entire "دليل الولايات" interface is strictly in Arabic RTL as specified
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (showEditorDialog && dirState.payload.wilayas.isNotEmpty()) {
            FacilityEditorDialog(
                wilayas = dirState.payload.wilayas,
                categories = dirState.payload.categories,
                initialWilayaCode = editorWilayaCode,
                initialCategoryId = editorCategoryId,
                initialSubcategory = editorSubcategory,
                editingEntry = editingFacility,
                onDismiss = {
                    showEditorDialog = false
                    editingFacility = null
                },
                onSave = { id, wCode, catId, sub, name, addr, phone, email, web, hours, lat, lon, desc, photo, routes, fee, ver ->
                    directoryViewModel.upsertFacilityEntry(
                        existingId = id,
                        wilayaCode = wCode,
                        categoryId = catId,
                        subcategory = sub,
                        name = name,
                        address = addr,
                        phone = phone,
                        email = email,
                        website = web,
                        hours = hours,
                        latText = lat,
                        lonText = lon,
                        description = desc,
                        photoUri = photo,
                        routesInfo = routes,
                        entryFee = fee,
                        verified = ver
                    )
                    showEditorDialog = false
                    editingFacility = null
                }
            )
        }

        when (dirState.activeSubScreen) {
            WilayaSubScreen.WILAYA_DETAIL -> {
                val selected = dirState.selectedWilaya
                if (selected != null) {
                    val merged = remember(
                        selected.code,
                        dirState.remoteOverrides,
                        dirState.localAdminOverrides
                    ) {
                        directoryViewModel.mergedFacilitiesFor(selected)
                    }
                    WilayaDetailSubView(
                        wilaya = selected,
                        allWilayas = dirState.payload.wilayas,
                        categories = dirState.payload.categories,
                        mergedFacilities = merged,
                        weatherState = dirState.weatherByWilaya[selected.code],
                        subcategoryStatusProvider = { sub ->
                            directoryViewModel.subcategoryStatusFor(selected, sub, merged)
                        },
                        onSelectOtherWilaya = { other -> directoryViewModel.openWilayaDetail(other.code) },
                        onOpenEmergency = {
                            directoryViewModel.navigateToSubScreen(WilayaSubScreen.EMERGENCY_DIRECTORY)
                        },
                        onRequestAddFacility = { catId, sub ->
                            editingFacility = null
                            editorWilayaCode = selected.code
                            editorCategoryId = catId
                            editorSubcategory = sub
                            showEditorDialog = true
                        },
                        onRequestEditFacility = { entry ->
                            editingFacility = entry
                            editorWilayaCode = selected.code
                            editorCategoryId = entry.categoryId
                            editorSubcategory = entry.subcategory
                            showEditorDialog = true
                        },
                        onDeleteFacility = directoryViewModel::deleteFacilityEntry,
                        onBack = {
                            directoryViewModel.navigateToSubScreen(WilayaSubScreen.DIRECTORY_HOME)
                        }
                    )
                }
            }

            WilayaSubScreen.EMERGENCY_DIRECTORY -> {
                val refName = dirState.selectedWilaya?.nameAr ?: "الجزائر"
                EmergencyDirectoryView(
                    emergencyNumbers = dirState.payload.emergencyDirectory,
                    referenceWilayaNameAr = refName,
                    onBack = {
                        directoryViewModel.navigateToSubScreen(WilayaSubScreen.DIRECTORY_HOME)
                    }
                )
            }

            WilayaSubScreen.MAP_AND_NEARBY -> {
                WilayaMapAndNearbyView(
                    uiState = dirState,
                    mergedFacilitiesProvider = directoryViewModel::mergedFacilitiesFor,
                    onSelectReferenceWilaya = directoryViewModel::setReferenceWilayaLocation,
                    onRequestGpsFix = { directoryViewModel.refreshDeviceGpsLocation(context) },
                    onOpenWilaya = directoryViewModel::openWilayaDetail,
                    onBack = {
                        directoryViewModel.navigateToSubScreen(WilayaSubScreen.DIRECTORY_HOME)
                    }
                )
            }

            WilayaSubScreen.ADMIN_DATA_MANAGEMENT -> {
                WilayaAdminManagementView(
                    uiState = dirState,
                    onSyncRemote = directoryViewModel::syncRemoteDatabase,
                    onRequestAddNew = {
                        editingFacility = null
                        editorWilayaCode = dirState.selectedWilayaCode ?: "16"
                        editorCategoryId = "admin_offices"
                        editorSubcategory = "مقر الولاية"
                        showEditorDialog = true
                    },
                    onRequestEdit = { entry ->
                        editingFacility = entry
                        editorWilayaCode = entry.wilayaCode.ifBlank { "16" }
                        editorCategoryId = entry.categoryId
                        editorSubcategory = entry.subcategory
                        showEditorDialog = true
                    },
                    onDeleteEntry = directoryViewModel::deleteFacilityEntry,
                    onExportJson = directoryViewModel::exportCentralizedJsonString,
                    onBack = {
                        directoryViewModel.navigateToSubScreen(WilayaSubScreen.DIRECTORY_HOME)
                    }
                )
            }

            WilayaSubScreen.DIRECTORY_HOME -> {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        DzGreenHeaderBar(
                            title = "دليل الولايات (69 ولاية)",
                            onBack = onBack,
                            actions = {
                                IconButton(
                                    onClick = {
                                        directoryViewModel.navigateToSubScreen(WilayaSubScreen.EMERGENCY_DIRECTORY)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Emergency,
                                        contentDescription = "أرقام الطوارئ",
                                        tint = Color(0xFFFDE047)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        directoryViewModel.navigateToSubScreen(WilayaSubScreen.MAP_AND_NEARBY)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Explore,
                                        contentDescription = "الخريطة والخدمات القريبة",
                                        tint = Color.White
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        directoryViewModel.navigateToSubScreen(WilayaSubScreen.ADMIN_DATA_MANAGEMENT)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AdminPanelSettings,
                                        contentDescription = "إدارة البيانات",
                                        tint = Color.White
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            AdaptiveBannerAdBar(placementTag = "wilayas_directory_bottom")
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        // Quick Action Strip: Map & Nearby | Emergency | Data Management
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = {
                                    directoryViewModel.navigateToSubScreen(WilayaSubScreen.MAP_AND_NEARBY)
                                },
                                modifier = Modifier.weight(1f).pressScale(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.Outlined.Map, contentDescription = null, tint = DzForestGreen, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("الخريطة والقريبة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DzForestGreen)
                                }
                            }

                            Surface(
                                onClick = {
                                    directoryViewModel.navigateToSubScreen(WilayaSubScreen.EMERGENCY_DIRECTORY)
                                },
                                modifier = Modifier.weight(1f).pressScale(),
                                shape = RoundedCornerShape(12.dp),
                                color = DzCrimsonRed.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.Outlined.Emergency, contentDescription = null, tint = DzCrimsonRed, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("أرقام الطوارئ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DzCrimsonRed)
                                }
                            }

                            Surface(
                                onClick = {
                                    directoryViewModel.navigateToSubScreen(WilayaSubScreen.ADMIN_DATA_MANAGEMENT)
                                },
                                modifier = Modifier.weight(1f).pressScale(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إدارة البيانات", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                        }

                        // Section 13: Comprehensive Arabic Search Bar
                        OutlinedTextField(
                            value = dirState.globalQuery,
                            onValueChange = directoryViewModel::onGlobalQueryChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            placeholder = {
                                Text("ابحث عن ولاية، رقم، بلدية، دائرة، مستشفى، مكتب بريد، أو مرفق...")
                            },
                            leadingIcon = {
                                Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = DzForestGreen)
                            },
                            trailingIcon = {
                                if (dirState.globalQuery.isNotEmpty()) {
                                    IconButton(onClick = { directoryViewModel.onGlobalQueryChange("") }) {
                                        Icon(imageVector = Icons.Outlined.Close, contentDescription = "مسح")
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                focusedBorderColor = DzForestGreen,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )

                        // Filter Chips + Geographic Proximity Sort
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = dirState.sortByNearest,
                                onClick = {
                                    directoryViewModel.refreshDeviceGpsLocation(context)
                                    directoryViewModel.toggleSortByNearest()
                                },
                                modifier = Modifier.pressScale(),
                                leadingIcon = {
                                    Icon(imageVector = Icons.Outlined.NearMe, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("حسب الموقع الجغرافي") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DzForestGreen,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )

                            GlobalSearchFilter.entries.forEach { f ->
                                FilterChip(
                                    selected = dirState.globalFilter == f,
                                    onClick = { directoryViewModel.onGlobalFilterChange(f) },
                                    modifier = Modifier.pressScale(),
                                    label = { Text(f.labelAr) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DzForestGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        val isSearchingGlobally = dirState.globalQuery.isNotBlank() ||
                            dirState.globalFilter != GlobalSearchFilter.ALL ||
                            dirState.sortByNearest

                        if (isSearchingGlobally) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Text(
                                        text = "نتائج البحث والتصفية (${dirState.globalHits.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                itemsIndexed(items = dirState.globalHits, key = { _, it -> it.id }) { index, hit ->
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Card(
                                            onClick = { directoryViewModel.openWilayaDetail(hit.wilayaCode) },
                                            modifier = Modifier.fillMaxWidth().pressScale(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = hit.badgeAr,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = DzForestGreen,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    hit.distanceKm?.let { km ->
                                                        Text(
                                                            text = "$km كم",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = DzForestGreen,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = hit.titleAr,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = hit.subtitleAr,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(
                                                        onClick = { directoryViewModel.openWilayaDetail(hit.wilayaCode) },
                                                        modifier = Modifier.pressScale(),
                                                        shape = RoundedCornerShape(50)
                                                    ) {
                                                        Text("فتح ملف ولاية ${hit.wilayaNameAr}")
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            openInGoogleMaps(
                                                                context = context,
                                                                lat = hit.lat,
                                                                lon = hit.lon,
                                                                labelQueryAr = "${hit.titleAr} ولاية ${hit.wilayaNameAr} الجزائر"
                                                            )
                                                        },
                                                        modifier = Modifier.pressScale(),
                                                        shape = RoundedCornerShape(50)
                                                    ) {
                                                        Text("الخريطة")
                                                    }
                                                    if (hit.phone.isNotBlank()) {
                                                        OutlinedButton(
                                                            onClick = { dialPhoneNumber(context, hit.phone) },
                                                            modifier = Modifier.pressScale(),
                                                            shape = RoundedCornerShape(50)
                                                        ) {
                                                            Text("اتصال")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if ((index + 1) % AdMobConfig.NATIVE_AD_INTERVAL == 0) {
                                            DossierNativeAdCard(
                                                placementKey = "wilayas_search_native_${index / AdMobConfig.NATIVE_AD_INTERVAL}"
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Full 69 Algerian Wilayas Directory List
                            val fullProfiles = dirState.payload.wilayas
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item(key = "last_updated_note") {
                                    Text(
                                        text = "يشمل الدليل 69 ولاية، 549 دائرة، 1,541 بلدية و3,927 مكتب بريد موثّق • آخر تحديث: ${dirState.effectiveLastUpdated}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }

                                if (fullProfiles.isNotEmpty()) {
                                    itemsIndexed(items = fullProfiles, key = { _, it -> it.code }) { index, w ->
                                        val isFav = preferences.isWilayaFavorite(w.code)
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Card(
                                                onClick = { directoryViewModel.openWilayaDetail(w.code) },
                                                modifier = Modifier.fillMaxWidth().pressScale(),
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                                                ),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = DzForestGreen,
                                                        modifier = Modifier.size(44.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = w.code,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.width(12.dp))

                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${w.code} - ${w.nameAr}",
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = "${w.dairasCount} دوائر • ${w.communesCount} بلدية • البريد: ${w.postalCode} • الهاتف: ${w.phonePrefix}",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }

                                                    IconButton(onClick = { onToggleWilayaFavorite(w.code) }) {
                                                        Icon(
                                                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                            contentDescription = "المفضلة",
                                                            tint = if (isFav) DzCrimsonRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.popOnActivate(isFav)
                                                        )
                                                    }
                                                }
                                            }
                                            if ((index + 1) % AdMobConfig.NATIVE_AD_INTERVAL == 0) {
                                                DossierNativeAdCard(
                                                    placementKey = "wilayas_list_native_${index / AdMobConfig.NATIVE_AD_INTERVAL}"
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // Fallback while loading JSON on IO thread
                                    items(items = wilayas, key = { it.code }) { w ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Text(
                                                text = "${w.code} - ${w.nameAr}",
                                                modifier = Modifier.padding(16.dp),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

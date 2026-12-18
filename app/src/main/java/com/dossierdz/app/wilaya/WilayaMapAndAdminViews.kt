package com.dossierdz.app.wilaya

import com.dossierdz.app.ui.motion.pressScale
import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dossierdz.app.data.DossierRepository
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.theme.DzForestGreen

/**
 * Section 12: Map & Nearby Services View (الخريطة والخدمات القريبة)
 */
@Composable
fun WilayaMapAndNearbyView(
    uiState: WilayaDirectoryUiState,
    mergedFacilitiesProvider: (WilayaFullProfile) -> List<DirectoryFacilityEntry>,
    onSelectReferenceWilaya: (WilayaFullProfile) -> Unit,
    onRequestGpsFix: () -> Unit,
    onOpenWilaya: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedNearbyType by remember {
        mutableStateOf(WilayaDirectoryViewModel.NEARBY_SERVICE_TYPES.first())
    }
    var searchByName by rememberSaveable { mutableStateOf("") }
    var wilayaPickerExpanded by remember { mutableStateOf(false) }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRequestGpsFix()
        }
    }

    // Compute nearest items sorted by distance from userLat/userLon
    val nearbyResults = remember(
        uiState.payload.wilayas,
        uiState.userLat,
        uiState.userLon,
        selectedNearbyType,
        searchByName,
        uiState.localAdminOverrides,
        uiState.remoteOverrides
    ) {
        val norm = DossierRepository.normalizeForSearch(searchByName)
        val items = ArrayList<GlobalDirectoryHit>()

        // Pre-filter closest 8 wilayas for fast calculation
        val closestWilayas = uiState.payload.wilayas.sortedBy {
            WilayaLocalCalculators.haversineKm(uiState.userLat, uiState.userLon, it.latitude, it.longitude)
        }.take(10)

        for (w in closestWilayas) {
            val wDist = WilayaLocalCalculators.haversineKm(uiState.userLat, uiState.userLon, w.latitude, w.longitude)
            when (selectedNearbyType.categoryMatch) {
                "post" -> {
                    w.postOffices.take(12).forEach { po ->
                        if (norm.isBlank() || DossierRepository.normalizeForSearch("${po.name} ${po.address}").contains(norm)) {
                            items.add(
                                GlobalDirectoryHit(
                                    id = "near_post_${w.code}_${po.code}_${po.name}",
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
                        }
                    }
                }
                "communes" -> {
                    w.communes.take(15).forEach { c ->
                        if (norm.isBlank() || DossierRepository.normalizeForSearch(c.name).contains(norm)) {
                            items.add(
                                GlobalDirectoryHit(
                                    id = "near_comm_${w.code}_${c.name}",
                                    wilayaCode = w.code,
                                    wilayaNameAr = w.nameAr,
                                    badgeAr = "بلدية رسمية",
                                    titleAr = "بلدية ${c.name}",
                                    subtitleAr = "دائرة ${c.daira} • ولاية ${w.nameAr} (${c.postalCode})",
                                    verified = true,
                                    lat = w.latitude,
                                    lon = w.longitude,
                                    distanceKm = wDist
                                )
                            )
                        }
                    }
                }
                else -> {
                    val facs = mergedFacilitiesProvider(w)
                    facs.filter { it.categoryId == selectedNearbyType.categoryMatch }.forEach { f ->
                        if (norm.isBlank() || DossierRepository.normalizeForSearch("${f.name} ${f.subcategory}").contains(norm)) {
                            val fLat = f.lat ?: w.latitude
                            val fLon = f.lon ?: w.longitude
                            items.add(
                                GlobalDirectoryHit(
                                    id = "near_fac_${f.id}",
                                    wilayaCode = w.code,
                                    wilayaNameAr = w.nameAr,
                                    badgeAr = f.subcategory,
                                    titleAr = f.name,
                                    subtitleAr = "${f.address.ifBlank { "ولاية ${w.nameAr}" }} (${w.nameAr})",
                                    verified = f.verified,
                                    phone = f.phone,
                                    lat = fLat,
                                    lon = fLon,
                                    distanceKm = WilayaLocalCalculators.haversineKm(uiState.userLat, uiState.userLon, fLat, fLon),
                                    facilityEntry = f
                                )
                            )
                        }
                    }
                }
            }
        }
        items.sortedBy { it.distanceKm ?: Int.MAX_VALUE }.take(40)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        DzGreenHeaderBar(
            title = "الخريطة والخدمات القريبة",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Location Banner + GPS & Reference Wilaya Controls
            item(key = "location_controls") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "الموقع الحالي المعتمد لحساب المسافة:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = uiState.userLocationLabelAr,
                            style = MaterialTheme.typography.titleMedium,
                            color = DzForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                },
                                modifier = Modifier.weight(1f).pressScale(),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                            ) {
                                Icon(imageVector = Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("موقعي GPS")
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { wilayaPickerExpanded = true },
                                    modifier = Modifier.fillMaxWidth().pressScale(),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("تغيير الولاية المرجعية")
                                }
                                DropdownMenu(
                                    expanded = wilayaPickerExpanded,
                                    onDismissRequest = { wilayaPickerExpanded = false }
                                ) {
                                    uiState.payload.wilayas.forEach { w ->
                                        DropdownMenuItem(
                                            text = { Text("${w.code} - ${w.nameAr}") },
                                            onClick = {
                                                wilayaPickerExpanded = false
                                                onSelectReferenceWilaya(w)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Interactive Map
            item(key = "interactive_map") {
                AlgeriaInteractiveMapCanvas(
                    wilayas = uiState.payload.wilayas,
                    selectedWilayaCode = null,
                    userLat = uiState.userLat,
                    userLon = uiState.userLon,
                    onSelectWilaya = onSelectReferenceWilaya
                )
            }

            // 3. All 12 Nearby Service Filter Chips + Search by Name
            item(key = "nearby_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WilayaDirectoryViewModel.NEARBY_SERVICE_TYPES.forEach { nType ->
                            FilterChip(
                                selected = selectedNearbyType.id == nType.id,
                                onClick = { selectedNearbyType = nType },
                                modifier = Modifier.pressScale(),
                                label = { Text(nType.labelAr) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DzForestGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchByName,
                        onValueChange = { searchByName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        placeholder = { Text("ابحث بالاسم ضمن ${selectedNearbyType.labelAr}...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = DzForestGreen)
                        },
                        trailingIcon = {
                            if (searchByName.isNotEmpty()) {
                                IconButton(onClick = { searchByName = "" }) {
                                    Icon(imageVector = Icons.Outlined.Close, contentDescription = "مسح")
                                }
                            }
                        }
                    )

                    // Direct live Google Maps Nearby Radar button for current coordinates
                    FilledTonalButton(
                        onClick = {
                            openInGoogleMaps(
                                context = context,
                                lat = uiState.userLat,
                                lon = uiState.userLon,
                                labelQueryAr = "${selectedNearbyType.googleMapsQueryAr} بالقرب من ${uiState.userLat},${uiState.userLon}"
                            )
                        },
                        modifier = Modifier.fillMaxWidth().pressScale(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(imageVector = Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("فتح «${selectedNearbyType.labelAr}» مباشرة في خرائط Google")
                    }
                }
            }

            // 4. Nearby Results Sorted by Distance
            items(items = nearbyResults, key = { it.id }) { hit ->
                Card(
                    onClick = { onOpenWilaya(hit.wilayaCode) },
                    modifier = Modifier.fillMaxWidth().pressScale(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DzForestGreen,
                                    fontWeight = FontWeight.ExtraBold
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
                            FilledTonalButton(
                                onClick = {
                                    openInGoogleMaps(
                                        context = context,
                                        lat = hit.lat,
                                        lon = hit.lon,
                                        labelQueryAr = "${hit.titleAr} ولاية ${hit.wilayaNameAr} الجزائر"
                                    )
                                },
                                modifier = Modifier.weight(1f).pressScale(),
                                shape = RoundedCornerShape(50)
                            ) {
                                Icon(imageVector = Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("الخريطة")
                            }
                            OutlinedButton(
                                onClick = {
                                    openGoogleMapsDirections(
                                        context = context,
                                        destLat = hit.lat,
                                        destLon = hit.lon,
                                        destQueryAr = "${hit.titleAr} ولاية ${hit.wilayaNameAr} الجزائر"
                                    )
                                },
                                modifier = Modifier.weight(1f).pressScale(),
                                shape = RoundedCornerShape(50)
                            ) {
                                Icon(imageVector = Icons.Outlined.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("الاتجاهات")
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Section 14: Administrative Data Management & Remote OTA Sync View (إدارة البيانات)
 */
@Composable
fun WilayaAdminManagementView(
    uiState: WilayaDirectoryUiState,
    onSyncRemote: (String) -> Unit,
    onRequestAddNew: () -> Unit,
    onRequestEdit: (DirectoryFacilityEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onExportJson: () -> String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var syncUrlInput by rememberSaveable(uiState.payload.remoteSyncUrl) {
        mutableStateOf(uiState.payload.remoteSyncUrl)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        DzGreenHeaderBar(
            title = "إدارة البيانات والتحديث المركزي",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Remote OTA Update Card (without new APK)
            item(key = "ota_sync_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, DzForestGreen.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "التحديث المركزي للبيانات (دون إصدار APK جديد)",
                            style = MaterialTheme.typography.titleMedium,
                            color = DzForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تاريخ آخر تحديث لقاعدة البيانات: ${uiState.effectiveLastUpdated}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = syncUrlInput,
                            onValueChange = { syncUrlInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("رابط ملف JSON المركزي للتحديثات") }
                        )
                        Button(
                            onClick = { onSyncRemote(syncUrlInput) },
                            enabled = !uiState.isSyncingRemote,
                            modifier = Modifier.fillMaxWidth().pressScale(),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                        ) {
                            Icon(imageVector = Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (uiState.isSyncingRemote) "جاري جلب التحديثات..." else "مزامنة قاعدة البيانات المركزية الآن")
                        }
                        if (uiState.syncStatusMessageAr.isNotBlank()) {
                            Text(
                                text = uiState.syncStatusMessageAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Add New Institution & Export JSON Actions
            item(key = "admin_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRequestAddNew,
                        modifier = Modifier.fillMaxWidth().pressScale(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                    ) {
                        Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إضافة مؤسسة أو مرفق عمومي جديد")
                    }

                    OutlinedButton(
                        onClick = {
                            val jsonStr = onExportJson()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "wilayas_updates.json")
                                putExtra(Intent.EXTRA_TEXT, jsonStr)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "تصدير ملف التحديث المركزي JSON"))
                        },
                        modifier = Modifier.fillMaxWidth().pressScale(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(imageVector = Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تصدير التعديلات كملف JSON للنشر المركزي")
                    }
                }
            }

            item(key = "admin_entries_header") {
                Text(
                    text = "المؤسسات والمرافق المضافة أو المعدلة (${uiState.localAdminOverrides.addedOrUpdatedEntries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(
                items = uiState.localAdminOverrides.addedOrUpdatedEntries,
                key = { it.id }
            ) { entry ->
                val wName = uiState.payload.wilayas.firstOrNull { it.code == entry.wilayaCode }?.nameAr
                    ?: entry.wilayaCode
                FacilityDirectoryCard(
                    entry = entry,
                    wilayaNameAr = wName,
                    onEdit = { onRequestEdit(entry) },
                    onDelete = { onDeleteEntry(entry.id) }
                )
            }
        }
    }
}

@Composable
fun FacilityEditorDialog(
    wilayas: List<WilayaFullProfile>,
    categories: List<DirectoryCategoryDef>,
    initialWilayaCode: String,
    initialCategoryId: String,
    initialSubcategory: String,
    editingEntry: DirectoryFacilityEntry?,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    var wilayaCode by remember { mutableStateOf(editingEntry?.wilayaCode ?: initialWilayaCode.ifBlank { "16" }) }
    var categoryId by remember { mutableStateOf(editingEntry?.categoryId ?: initialCategoryId.ifBlank { "admin_offices" }) }
    val activeCat = categories.firstOrNull { it.id == categoryId } ?: categories.firstOrNull()
    var subcategory by remember {
        mutableStateOf(
            editingEntry?.subcategory
                ?: initialSubcategory.ifBlank { activeCat?.subcategories?.firstOrNull().orEmpty() }
        )
    }

    var name by remember { mutableStateOf(editingEntry?.name.orEmpty()) }
    var address by remember { mutableStateOf(editingEntry?.address.orEmpty()) }
    var phone by remember { mutableStateOf(editingEntry?.phone.orEmpty()) }
    var email by remember { mutableStateOf(editingEntry?.email.orEmpty()) }
    var website by remember { mutableStateOf(editingEntry?.website.orEmpty()) }
    var hours by remember { mutableStateOf(editingEntry?.hours ?: "الأحد - الخميس: 08:00 - 16:30") }
    var latText by remember { mutableStateOf(editingEntry?.lat?.toString().orEmpty()) }
    var lonText by remember { mutableStateOf(editingEntry?.lon?.toString().orEmpty()) }
    var description by remember { mutableStateOf(editingEntry?.description.orEmpty()) }
    var photoUri by remember { mutableStateOf(editingEntry?.photoUri.orEmpty()) }
    var routesInfo by remember { mutableStateOf(editingEntry?.routesInfo.orEmpty()) }
    var entryFee by remember { mutableStateOf(editingEntry?.entryFee.orEmpty()) }
    var verified by remember { mutableStateOf(editingEntry?.verified ?: false) }

    var showWilayaMenu by remember { mutableStateOf(false) }
    var showCatMenu by remember { mutableStateOf(false) }
    var showSubMenu by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingEntry != null) "تعديل بيانات المؤسسة / المرفق" else "إضافة مؤسسة أو مرفق جديد",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Wilaya Selector
                Box {
                    val wLabel = wilayas.firstOrNull { it.code == wilayaCode }?.let { "${it.code} - ${it.nameAr}" } ?: wilayaCode
                    OutlinedButton(onClick = { showWilayaMenu = true }, modifier = Modifier.fillMaxWidth().pressScale()) {
                        Text("الولاية: $wLabel")
                    }
                    DropdownMenu(expanded = showWilayaMenu, onDismissRequest = { showWilayaMenu = false }) {
                        wilayas.forEach { w ->
                            DropdownMenuItem(
                                text = { Text("${w.code} - ${w.nameAr}") },
                                onClick = {
                                    wilayaCode = w.code
                                    showWilayaMenu = false
                                }
                            )
                        }
                    }
                }

                // Category Selector
                Box {
                    OutlinedButton(onClick = { showCatMenu = true }, modifier = Modifier.fillMaxWidth().pressScale()) {
                        Text("القسم: ${activeCat?.title.orEmpty()}")
                    }
                    DropdownMenu(expanded = showCatMenu, onDismissRequest = { showCatMenu = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.title) },
                                onClick = {
                                    categoryId = cat.id
                                    subcategory = cat.subcategories.firstOrNull().orEmpty()
                                    showCatMenu = false
                                }
                            )
                        }
                    }
                }

                // Subcategory Selector
                Box {
                    OutlinedButton(onClick = { showSubMenu = true }, modifier = Modifier.fillMaxWidth().pressScale()) {
                        Text("الفئة الفرعية: $subcategory")
                    }
                    DropdownMenu(expanded = showSubMenu, onDismissRequest = { showSubMenu = false }) {
                        activeCat?.subcategories?.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text(sub) },
                                onClick = {
                                    subcategory = sub
                                    showSubMenu = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المؤسسة أو المرفق *") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان الرسمي") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الهاتف الموثّق") }, singleLine = true)
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("ساعات العمل / الزيارة") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني") }, singleLine = true)
                OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("الموقع الرسمي (https://...)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = latText,
                        onValueChange = { latText = it },
                        label = { Text("خط العرض Lat") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lonText,
                        onValueChange = { lonText = it },
                        label = { Text("خط الطول Lon") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("وصف مختصر") })
                OutlinedTextField(value = routesInfo, onValueChange = { routesInfo = it }, label = { Text("خطوط النقل المتاحة (اختياري)") })
                OutlinedTextField(value = entryFee, onValueChange = { entryFee = it }, label = { Text("أسعار الدخول إن وجدت (اختياري)") })

                FilledTonalButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth().pressScale()
                ) {
                    Icon(imageVector = Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (photoUri.isBlank()) "رفع صورة للمرفق" else "تم إرفاق صورة (تغيير)")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = verified, onCheckedChange = { verified = it })
                    Text("تأشير هذه المعلومات كموثّقة من مصدر رسمي")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            editingEntry?.id,
                            wilayaCode,
                            categoryId,
                            subcategory,
                            name,
                            address,
                            phone,
                            email,
                            website,
                            hours,
                            latText,
                            lonText,
                            description,
                            photoUri,
                            routesInfo,
                            entryFee,
                            verified
                        )
                    }
                },
                modifier = Modifier.pressScale(),
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
            ) {
                Text("حفظ التحديث")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.pressScale()) {
                Text("إلغاء")
            }
        }
    )
}

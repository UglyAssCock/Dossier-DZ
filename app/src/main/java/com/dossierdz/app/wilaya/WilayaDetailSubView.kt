package com.dossierdz.app.wilaya

import com.dossierdz.app.ui.motion.pressScale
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.dossierdz.app.ads.AdaptiveBannerAdBar
import com.dossierdz.app.ads.DossierNativeAdCard
import com.dossierdz.app.data.DossierRepository
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.theme.DzCrimsonRed
import com.dossierdz.app.ui.theme.DzForestGreen

@Composable
fun WilayaDetailSubView(
    wilaya: WilayaFullProfile,
    allWilayas: List<WilayaFullProfile>,
    categories: List<DirectoryCategoryDef>,
    mergedFacilities: List<DirectoryFacilityEntry>,
    weatherState: WilayaWeatherState?,
    subcategoryStatusProvider: (String) -> SubcategoryDataStatus,
    onSelectOtherWilaya: (WilayaFullProfile) -> Unit,
    onOpenEmergency: () -> Unit,
    onRequestAddFacility: (String, String) -> Unit,
    onRequestEditFacility: (DirectoryFacilityEntry) -> Unit,
    onDeleteFacility: (String) -> Unit,
    onBack: () -> Unit
) {
    var activeTabIndex by rememberSaveable(wilaya.code) { mutableIntStateOf(0) }
    var selectedSubcategory by rememberSaveable(wilaya.code, activeTabIndex) { mutableStateOf("") }
    var localSearchQuery by rememberSaveable(wilaya.code, activeTabIndex) { mutableStateOf("") }

    val prayerTimes = remember(wilaya.code) {
        WilayaLocalCalculators.calculateAlgerianPrayerTimes(wilaya.latitude, wilaya.longitude)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        DzGreenHeaderBar(
            title = "${wilaya.code} - ولاية ${wilaya.nameAr}",
            onBack = onBack,
            actions = {
                IconButton(onClick = onOpenEmergency) {
                    Icon(
                        imageVector = Icons.Outlined.Emergency,
                        contentDescription = "أرقام الطوارئ",
                        tint = Color(0xFFFDE047)
                    )
                }
                IconButton(
                    onClick = {
                        val cat = categories.getOrNull((activeTabIndex - 1).coerceAtLeast(0))
                        val catId = cat?.id ?: "admin_offices"
                        val sub = selectedSubcategory.ifBlank { cat?.subcategories?.firstOrNull().orEmpty() }
                        onRequestAddFacility(catId, sub)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "إضافة مؤسسة أو مرفق",
                        tint = Color.White
                    )
                }
            }
        )

        // Horizontal Section Tabs (0 = معلومات عامة ومحلية, 1..N = All 10 Category Directories)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTabChip(
                label = "معلومات عامة ومحلية",
                selected = activeTabIndex == 0,
                onClick = {
                    activeTabIndex = 0
                    selectedSubcategory = ""
                    localSearchQuery = ""
                }
            )
            categories.forEachIndexed { idx, cat ->
                SectionTabChip(
                    label = cat.title,
                    selected = activeTabIndex == idx + 1,
                    onClick = {
                        activeTabIndex = idx + 1
                        selectedSubcategory = ""
                        localSearchQuery = ""
                    }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (activeTabIndex == 0) {
                WilayaGeneralAndLocalInfoContent(
                    wilaya = wilaya,
                    allWilayas = allWilayas,
                    weatherState = weatherState,
                    prayerTimes = prayerTimes,
                    onSelectOtherWilaya = onSelectOtherWilaya
                )
            } else {
                val category = categories[activeTabIndex - 1]
                WilayaCategoryDirectoryContent(
                    wilaya = wilaya,
                    category = category,
                    selectedSubcategory = selectedSubcategory,
                    onSelectSubcategory = { selectedSubcategory = it },
                    searchQuery = localSearchQuery,
                    onSearchQueryChange = { localSearchQuery = it },
                    mergedFacilities = mergedFacilities,
                    subcategoryStatusProvider = subcategoryStatusProvider,
                    onRequestAddFacility = onRequestAddFacility,
                    onRequestEditFacility = onRequestEditFacility,
                    onDeleteFacility = onDeleteFacility
                )
            }
        }

        AdaptiveBannerAdBar(placementTag = "wilaya_detail_bottom_${wilaya.code}")
    }
}

@Composable
private fun SectionTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.pressScale(),
        shape = RoundedCornerShape(50),
        color = if (selected) DzForestGreen else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) DzForestGreen else MaterialTheme.colorScheme.outline
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun WilayaGeneralAndLocalInfoContent(
    wilaya: WilayaFullProfile,
    allWilayas: List<WilayaFullProfile>,
    weatherState: WilayaWeatherState?,
    prayerTimes: PrayerTimesAr,
    onSelectOtherWilaya: (WilayaFullProfile) -> Unit
) {
    val context = LocalContext.current
    var communeSearch by rememberSaveable(wilaya.code) { mutableStateOf("") }
    var showAllCommunes by rememberSaveable(wilaya.code) { mutableStateOf(false) }

    val filteredCommunes = remember(wilaya.code, communeSearch) {
        if (communeSearch.isBlank()) {
            wilaya.communes
        } else {
            val norm = DossierRepository.normalizeForSearch(communeSearch)
            wilaya.communes.filter {
                DossierRepository.normalizeForSearch(it.name).contains(norm) ||
                    DossierRepository.normalizeForSearch(it.daira).contains(norm) ||
                    it.postalCode.contains(norm)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Interactive Wilaya Map + Open in Google Maps
        item(key = "map_card") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AlgeriaInteractiveMapCanvas(
                    wilayas = allWilayas,
                    selectedWilayaCode = wilaya.code,
                    userLat = null,
                    userLon = null,
                    onSelectWilaya = onSelectOtherWilaya
                )
                FilledTonalButton(
                    onClick = {
                        openInGoogleMaps(
                            context = context,
                            lat = wilaya.latitude,
                            lon = wilaya.longitude,
                            labelQueryAr = "ولاية ${wilaya.nameAr} الجزائر"
                        )
                    },
                    modifier = Modifier.fillMaxWidth().pressScale(),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(imageVector = Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "عرض خريطة ولاية ${wilaya.nameAr} في خرائط Google")
                }
            }
        }

        // 2. Key Statistics & Identifiers Grid Card
        item(key = "stats_card") {
            InfoSectionCard(title = "البطاقة الإدارية والجغرافية للولاية") {
                KeyValRow("اسم الولاية", wilaya.nameAr)
                KeyValRow("رقم الولاية", wilaya.code)
                KeyValRow("تاريخ إنشاء الولاية", wilaya.creationDate)
                KeyValRow("المساحة", wilaya.areaLabel)
                KeyValRow("عدد الدوائر الرسمية", "${wilaya.dairasCount} دوائر")
                KeyValRow("عدد البلديات الرسمية", "${wilaya.communesCount} بلدية")
                KeyValRow("الرمز البريدي الرئيسي", wilaya.postalCode)
                KeyValRow("الرمز الهاتفي الثابت", wilaya.phonePrefix)
                KeyValRow(
                    "المسافة من الجزائر العاصمة",
                    if (wilaya.code == "16") "0 كم (العاصمة)" else "حوالي ${wilaya.distanceFromAlgiersKm} كم (مسافة جوية مرجعية)"
                )
                KeyValRow(
                    "الولايات المجاورة",
                    wilaya.neighboringWilayas.joinToString("، ").ifBlank { "ولاية حدودية" }
                )
                KeyValRow("عدد السكان", wilaya.populationNote)
            }
        }

        // Native Ad between sections in Wilaya Directory (labeled "إعلان")
        item(key = "wilaya_section_native_ad") {
            DossierNativeAdCard(placementKey = "wilaya_between_sections_${wilaya.code}")
        }

        // 3. Weather & Prayer Times (Section 11)
        item(key = "weather_prayer") {
            InfoSectionCard(title = "الطقس وأوقات الصلاة في ولاية ${wilaya.nameAr}") {
                val weatherText = when {
                    weatherState == null || weatherState.isLoading -> "جاري التحقق من حالة الطقس المباشرة..."
                    weatherState.isOnlineData && weatherState.temperatureCelsius != null ->
                        "${weatherState.temperatureCelsius}°C • ${weatherState.conditionAr} (الرياح: ${weatherState.windSpeedKmh ?: 0.0} كم/سا)"
                    else -> weatherState.conditionAr
                }
                KeyValRow("حالة الطقس", weatherText)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "مواقيت الصلاة اليوم (حساب فلكي لإحداثيات الولاية):",
                    style = MaterialTheme.typography.labelLarge,
                    color = DzForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PrayerBadge("الفجر", prayerTimes.fajr)
                    PrayerBadge("الشروق", prayerTimes.sunrise)
                    PrayerBadge("الظهر", prayerTimes.dhuhr)
                    PrayerBadge("العصر", prayerTimes.asr)
                    PrayerBadge("المغرب", prayerTimes.maghrib)
                    PrayerBadge("العشاء", prayerTimes.isha)
                }
            }
        }

        // 4. Historical Overview, Landmarks, Products, Traditions, Dishes, Festivals, Sports
        item(key = "heritage_card") {
            InfoSectionCard(title = "التاريخ والتراث والمعالم والاقتصاد المحلي") {
                KeyValRow("نبذة تاريخية", wilaya.historicalOverview)
                BulletGroupAr("أهم المعالم التاريخية", wilaya.landmarks)
                BulletGroupAr("المعالم الطبيعية", wilaya.naturalLandmarks)
                BulletGroupAr("أهم المنتجات المحلية", wilaya.localProducts)
                BulletGroupAr("الصناعات المحلية", wilaya.localIndustries)
                BulletGroupAr("العادات والتقاليد", wilaya.traditions)
                BulletGroupAr("الأكلات التقليدية", wilaya.traditionalDishes)
                BulletGroupAr("المهرجانات والمناسبات الثقافية", wilaya.localFestivals)
                BulletGroupAr("الأنشطة وأهم الأندية الرياضية", wilaya.sportsClubs)
                BulletGroupAr("أهم المؤسسات الاقتصادية", wilaya.majorEconomicInstitutions)
            }
        }

        // 5. Complete Official List of Daïras (قائمة الدوائر)
        item(key = "dairas_card") {
            InfoSectionCard(title = "قائمة الدوائر الرسمية (${wilaya.dairasCount} دائرة)") {
                Text(
                    text = wilaya.dairas.joinToString(" • "),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 6. Complete Searchable List of Official Communes (قائمة البلديات)
        item(key = "communes_header") {
            InfoSectionCard(title = "قائمة البلديات الرسمية (${wilaya.communesCount} بلدية)") {
                OutlinedTextField(
                    value = communeSearch,
                    onValueChange = { communeSearch = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    placeholder = { Text("ابحث عن بلدية أو دائرة أو رمز بريدي...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = DzForestGreen)
                    },
                    trailingIcon = {
                        if (communeSearch.isNotEmpty()) {
                            IconButton(onClick = { communeSearch = "" }) {
                                Icon(imageVector = Icons.Outlined.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DzForestGreen
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                val previewList = if (showAllCommunes || communeSearch.isNotBlank()) {
                    filteredCommunes
                } else {
                    filteredCommunes.take(12)
                }

                previewList.forEach { c ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "بلدية ${c.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "دائرة ${c.daira} • الرمز البريدي: ${c.postalCode}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                openInGoogleMaps(
                                    context = context,
                                    lat = null,
                                    lon = null,
                                    labelQueryAr = "بلدية ${c.name} ولاية ${wilaya.nameAr} الجزائر"
                                )
                            },
                            modifier = Modifier.pressScale(),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text("الخريطة")
                        }
                    }
                }

                if (!showAllCommunes && communeSearch.isBlank() && filteredCommunes.size > 12) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FilledTonalButton(
                        onClick = { showAllCommunes = true },
                        modifier = Modifier.fillMaxWidth().pressScale(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("عرض جميع البلديات (${filteredCommunes.size} بلدية)")
                    }
                }
            }
        }
    }
}

@Composable
private fun WilayaCategoryDirectoryContent(
    wilaya: WilayaFullProfile,
    category: DirectoryCategoryDef,
    selectedSubcategory: String,
    onSelectSubcategory: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    mergedFacilities: List<DirectoryFacilityEntry>,
    subcategoryStatusProvider: (String) -> SubcategoryDataStatus,
    onRequestAddFacility: (String, String) -> Unit,
    onRequestEditFacility: (DirectoryFacilityEntry) -> Unit,
    onDeleteFacility: (String) -> Unit
) {
    val context = LocalContext.current
    val normQuery = DossierRepository.normalizeForSearch(searchQuery)

    val visibleSubcategories = remember(category.id, selectedSubcategory, normQuery) {
        val base = if (selectedSubcategory.isBlank()) {
            category.subcategories
        } else {
            listOf(selectedSubcategory)
        }
        if (normQuery.isBlank()) base else base.filter { sub ->
            val subMatch = DossierRepository.normalizeForSearch(sub).contains(normQuery)
            val entryMatch = mergedFacilities.any {
                it.categoryId == category.id && it.subcategory == sub &&
                    DossierRepository.normalizeForSearch("${it.name} ${it.address} ${it.description}").contains(normQuery)
            }
            subMatch || entryMatch || (sub == "مديرية البريد والاتصالات" && wilaya.postOffices.any {
                DossierRepository.normalizeForSearch("${it.name} ${it.address} ${it.code}").contains(normQuery)
            })
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search inside category
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            singleLine = true,
            shape = RoundedCornerShape(50),
            placeholder = { Text("ابحث في ${category.title}...") },
            leadingIcon = {
                Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = DzForestGreen)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Outlined.Close, contentDescription = "مسح")
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DzForestGreen)
        )

        // Subcategory Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedSubcategory.isBlank(),
                onClick = { onSelectSubcategory("") },
                modifier = Modifier.pressScale(),
                label = { Text("الكل (${category.subcategories.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DzForestGreen,
                    selectedLabelColor = Color.White
                )
            )
            category.subcategories.forEach { sub ->
                FilterChip(
                    selected = selectedSubcategory == sub,
                    onClick = {
                        onSelectSubcategory(if (selectedSubcategory == sub) "" else sub)
                    },
                    modifier = Modifier.pressScale(),
                    label = { Text(sub) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DzForestGreen,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = visibleSubcategories, key = { it }) { sub ->
                val status = subcategoryStatusProvider(sub)
                val matchingEntries = mergedFacilities.filter {
                    it.categoryId == category.id && it.subcategory == sub &&
                        (normQuery.isBlank() || DossierRepository.normalizeForSearch("${it.name} ${it.address}").contains(normQuery))
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (status != SubcategoryDataStatus.SERVICE_UNAVAILABLE_IN_WILAYA) {
                            OutlinedButton(
                                onClick = { onRequestAddFacility(category.id, sub) },
                                modifier = Modifier.pressScale(),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(imageVector = Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إضافة", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    when {
                        // 1. Official Daïras directory
                        sub == "الدوائر" -> {
                            InfoSectionCard(title = "مقرات الدوائر الرسمية (${wilaya.dairasCount})") {
                                wilaya.dairas.forEach { d ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("مقر دائرة $d", fontWeight = FontWeight.SemiBold)
                                        OutlinedButton(
                                            onClick = {
                                                openInGoogleMaps(context, null, null, "مقر دائرة $d ولاية ${wilaya.nameAr}")
                                            },
                                            modifier = Modifier.pressScale(),
                                            shape = RoundedCornerShape(50)
                                        ) { Text("الخريطة") }
                                    }
                                }
                            }
                        }

                        // 2. Official APC Municipalities directory
                        sub == "البلديات" -> {
                            InfoSectionCard(title = "مقرات البلديات الرسمية (${wilaya.communesCount} بلدية)") {
                                wilaya.communes.take(15).forEach { c ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("بلدية ${c.name} (${c.postalCode})", fontWeight = FontWeight.SemiBold)
                                        OutlinedButton(
                                            onClick = {
                                                openInGoogleMaps(context, null, null, "بلدية ${c.name} ولاية ${wilaya.nameAr}")
                                            },
                                            modifier = Modifier.pressScale(),
                                            shape = RoundedCornerShape(50)
                                        ) { Text("الخريطة") }
                                    }
                                }
                            }
                        }

                        // 3. Official Algérie Poste Offices
                        sub == "مديرية البريد والاتصالات" -> {
                            val posts = wilaya.postOffices.filter {
                                normQuery.isBlank() || DossierRepository.normalizeForSearch("${it.name} ${it.address} ${it.code}").contains(normQuery)
                            }
                            InfoSectionCard(title = "مكاتب بريد الجزائر الرسمية بالولاية (${posts.size} مكتب موثّق)") {
                                posts.take(20).forEach { po ->
                                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                        Text(
                                            text = "${po.name} — الرمز البريدي: ${po.code}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "العنوان الرسمي: ${po.address}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Explicitly Unavailable Service in this Wilaya (Requirement 6!)
                        status == SubcategoryDataStatus.SERVICE_UNAVAILABLE_IN_WILAYA -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Block,
                                        contentDescription = null,
                                        tint = DzCrimsonRed
                                    )
                                    Column {
                                        Text(
                                            text = "خدمة غير متوفرة في ولاية ${wilaya.nameAr}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "هذا الصنف ($sub) غير متواجد هيكلياً أو جغرافياً في هذه الولاية حالياً.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // 5. Verified / Admin-added entries exist
                        matchingEntries.isNotEmpty() -> {
                            matchingEntries.forEach { entry ->
                                FacilityDirectoryCard(
                                    entry = entry,
                                    wilayaNameAr = wilaya.nameAr,
                                    onEdit = { onRequestEditFacility(entry) },
                                    onDelete = { onDeleteFacility(entry.id) }
                                )
                            }
                        }

                        // 6. Service exists in the Wilaya, but detailed street/phone data is not yet entered (Requirement 4, 5, 6!)
                        else -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = DzForestGreen
                                        )
                                        Text(
                                            text = "البيانات التفصيلية قيد التحديث الرسمي",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "حفاظاً على المصداقية، لا يعرض التطبيق عناوين أو أرقام هواتف غير موثّقة لـ «$sub» بولاية ${wilaya.nameAr}. يمكنك البحث المباشر في خرائط Google أو إضافة مؤسسة موثّقة.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                openInGoogleMaps(
                                                    context = context,
                                                    lat = wilaya.latitude,
                                                    lon = wilaya.longitude,
                                                    labelQueryAr = "$sub ولاية ${wilaya.nameAr} الجزائر"
                                                )
                                            },
                                            modifier = Modifier.weight(1f).pressScale(),
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                                        ) {
                                            Icon(imageVector = Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("فتح في خرائط Google")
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

@Composable
private fun InfoSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = DzForestGreen,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun KeyValRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value.ifBlank { "غير متوفر حالياً" },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BulletGroupAr(title: String, items: List<String>) {
    if (items.isEmpty()) return
    Column(modifier = Modifier.padding(top = 4.dp)) {
        Text(
            text = "$title:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        items.forEach { item ->
            Text(
                text = "• $item",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PrayerBadge(name: String, time: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = DzForestGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = time,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

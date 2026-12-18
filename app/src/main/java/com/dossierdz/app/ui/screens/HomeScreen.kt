package com.dossierdz.app.ui.screens

import com.dossierdz.app.ui.motion.rememberEntranceStagger
import com.dossierdz.app.ui.motion.staggerEnter
import com.dossierdz.app.ui.motion.pressScale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dossierdz.app.R
import com.dossierdz.app.ads.AdMobConfig
import com.dossierdz.app.ads.DossierNativeAdCard
import com.dossierdz.app.data.AppLanguage
import com.dossierdz.app.data.ArtworkKind
import com.dossierdz.app.data.Dossier
import com.dossierdz.app.data.UserPreferencesState
import com.dossierdz.app.ui.components.ArtworkIllustration
import com.dossierdz.app.ui.components.DossierRowCard
import com.dossierdz.app.ui.components.GreenUpdatesBannerCard
import com.dossierdz.app.ui.components.LanguageSwitcherChip
import com.dossierdz.app.ui.localization.LocalAppStrings
import com.dossierdz.app.ui.theme.DzCrimsonRed
import com.dossierdz.app.ui.theme.DzForestGreen
import com.dossierdz.app.ui.theme.DzMintTileDark
import com.dossierdz.app.ui.theme.DzMintTileLight
import com.dossierdz.app.ui.theme.DzMintTileTextDark
import com.dossierdz.app.ui.theme.DzMintTileTextLight
import com.dossierdz.app.ui.theme.DzSkyTileDark
import com.dossierdz.app.ui.theme.DzSkyTileLight
import com.dossierdz.app.ui.theme.DzSkyTileTextDark
import com.dossierdz.app.ui.theme.DzSkyTileTextLight

private data class QuickDocItem(
    val dossierId: String,
    val label: String,
    val artwork: ArtworkKind
)

@Composable
fun HomeScreen(
    dossiers: List<Dossier>,
    totalDossiersCount: Int,
    preferences: UserPreferencesState,
    onOpenSearch: () -> Unit,
    onOpenCategories: () -> Unit,
    onDossierClick: (String) -> Unit,
    onOpenPortals: () -> Unit,
    onOpenWilayas: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isDark = preferences.isDarkMode

    val quickDocs = listOf(
        QuickDocItem("biometric_passport", strings.quickPassport, ArtworkKind.PASSPORT),
        QuickDocItem("cnibe_national_id", strings.quickNationalId, ArtworkKind.ID_CARD),
        QuickDocItem("housing_aadl_3", strings.quickHousing, ArtworkKind.HOUSE),
        QuickDocItem("unemployment_grant_minha", strings.quickWork, ArtworkKind.BRIEFCASE)
    )

    val stagger = rememberEntranceStagger("home")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Scenic Hero Header + Floating Search Bar (matching top-left mockup screen)
        item(key = "hero_header") {
            HomeScenicHeroSection(
                isDark = isDark,
                currentLanguage = preferences.language,
                onSelectLanguage = onSelectLanguage,
                onOpenDisclaimer = onOpenDisclaimer,
                onOpenSearch = onOpenSearch
            )
        }

        // 2. Green Gradient Updates & Independent Guide Banner
        item(key = "updates_banner") {
            GreenUpdatesBannerCard(
                title = strings.latestUpdatesTitle,
                subtitle = strings.latestUpdatesSubtitle,
                onClick = onOpenDisclaimer,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .staggerEnter(stagger, 1)
            )
        }

        // 3. أكثر الوثائق طلباً (Most Requested Documents — 4 Quick-Access Tiles)
        item(key = "most_requested") {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .staggerEnter(stagger, 2)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFF97316),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.mostRequestedTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    quickDocs.forEach { item ->
                        Card(
                            onClick = { onDossierClick(item.dossierId) },
                            modifier = Modifier.weight(1f).pressScale(),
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
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ArtworkIllustration(kind = item.artwork, size = 46.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. خدمات مهمة (Important Services — E-Gov Portals + 69 Wilayas Directory)
        item(key = "important_services") {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .staggerEnter(stagger, 3)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.importantServicesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mint E-Government Portals Card
                    Card(
                        onClick = onOpenPortals,
                        modifier = Modifier
                            .weight(1f)
                            .height(118.dp)
                            .pressScale(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) DzMintTileDark else DzMintTileLight
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = if (isDark) 0.14f else 0.65f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Computer,
                                        contentDescription = null,
                                        tint = if (isDark) DzMintTileTextDark else DzForestGreen
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.eGovServicesCardTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isDark) DzMintTileTextDark else DzMintTileTextLight,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // Sky-Blue 69 Wilayas Directory Card
                    Card(
                        onClick = onOpenWilayas,
                        modifier = Modifier
                            .weight(1f)
                            .height(118.dp)
                            .pressScale(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) DzSkyTileDark else DzSkyTileLight
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = if (isDark) 0.14f else 0.65f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = DzCrimsonRed
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.wilayasDirectoryCardTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isDark) DzSkyTileTextDark else DzSkyTileTextLight,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // Native Ad between main Home sections (labeled "إعلان")
        item(key = "home_mid_native_ad") {
            DossierNativeAdCard(
                placementKey = "home_mid_section",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 5. Featured Administrative Procedures + Browse All 304 Button
        item(key = "all_dossiers_heading") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.allDossiersSectionTitle} ($totalDossiersCount)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onOpenCategories,
                    modifier = Modifier.pressScale(),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${strings.navCategories} (15)",
                        style = MaterialTheme.typography.labelMedium,
                        color = DzForestGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        itemsIndexed(
            items = dossiers,
            key = { _, it -> it.id }
        ) { index, dossier ->
            Column(
                modifier = Modifier.staggerEnter(stagger, index + 4),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DossierRowCard(
                    dossier = dossier,
                    checkedDocsCount = preferences.checkedCountForDossier(dossier),
                    onClick = { onDossierClick(dossier.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                if ((index + 1) % AdMobConfig.NATIVE_AD_INTERVAL == 0) {
                    DossierNativeAdCard(
                        placementKey = "home_dossier_native_${index / AdMobConfig.NATIVE_AD_INTERVAL}",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        item(key = "browse_all_cta") {
            Surface(
                onClick = onOpenSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .pressScale(),
                shape = RoundedCornerShape(50),
                color = DzForestGreen
            ) {
                Text(
                    text = "${strings.navSearch} • ${strings.allDossiersSectionTitle} ($totalDossiersCount)",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeScenicHeroSection(
    isDark: Boolean,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenDisclaimer: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val strings = LocalAppStrings.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF0A3D22),
                            Color(0xFF102A1E),
                            MaterialTheme.colorScheme.background
                        )
                    } else {
                        listOf(
                            Color(0xFFCDE5FA),
                            Color(0xFFE8F3FA),
                            MaterialTheme.colorScheme.background
                        )
                    }
                )
            )
    ) {
        // Scenic Algerian Flag Wave + Maqam Echahid Monument Silhouette
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
        ) {
            val w = size.width
            val h = size.height

            // Top-right / top-left waving Algerian green ribbon
            val greenWave = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.42f, 0f)
                cubicTo(w * 0.28f, h * 0.22f, w * 0.16f, h * 0.36f, 0f, h * 0.56f)
                close()
            }
            drawPath(
                path = greenWave,
                color = Color(0xFF0A7D3E).copy(alpha = if (isDark) 0.45f else 0.78f)
            )

            // Red accent ribbon edge
            val redRibbon = Path().apply {
                moveTo(w * 0.42f, 0f)
                lineTo(w * 0.48f, 0f)
                cubicTo(w * 0.33f, h * 0.22f, w * 0.20f, h * 0.38f, 0f, h * 0.60f)
                lineTo(0f, h * 0.55f)
                close()
            }
            drawPath(
                path = redRibbon,
                color = Color(0xFFD91E2A).copy(alpha = if (isDark) 0.50f else 0.72f)
            )

            // Subtle Maqam Echahid monument silhouette on right side
            val monumentColor = if (isDark) {
                Color(0xFFE2E8F0).copy(alpha = 0.12f)
            } else {
                Color(0xFFC2A887).copy(alpha = 0.34f)
            }
            val leftFin = Path().apply {
                moveTo(w * 0.80f, h * 0.78f)
                quadraticTo(w * 0.84f, h * 0.45f, w * 0.86f, h * 0.18f)
                lineTo(w * 0.88f, h * 0.18f)
                quadraticTo(w * 0.87f, h * 0.48f, w * 0.85f, h * 0.78f)
                close()
            }
            val rightFin = Path().apply {
                moveTo(w * 0.94f, h * 0.78f)
                quadraticTo(w * 0.90f, h * 0.45f, w * 0.88f, h * 0.18f)
                lineTo(w * 0.86f, h * 0.18f)
                quadraticTo(w * 0.88f, h * 0.48f, w * 0.89f, h * 0.78f)
                close()
            }
            drawPath(leftFin, monumentColor)
            drawPath(rightFin, monumentColor)
            drawCircle(
                color = monumentColor,
                radius = w * 0.012f,
                center = Offset(w * 0.87f, h * 0.15f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top utility row: Language chip + Notification/Disclaimer bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageSwitcherChip(
                    currentLanguage = currentLanguage,
                    onLanguageSelected = onSelectLanguage
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                ) {
                    IconButton(
                        onClick = onOpenDisclaimer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = strings.disclaimerScreenTitle,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Center App Logo Emblem
            Image(
                painter = painterResource(id = R.drawable.dossier_dz_logo),
                contentDescription = strings.appName,
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Brand Title: "Dossier" (Green) + "DZ" (Crimson Red) matching mockup
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = if (isDark) Color(0xFF4ADE80) else DzForestGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("Dossier ")
                    }
                    withStyle(
                        SpanStyle(
                            color = DzCrimsonRed,
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("DZ")
                    }
                },
                fontSize = 27.sp
            )

            Text(
                text = strings.heroSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Pill Search Bar matching mockup ("ابحث عن وثيقة أو إجراء...")
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale()
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenSearch),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.homeSearchPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = DzForestGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

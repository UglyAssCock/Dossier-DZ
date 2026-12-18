package com.dossierdz.app.ui.screens

import com.dossierdz.app.ui.motion.pressScale
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dossierdz.app.data.Dossier
import com.dossierdz.app.data.UserPreferencesState
import com.dossierdz.app.data.Wilaya
import com.dossierdz.app.ui.components.DossierRowCard
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.localization.LocalAppLanguage
import com.dossierdz.app.ui.localization.LocalAppStrings
import com.dossierdz.app.ui.theme.DzCrimsonRed
import com.dossierdz.app.ui.theme.DzForestGreen

@Composable
fun FavoritesScreen(
    favoriteDossiers: List<Dossier>,
    favoriteWilayas: List<Wilaya>,
    preferences: UserPreferencesState,
    onDossierClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleWilayaFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }

    val segments = listOf(
        strings.favTabDocuments,
        strings.favTabProcedures,
        strings.favTabWilayas
    )

    Column(modifier = modifier.fillMaxSize()) {
        DzGreenHeaderBar(
            title = strings.favoritesHeaderTitle,
            leadingContent = {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        )

        // 3-Segment Pill Selector matching mockup: الوثائق | الإجراءات | الولايات
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                segments.forEachIndexed { index, label ->
                    val active = selectedSegment == index
                    Surface(
                        onClick = { selectedSegment = index },
                        modifier = Modifier.weight(1f).pressScale(),
                        shape = RoundedCornerShape(50),
                        color = if (active) DzForestGreen else Color.Transparent
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if (selectedSegment == 2) {
            // Favorite Wilayas List
            if (favoriteWilayas.isEmpty()) {
                FavoritesEmptyView(
                    title = strings.favoritesEmptyTitle,
                    subtitle = strings.favoritesEmptySubtitle
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = favoriteWilayas, key = { it.code }) { wilaya ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = null,
                                            tint = DzCrimsonRed
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = wilaya.displayName(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onToggleWilayaFavorite(wilaya.code) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = strings.removeFromFavorites,
                                        tint = DzCrimsonRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Favorite Documents / Procedures List with red delete button matching mockup
            val displayedDossiers = if (selectedSegment == 1) {
                favoriteDossiers.filter { preferences.checkedCountForDossier(it) > 0 }
                    .ifEmpty { favoriteDossiers }
            } else {
                favoriteDossiers
            }

            if (displayedDossiers.isEmpty()) {
                FavoritesEmptyView(
                    title = strings.favoritesEmptyTitle,
                    subtitle = strings.favoritesEmptySubtitle
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = displayedDossiers,
                        key = { it.id }
                    ) { dossier ->
                        DossierRowCard(
                            dossier = dossier,
                            checkedDocsCount = preferences.checkedCountForDossier(dossier),
                            onClick = { onDossierClick(dossier.id) },
                            trailingAction = {
                                IconButton(onClick = { onToggleFavorite(dossier.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = strings.removeFromFavorites,
                                        tint = DzCrimsonRed
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesEmptyView(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = DzForestGreen,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

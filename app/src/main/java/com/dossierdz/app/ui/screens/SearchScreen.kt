package com.dossierdz.app.ui.screens

import com.dossierdz.app.ui.motion.rememberEntranceStagger
import com.dossierdz.app.ui.motion.staggerEnter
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dossierdz.app.ads.AdMobConfig
import com.dossierdz.app.ads.DossierNativeAdCard
import com.dossierdz.app.data.CategoryTile
import com.dossierdz.app.data.Dossier
import com.dossierdz.app.data.UserPreferencesState
import com.dossierdz.app.ui.components.DossierRowCard
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.localization.LocalAppLanguage
import com.dossierdz.app.ui.localization.LocalAppStrings
import com.dossierdz.app.ui.theme.DzForestGreen

@Composable
fun SearchScreen(
    dossiers: List<Dossier>,
    categories: List<CategoryTile>,
    searchQuery: String,
    selectedCategoryId: String?,
    sortByLowestFees: Boolean,
    preferences: UserPreferencesState,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSelectCategoryFilter: (String?) -> Unit,
    onToggleSortOrder: () -> Unit,
    onOpenWilayas: () -> Unit,
    onDossierClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val activeCategoryTitle = categories
        .firstOrNull { it.id == selectedCategoryId }
        ?.title
        ?.get(language)
        ?: strings.filterAllCategories

    Column(modifier = modifier.fillMaxSize()) {
        DzGreenHeaderBar(title = strings.searchHeaderTitle)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Pill Search Input matching "نتائج البحث" mockup
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(50),
                placeholder = {
                    Text(
                        text = strings.searchPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = DzForestGreen
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = onClearSearch) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.clearSearch
                            )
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

            Spacer(modifier = Modifier.height(10.dp))

            // 3 Filter Pills Row matching mockup: جميع الولايات | جميع الفئات | الأحدث
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterDropdownPill(
                    label = strings.filterAllWilayas,
                    isActive = false,
                    onClick = onOpenWilayas,
                    modifier = Modifier.weight(1f)
                )

                Box(modifier = Modifier.weight(1.15f)) {
                    FilterDropdownPill(
                        label = activeCategoryTitle,
                        isActive = selectedCategoryId != null,
                        onClick = { categoryMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    )

                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = strings.filterAllCategories,
                                    fontWeight = if (selectedCategoryId == null) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                categoryMenuExpanded = false
                                onSelectCategoryFilter(null)
                            }
                        )
                        categories.filterNot { it.opensPortals }.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = cat.title.get(language),
                                        fontWeight = if (selectedCategoryId == cat.id) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    categoryMenuExpanded = false
                                    onSelectCategoryFilter(cat.id)
                                }
                            )
                        }
                    }
                }

                FilterDropdownPill(
                    label = if (sortByLowestFees) strings.filterFeesLow else strings.filterLatest,
                    isActive = sortByLowestFees,
                    onClick = onToggleSortOrder,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }

        if (dossiers.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.SearchOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.noSearchResultsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.noSearchResultsSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val stagger = rememberEntranceStagger("search")
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(
                    items = dossiers,
                    key = { _, it -> it.id }
                ) { index, dossier ->
                    Column(
                        modifier = Modifier.staggerEnter(stagger, index),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DossierRowCard(
                            dossier = dossier,
                            checkedDocsCount = preferences.checkedCountForDossier(dossier),
                            onClick = { onDossierClick(dossier.id) }
                        )
                        if ((index + 1) % AdMobConfig.NATIVE_AD_INTERVAL == 0) {
                            DossierNativeAdCard(
                                placementKey = "search_native_${selectedCategoryId.orEmpty()}_${index / AdMobConfig.NATIVE_AD_INTERVAL}"
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun FilterDropdownPill(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.pressScale(),
        shape = RoundedCornerShape(50),
        color = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Outlined.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

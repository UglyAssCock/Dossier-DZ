package com.dossierdz.app.ui.screens

import com.dossierdz.app.ui.motion.pressScale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dossierdz.app.data.OfficialPortal
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.components.GreenUpdatesBannerCard
import com.dossierdz.app.ui.components.openExternalUrl
import com.dossierdz.app.ui.localization.LocalAppLanguage
import com.dossierdz.app.ui.localization.LocalAppStrings
import com.dossierdz.app.ui.theme.DzForestGreen

@Composable
fun PortalsScreen(
    portals: List<OfficialPortal>,
    onBack: () -> Unit,
    onOpenDisclaimer: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    val primaryPortals = portals.filter { it.isPrimary }
    val additionalPortals = portals.filterNot { it.isPrimary }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DzGreenHeaderBar(
                title = strings.portalsScreenTitle,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "subtitle") {
                Text(
                    text = strings.portalsScreenSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item(key = "primary_header") {
                Text(
                    text = strings.primaryPortalsSection,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            items(items = primaryPortals, key = { it.id }) { portal ->
                PortalItemCard(
                    portal = portal,
                    emphasize = true,
                    onOpen = {
                        openExternalUrl(
                            context = context,
                            url = portal.url,
                            fallbackErrorMessage = strings.browserErrorToast
                        )
                    }
                )
            }

            if (additionalPortals.isNotEmpty()) {
                item(key = "additional_header") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.additionalPortalsSection,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(items = additionalPortals, key = { it.id }) { portal ->
                    PortalItemCard(
                        portal = portal,
                        emphasize = false,
                        onOpen = {
                            openExternalUrl(
                                context = context,
                                url = portal.url,
                                fallbackErrorMessage = strings.browserErrorToast
                            )
                        }
                    )
                }
            }

            item(key = "disclaimer_card") {
                GreenUpdatesBannerCard(
                    title = strings.disclaimerBannerTitle,
                    subtitle = strings.disclaimerBannerShort,
                    onClick = onOpenDisclaimer
                )
            }
        }
    }
}

@Composable
private fun PortalItemCard(
    portal: OfficialPortal,
    emphasize: Boolean,
    onOpen: () -> Unit
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (emphasize) DzForestGreen.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (emphasize) Icons.Outlined.Verified else Icons.Outlined.Language,
                    contentDescription = null,
                    tint = DzForestGreen,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = portal.authority.get(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = portal.title.get(language),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = portal.description.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = portal.url,
                style = MaterialTheme.typography.labelLarge,
                color = DzForestGreen,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (emphasize) {
                Button(
                    onClick = onOpen,
                    modifier = Modifier.fillMaxWidth().pressScale(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DzForestGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = strings.openInBrowser, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onOpen,
                    modifier = Modifier.fillMaxWidth().pressScale(),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(text = strings.openInBrowser, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

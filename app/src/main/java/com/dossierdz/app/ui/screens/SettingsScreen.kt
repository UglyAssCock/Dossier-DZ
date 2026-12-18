package com.dossierdz.app.ui.screens

import com.dossierdz.app.ui.motion.pressScale
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dossierdz.app.data.AppLanguage
import com.dossierdz.app.data.UserPreferencesState
import com.dossierdz.app.ui.components.DzGreenHeaderBar
import com.dossierdz.app.ui.components.openExternalUrl
import com.dossierdz.app.ui.localization.AppStrings
import com.dossierdz.app.ui.localization.LocalAppStrings
import com.dossierdz.app.ui.theme.DzForestGreen

@Composable
fun SettingsScreen(
    preferences: UserPreferencesState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenPortals: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(text = strings.languageRowLabel) },
            text = {
                Column {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = preferences.language == lang,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${lang.nativeLabel} (${if (lang.isRtl) "RTL" else "LTR"})",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (preferences.language == lang) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }, modifier = Modifier.pressScale()) {
                    Text(text = strings.closeButton)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(text = strings.privacySummaryDialogTitle) },
            text = { Text(text = strings.privacySummaryDialogBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showPrivacyDialog = false
                        openExternalUrl(
                            context = context,
                            url = AppStrings.PRIVACY_POLICY_URL,
                            fallbackErrorMessage = strings.browserErrorToast
                        )
                    },
                    modifier = Modifier.pressScale(),
                    colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                ) {
                    Text(text = strings.openExternalPrivacyPolicy)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrivacyDialog = false }, modifier = Modifier.pressScale()) {
                    Text(text = strings.closeButton)
                }
            }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text(text = strings.termsDialogTitle) },
            text = { Text(text = strings.termsDialogBody) },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }, modifier = Modifier.pressScale()) {
                    Text(text = strings.closeButton)
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        DzGreenHeaderBar(
            title = strings.profileHeaderTitle,
            leadingContent = {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Guest User Profile Header matching mockup
            item(key = "guest_avatar_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFD6E9FF),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = Color(0xFF3B82F6),
                                modifier = Modifier.size(52.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.guestUserTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = strings.guestUserSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Main Settings & Legal List Card matching mockup rows
            item(key = "settings_list_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 1. Language Switcher Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.Language,
                            label = strings.languageRowLabel,
                            onClick = { showLanguageDialog = true },
                            trailing = {
                                Text(
                                    text = preferences.language.nativeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DzForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // 2. Dark Mode Switch Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.DarkMode,
                            label = strings.darkModeRowLabel,
                            onClick = { onToggleDarkMode(!preferences.isDarkMode) },
                            trailing = {
                                Switch(
                                    checked = preferences.isDarkMode,
                                    onCheckedChange = onToggleDarkMode,
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = DzForestGreen
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // 3. Notifications Switch Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.Notifications,
                            label = strings.notificationsRowLabel,
                            onClick = { onToggleNotifications(!preferences.notificationsEnabled) },
                            trailing = {
                                Switch(
                                    checked = preferences.notificationsEnabled,
                                    onCheckedChange = onToggleNotifications,
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = DzForestGreen
                                    )
                                )
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // 4. Official Portals Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.Public,
                            label = strings.officialPortalsRowLabel,
                            onClick = onOpenPortals
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // 5. Favorites Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.FavoriteBorder,
                            label = strings.favoritesRowLabel,
                            onClick = onOpenFavorites
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // 6. About & Disclaimer (AR / FR / EN) Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.Info,
                            label = strings.aboutAndDisclaimerRowLabel,
                            onClick = onOpenDisclaimer
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // 7. Privacy Policy Link Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.Shield,
                            label = strings.privacyPolicyRowLabel,
                            onClick = { showPrivacyDialog = true },
                            trailing = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    tint = DzForestGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        // 8. Terms of Use Row
                        ProfileMenuRow(
                            icon = Icons.Outlined.Description,
                            label = strings.termsOfUseRowLabel,
                            onClick = { showTermsDialog = true }
                        )
                    }
                }
            }

            item(key = "version_footer") {
                Text(
                    text = strings.versionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF1E3A5F),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

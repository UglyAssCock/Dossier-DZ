package com.dossierdz.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dossierdz.app.ui.components.LanguageSwitcherChip
import com.dossierdz.app.ui.localization.LocalAppStrings
import com.dossierdz.app.ui.screens.DisclaimerScreen
import com.dossierdz.app.ui.screens.DossierDetailScreen
import com.dossierdz.app.ui.screens.FavoritesScreen
import com.dossierdz.app.ui.screens.HomeScreen
import com.dossierdz.app.ui.screens.PortalsScreen
import com.dossierdz.app.ui.screens.SettingsScreen
import com.dossierdz.app.ui.theme.DossierDzTheme

private object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val PORTALS = "portals"
    const val SETTINGS = "settings"
    const val DISCLAIMER = "disclaimer"
    const val DETAIL = "detail/{dossierId}"

    fun detail(dossierId: String): String = "detail/$dossierId"
}

private data class TopLevelTab(
    val route: String,
    val labelSelector: @Composable () -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DossierDzRoot(
    viewModel: DossierViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DossierDzTheme(
        darkTheme = uiState.preferences.isDarkMode,
        language = uiState.preferences.language
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val strings = LocalAppStrings.current

        val tabs = listOf(
            TopLevelTab(
                route = Routes.HOME,
                labelSelector = { LocalAppStrings.current.navDossiers },
                selectedIcon = Icons.Filled.Folder,
                unselectedIcon = Icons.Outlined.Folder
            ),
            TopLevelTab(
                route = Routes.FAVORITES,
                labelSelector = { LocalAppStrings.current.navFavorites },
                selectedIcon = Icons.Filled.Star,
                unselectedIcon = Icons.Outlined.StarOutline
            ),
            TopLevelTab(
                route = Routes.PORTALS,
                labelSelector = { LocalAppStrings.current.navPortals },
                selectedIcon = Icons.Filled.Language,
                unselectedIcon = Icons.Outlined.Language
            ),
            TopLevelTab(
                route = Routes.SETTINGS,
                labelSelector = { LocalAppStrings.current.navSettings },
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings
            )
        )

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.HOME) {
                MainTabScaffold(
                    title = strings.appName,
                    subtitle = strings.appTagline,
                    tabs = tabs,
                    currentDestinationHierarchy = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    currentLanguage = uiState.preferences.language,
                    onLanguageSelected = viewModel::setLanguage,
                    onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) }
                ) { contentModifier ->
                    HomeScreen(
                        dossiers = uiState.filteredDossiers,
                        searchQuery = uiState.searchQuery,
                        preferences = uiState.preferences,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onClearSearch = viewModel::clearSearch,
                        onDossierClick = { id -> navController.navigate(Routes.detail(id)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) },
                        modifier = contentModifier
                    )
                }
            }

            composable(Routes.FAVORITES) {
                MainTabScaffold(
                    title = strings.navFavorites,
                    subtitle = strings.appName,
                    tabs = tabs,
                    currentDestinationHierarchy = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    currentLanguage = uiState.preferences.language,
                    onLanguageSelected = viewModel::setLanguage,
                    onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) }
                ) { contentModifier ->
                    FavoritesScreen(
                        favoriteDossiers = uiState.favoriteDossiers,
                        preferences = uiState.preferences,
                        onDossierClick = { id -> navController.navigate(Routes.detail(id)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        modifier = contentModifier
                    )
                }
            }

            composable(Routes.PORTALS) {
                MainTabScaffold(
                    title = strings.navPortals,
                    subtitle = strings.appName,
                    tabs = tabs,
                    currentDestinationHierarchy = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    currentLanguage = uiState.preferences.language,
                    onLanguageSelected = viewModel::setLanguage,
                    onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) }
                ) { contentModifier ->
                    PortalsScreen(
                        portals = uiState.officialPortals,
                        onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) },
                        modifier = contentModifier
                    )
                }
            }

            composable(Routes.SETTINGS) {
                MainTabScaffold(
                    title = strings.settingsTitle,
                    subtitle = strings.appName,
                    tabs = tabs,
                    currentDestinationHierarchy = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    currentLanguage = uiState.preferences.language,
                    onLanguageSelected = viewModel::setLanguage,
                    onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) }
                ) { contentModifier ->
                    SettingsScreen(
                        preferences = uiState.preferences,
                        onSelectLanguage = viewModel::setLanguage,
                        onToggleDarkMode = viewModel::setDarkMode,
                        onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) },
                        modifier = contentModifier
                    )
                }
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("dossierId") { type = NavType.StringType })
            ) { backStackEntry ->
                val dossierId = backStackEntry.arguments?.getString("dossierId").orEmpty()
                val dossier = uiState.findDossierById(dossierId)
                if (dossier != null) {
                    DossierDetailScreen(
                        dossier = dossier,
                        preferences = uiState.preferences,
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = { viewModel.toggleFavorite(dossier.id) },
                        onToggleDocument = { docId ->
                            viewModel.toggleDocumentChecked(dossier.id, docId)
                        },
                        onResetChecklist = { viewModel.resetChecklist(dossier.id) }
                    )
                }
            }

            composable(Routes.DISCLAIMER) {
                DisclaimerScreen(
                    portals = uiState.officialPortals,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainTabScaffold(
    title: String,
    subtitle: String,
    tabs: List<TopLevelTab>,
    currentDestinationHierarchy: (String) -> Boolean,
    onSelectTab: (String) -> Unit,
    currentLanguage: com.dossierdz.app.data.AppLanguage,
    onLanguageSelected: (com.dossierdz.app.data.AppLanguage) -> Unit,
    onOpenDisclaimer: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenDisclaimer) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = strings.disclaimerScreenTitle,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    LanguageSwitcherChip(
                        currentLanguage = currentLanguage,
                        onLanguageSelected = onLanguageSelected
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEach { tab ->
                    val selected = currentDestinationHierarchy(tab.route)
                    val label = tab.labelSelector()
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab.route) },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        content(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}

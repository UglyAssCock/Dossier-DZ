package com.dossierdz.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavBackStackEntry
import com.dossierdz.app.ui.motion.DzMotion
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.dossierdz.app.ads.AdMobManager
import com.dossierdz.app.ads.AdaptiveBannerAdBar
import com.dossierdz.app.ads.findActivity
import com.dossierdz.app.ui.localization.LocalAppStrings
import com.dossierdz.app.ui.screens.CategoriesScreen
import com.dossierdz.app.ui.screens.DisclaimerScreen
import com.dossierdz.app.ui.screens.DossierDetailScreen
import com.dossierdz.app.ui.screens.FavoritesScreen
import com.dossierdz.app.ui.screens.HomeScreen
import com.dossierdz.app.ui.screens.PortalsScreen
import com.dossierdz.app.ui.screens.SearchScreen
import com.dossierdz.app.ui.screens.SettingsScreen
import com.dossierdz.app.ui.screens.WilayasScreen
import com.dossierdz.app.ui.theme.DossierDzTheme
import com.dossierdz.app.ui.theme.DzForestGreen

private object Routes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val PORTALS = "portals"
    const val WILAYAS = "wilayas"
    const val DISCLAIMER = "disclaimer"
    const val DETAIL = "detail/{dossierId}"

    fun detail(dossierId: String): String = "detail/$dossierId"
}

private val TAB_ROUTES = setOf(
    Routes.HOME,
    Routes.CATEGORIES,
    Routes.SEARCH,
    Routes.FAVORITES,
    Routes.PROFILE
)

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    initialState.destination.route in TAB_ROUTES && targetState.destination.route in TAB_ROUTES

private data class BottomNavTab(
    val route: String,
    val labelSelector: @Composable () -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun DossierDzRoot(
    viewModel: DossierViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val context = LocalContext.current

    // Every route, Home included, now opens on a deep green header: always use light status icons
    val useLightWhiteStatusIcons = true

    DossierDzTheme(
        darkTheme = uiState.preferences.isDarkMode,
        language = uiState.preferences.language,
        useLightStatusIcons = useLightWhiteStatusIcons
    ) {
        val tabs = listOf(
            BottomNavTab(
                route = Routes.HOME,
                labelSelector = { LocalAppStrings.current.navHome },
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home
            ),
            BottomNavTab(
                route = Routes.CATEGORIES,
                labelSelector = { LocalAppStrings.current.navCategories },
                selectedIcon = Icons.Filled.GridView,
                unselectedIcon = Icons.Outlined.GridView
            ),
            BottomNavTab(
                route = Routes.SEARCH,
                labelSelector = { LocalAppStrings.current.navSearch },
                selectedIcon = Icons.Filled.Search,
                unselectedIcon = Icons.Outlined.Search
            ),
            BottomNavTab(
                route = Routes.FAVORITES,
                labelSelector = { LocalAppStrings.current.navFavorites },
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder
            ),
            BottomNavTab(
                route = Routes.PROFILE,
                labelSelector = { LocalAppStrings.current.navProfile },
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person
            )
        )

        fun performTabNavigation(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        fun navigateToTab(route: String) {
            if (route == Routes.HOME && currentRoute != Routes.HOME) {
                AdMobManager.maybeShowNaturalNavigationInterstitial(context.findActivity()) {
                    performTabNavigation(route)
                }
            } else {
                performTabNavigation(route)
            }
        }

        fun openDossierDetail(dossierId: String) {
            AdMobManager.recordDossierDetailOpened()
            navController.navigate(Routes.detail(dossierId))
        }

        // RTL (Arabic) pushes screens in from the left, LTR from the right.
        val pushSign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize(),
            // Tab switches: quick fade with a slight scale-up, no sideways movement.
            // Pushed screens travel a short distance and exit faster than they enter.
            enterTransition = {
                if (isTabSwitch()) {
                    fadeIn(tween(DzMotion.DurationMedium, easing = DzMotion.EaseOut)) +
                        scaleIn(tween(DzMotion.DurationMedium, easing = DzMotion.EaseOut), initialScale = 0.97f)
                } else {
                    fadeIn(tween(DzMotion.DurationScreenEnter, easing = DzMotion.EaseOut)) +
                        slideInHorizontally(tween(DzMotion.DurationScreenEnter, easing = DzMotion.EaseOut)) {
                            pushSign * it / 6
                        }
                }
            },
            exitTransition = {
                if (isTabSwitch()) {
                    fadeOut(tween(DzMotion.DurationFast - 30, easing = DzMotion.EaseOut))
                } else {
                    fadeOut(tween(DzMotion.DurationScreenExit, easing = DzMotion.EaseOut)) +
                        slideOutHorizontally(tween(DzMotion.DurationScreenExit, easing = DzMotion.EaseOut)) {
                            -pushSign * it / 25
                        }
                }
            },
            popEnterTransition = {
                fadeIn(tween(DzMotion.DurationScreenExit, easing = DzMotion.EaseOut)) +
                    slideInHorizontally(tween(DzMotion.DurationScreenExit, easing = DzMotion.EaseOut)) {
                        -pushSign * it / 25
                    }
            },
            popExitTransition = {
                fadeOut(tween(DzMotion.DurationScreenExit, easing = DzMotion.EaseOut)) +
                    slideOutHorizontally(tween(DzMotion.DurationScreenExit, easing = DzMotion.EaseOut)) {
                        pushSign * it / 6
                    }
            }
        ) {
            // Tab 1: الرئيسية (Home)
            composable(Routes.HOME) {
                FiveTabScaffold(
                    tabs = tabs,
                    bannerTag = "home_bottom_banner",
                    isSelected = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = ::navigateToTab
                ) { contentModifier ->
                    HomeScreen(
                        dossiers = uiState.featuredHomeDossiers,
                        totalDossiersCount = uiState.allDossiers.size,
                        preferences = uiState.preferences,
                        onOpenSearch = {
                            viewModel.selectCategoryFilter(null)
                            navigateToTab(Routes.SEARCH)
                        },
                        onOpenCategories = {
                            navigateToTab(Routes.CATEGORIES)
                        },
                        onDossierClick = ::openDossierDetail,
                        onOpenPortals = { navController.navigate(Routes.PORTALS) },
                        onOpenWilayas = { navController.navigate(Routes.WILAYAS) },
                        onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) },
                        onSelectLanguage = viewModel::setLanguage,
                        modifier = contentModifier
                    )
                }
            }

            // Tab 2: الأقسام (Categories 3x5 Grid - 15 Categories)
            composable(Routes.CATEGORIES) {
                FiveTabScaffold(
                    tabs = tabs,
                    bannerTag = "categories_bottom_banner",
                    isSelected = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = ::navigateToTab
                ) { contentModifier ->
                    CategoriesScreen(
                        categories = uiState.categories,
                        categoryCounts = uiState.categoryCounts,
                        onSelectCategory = { category ->
                            if (category.opensPortals) {
                                navController.navigate(Routes.PORTALS)
                            } else {
                                viewModel.clearSearch()
                                viewModel.selectCategoryFilter(category.id)
                                navigateToTab(Routes.SEARCH)
                            }
                        },
                        onOpenSearch = {
                            viewModel.selectCategoryFilter(null)
                            navigateToTab(Routes.SEARCH)
                        },
                        onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) },
                        modifier = contentModifier
                    )
                }
            }

            // Tab 3: بحث / نتائج البحث (Search & Category Results)
            composable(Routes.SEARCH) {
                FiveTabScaffold(
                    tabs = tabs,
                    bannerTag = "search_bottom_banner",
                    isSelected = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = ::navigateToTab
                ) { contentModifier ->
                    SearchScreen(
                        dossiers = uiState.filteredDossiers,
                        categories = uiState.categories,
                        searchQuery = uiState.searchQuery,
                        selectedCategoryId = uiState.selectedCategoryId,
                        sortByLowestFees = uiState.sortByLowestFees,
                        preferences = uiState.preferences,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onClearSearch = viewModel::clearSearch,
                        onSelectCategoryFilter = viewModel::selectCategoryFilter,
                        onToggleSortOrder = viewModel::toggleSortOrder,
                        onOpenWilayas = { navController.navigate(Routes.WILAYAS) },
                        onDossierClick = ::openDossierDetail,
                        modifier = contentModifier
                    )
                }
            }

            // Tab 4: المفضلة (Favorites)
            composable(Routes.FAVORITES) {
                FiveTabScaffold(
                    tabs = tabs,
                    bannerTag = "favorites_bottom_banner",
                    isSelected = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = ::navigateToTab
                ) { contentModifier ->
                    FavoritesScreen(
                        favoriteDossiers = uiState.favoriteDossiers,
                        favoriteWilayas = uiState.favoriteWilayas,
                        preferences = uiState.preferences,
                        onDossierClick = ::openDossierDetail,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onToggleWilayaFavorite = viewModel::toggleWilayaFavorite,
                        modifier = contentModifier
                    )
                }
            }

            // Tab 5: الملف الشخصي (Profile & Settings)
            composable(Routes.PROFILE) {
                FiveTabScaffold(
                    tabs = tabs,
                    bannerTag = null,
                    isSelected = { route ->
                        currentDestination?.hierarchy?.any { it.route == route } == true
                    },
                    onSelectTab = ::navigateToTab
                ) { contentModifier ->
                    SettingsScreen(
                        preferences = uiState.preferences,
                        onSelectLanguage = viewModel::setLanguage,
                        onToggleDarkMode = viewModel::setDarkMode,
                        onToggleNotifications = viewModel::setNotificationsEnabled,
                        onOpenPortals = { navController.navigate(Routes.PORTALS) },
                        onOpenFavorites = { navigateToTab(Routes.FAVORITES) },
                        onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) },
                        modifier = contentModifier
                    )
                }
            }

            // Full-screen Route: تفاصيل الوثيقة (Dossier Detail)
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
                        onBack = {
                            AdMobManager.maybeShowNaturalNavigationInterstitial(context.findActivity()) {
                                navController.popBackStack()
                            }
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(dossier.id) },
                        onToggleDocument = { docId ->
                            viewModel.toggleDocumentChecked(dossier.id, docId)
                        },
                        onResetChecklist = { viewModel.resetChecklist(dossier.id) }
                    )
                }
            }

            // Full-screen Route: الخدمات الإلكترونية الحكومية (Official Portals)
            composable(Routes.PORTALS) {
                PortalsScreen(
                    portals = uiState.officialPortals,
                    onBack = { navController.popBackStack() },
                    onOpenDisclaimer = { navController.navigate(Routes.DISCLAIMER) }
                )
            }

            // Full-screen Route: دليل الولايات (69 Wilayas Directory)
            composable(Routes.WILAYAS) {
                WilayasScreen(
                    wilayas = uiState.wilayas,
                    preferences = uiState.preferences,
                    onToggleWilayaFavorite = viewModel::toggleWilayaFavorite,
                    onBack = {
                        AdMobManager.maybeShowNaturalNavigationInterstitial(context.findActivity()) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            // Full-screen Route: حول التطبيق وإخلاء المسؤولية (Disclaimer & Sources)
            composable(Routes.DISCLAIMER) {
                DisclaimerScreen(
                    portals = uiState.officialPortals,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun FiveTabScaffold(
    tabs: List<BottomNavTab>,
    bannerTag: String?,
    isSelected: (String) -> Boolean,
    onSelectTab: (String) -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    // Each screen's top header handles statusBarsPadding() so its green/scenic header draws edge-to-edge,
    // while AdaptiveBannerAdBar stacks cleanly above NavigationBar without overlapping any content.
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (bannerTag != null) {
                    AdaptiveBannerAdBar(placementTag = bannerTag)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    tabs.forEach { tab ->
                        val selected = isSelected(tab.route)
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
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DzForestGreen,
                                selectedTextColor = DzForestGreen,
                                indicatorColor = DzForestGreen.copy(alpha = 0.14f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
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

package com.example.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MetroLine5Repository
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.StationDetailScreen
import com.example.ui.screens.StationsScreen
import com.example.ui.theme.GoBlueDeep
import com.example.ui.theme.GoBluePrimary
import com.example.ui.theme.GoBlueSoft
import com.example.ui.theme.GoTextMuted
import com.example.ui.theme.GoWhite

private enum class AppTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    STATIONS("stations", "Stations", Icons.Rounded.Train, Icons.Outlined.Train),
    MAP("map", "Map", Icons.Rounded.Map, Icons.Outlined.Map),
}

@Composable
fun GoLocationApp(
    viewModel: MainViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var detailStationId by remember { mutableStateOf<String?>(null) }
    var mapFocusStationId by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    val requestLocationPermission = {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
            )
        )
    }

    val activeDetailStation = detailStationId?.let { MetroLine5Repository.getById(it) }
    val view = LocalView.current
    val useLightStatusBarIcons = activeDetailStation != null || currentTab == AppTab.HOME
    LaunchedEffect(useLightStatusBarIcons, view) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useLightStatusBarIcons
    }

    if (activeDetailStation != null) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            StationDetailScreen(
                station = activeDetailStation,
                distanceKm = viewModel.distanceTo(activeDetailStation),
                onBack = { detailStationId = null },
                onViewOnMap = { st ->
                    detailStationId = null
                    mapFocusStationId = st.id
                    currentTab = AppTab.MAP
                },
                onSelectNeighbor = { st -> detailStationId = st.id },
                onRequestLocation = requestLocationPermission,
                modifier = Modifier
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = GoWhite,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = GoBluePrimary,
                                selectedTextColor = GoBlueDeep,
                                indicatorColor = GoBlueSoft,
                                unselectedIconColor = GoTextMuted,
                                unselectedTextColor = GoTextMuted,
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}"),
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    TabContent(
                        currentTab = currentTab,
                        uiState = uiState,
                        mapFocusStationId = mapFocusStationId,
                        onFocusHandled = { mapFocusStationId = null },
                        onNavigateTab = { currentTab = it },
                        onOpenStationsFilter = { filter ->
                            viewModel.onFilterSelected(filter)
                            currentTab = AppTab.STATIONS
                        },
                        onOpenMapWithStation = { id ->
                            mapFocusStationId = id
                            currentTab = AppTab.MAP
                        },
                        onOpenStationDetail = { st -> detailStationId = st.id },
                        onRequestLocation = requestLocationPermission,
                        viewModel = viewModel,
                    )
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(
                        containerColor = GoWhite,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GoBluePrimary,
                                    selectedTextColor = GoBlueDeep,
                                    indicatorColor = GoBlueSoft,
                                    unselectedIconColor = GoTextMuted,
                                    unselectedTextColor = GoTextMuted,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    TabContent(
                        currentTab = currentTab,
                        uiState = uiState,
                        mapFocusStationId = mapFocusStationId,
                        onFocusHandled = { mapFocusStationId = null },
                        onNavigateTab = { currentTab = it },
                        onOpenStationsFilter = { filter ->
                            viewModel.onFilterSelected(filter)
                            currentTab = AppTab.STATIONS
                        },
                        onOpenMapWithStation = { id ->
                            mapFocusStationId = id
                            currentTab = AppTab.MAP
                        },
                        onOpenStationDetail = { st -> detailStationId = st.id },
                        onRequestLocation = requestLocationPermission,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    currentTab: AppTab,
    uiState: MainUiState,
    mapFocusStationId: String?,
    onFocusHandled: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenStationsFilter: (StationFilter) -> Unit,
    onOpenMapWithStation: (String?) -> Unit,
    onOpenStationDetail: (com.example.data.MetroStation) -> Unit,
    onRequestLocation: () -> Unit,
    viewModel: MainViewModel,
) {
    when (currentTab) {
        AppTab.HOME -> HomeScreen(
            uiState = uiState,
            onSearchTap = {
                viewModel.onFilterSelected(StationFilter.ALL)
                onNavigateTab(AppTab.STATIONS)
            },
            onOpenStationsWithFilter = onOpenStationsFilter,
            onOpenMap = onOpenMapWithStation,
            onStationClick = onOpenStationDetail,
            onRequestLocation = onRequestLocation,
            onRefreshLocation = { viewModel.refreshLocation() },
        )

        AppTab.STATIONS -> StationsScreen(
            uiState = uiState,
            onQueryChange = viewModel::onSearchQueryChanged,
            onClearSearch = viewModel::clearSearch,
            onFilterSelected = viewModel::onFilterSelected,
            onToggleSort = viewModel::toggleSortByNearest,
            onRequestLocation = onRequestLocation,
            onStationClick = onOpenStationDetail,
            onOpenOnMap = { st -> onOpenMapWithStation(st.id) },
        )

        AppTab.MAP -> MapScreen(
            uiState = uiState,
            focusStationId = mapFocusStationId,
            onFocusHandled = onFocusHandled,
            onSelectStation = viewModel::selectMapStation,
            onOpenDetails = onOpenStationDetail,
            onMapModeChange = viewModel::setMapViewMode,
            onPhaseFilterChange = viewModel::setMapPhaseFilter,
            onRequestLocation = onRequestLocation,
            onRefreshLocation = { viewModel.refreshLocation() },
        )
    }
}

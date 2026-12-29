package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CityHub
import com.example.data.GpsUiState
import com.example.data.MetroLine5Repository
import com.example.data.MetroStation
import com.example.data.StationPhase
import com.example.ui.MainUiState
import com.example.ui.components.DisclaimerInfoDialog
import com.example.ui.components.DistanceBadge
import com.example.ui.components.GoBrandLogo
import com.example.ui.components.InterchangeChip
import com.example.ui.components.ProposedDisclaimerBanner
import com.example.ui.components.StationStatusBadge
import com.example.ui.components.openLocationSettings
import com.example.ui.components.openStationNavigation
import com.example.ui.theme.GoBlueDeep
import com.example.ui.theme.GoBluePrimary
import com.example.ui.theme.GoBlueSky
import com.example.ui.theme.GoBlueSoft
import com.example.ui.theme.GoTextMuted
import com.example.ui.theme.GoWhite
import com.example.ui.theme.Line5Orange

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onSearchTap: () -> Unit,
    onOpenStationsWithFilter: (com.example.ui.StationFilter) -> Unit,
    onOpenMap: (String?) -> Unit,
    onStationClick: (MetroStation) -> Unit,
    onRequestLocation: () -> Unit,
    onRefreshLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var showDisclaimerDialog by remember { mutableStateOf(false) }
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_metro_hero)
    } else {
        null
    }

    val keyStations = listOf(
        "kapurbawdi",
        "kasheli",
        "anjurphata",
        "dhamankar_naka",
        "bhiwandi",
        "kalyan_station",
        "kalyan_apmc",
    ).mapNotNull { id -> uiState.allStations.find { it.id == id } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            // Signature Blue & White Hero Header with blended illustration
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(GoBlueDeep, GoBluePrimary, GoBlueSky)
                            )
                        )
                        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_metro_hero,
                        contentDescription = null,
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.24f),
                    )
                    // Subtle scrim for crisp white text readability
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        GoBlueDeep.copy(alpha = 0.72f),
                                        GoBluePrimary.copy(alpha = 0.56f),
                                        GoBluePrimary.copy(alpha = 0.88f),
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = statusBarTop + 14.dp,
                                start = 20.dp,
                                end = 20.dp,
                                bottom = 26.dp,
                            ),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GoBrandLogo(lightOnBlue = true, iconSize = 44.dp)
                            IconButton(
                                onClick = {
                                    if (uiState.hasLocationPermission) onRefreshLocation()
                                    else onRequestLocation()
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(GoWhite.copy(alpha = 0.16f))
                                    .testTag("home_gps_icon_button"),
                            ) {
                                Icon(
                                    imageVector = if (uiState.userLocation != null) {
                                        Icons.Rounded.GpsFixed
                                    } else {
                                        Icons.Rounded.MyLocation
                                    },
                                    contentDescription = "Locate nearest station",
                                    tint = GoWhite,
                                )
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        Text(
                            text = "Thane • Bhiwandi • Kalyan",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoWhite.copy(alpha = 0.88f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Find Proposed Metro Line 5 Stations",
                            style = MaterialTheme.typography.displaySmall,
                            color = GoWhite,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Explore planned stops, corridor phases, and live GPS distance along the Orange Line.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GoWhite.copy(alpha = 0.86f),
                        )

                        Spacer(Modifier.height(18.dp))

                        // Search Bar trigger card
                        Surface(
                            onClick = onSearchTap,
                            shape = RoundedCornerShape(18.dp),
                            color = GoWhite,
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("home_search_trigger"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = GoBluePrimary,
                                )
                                Text(
                                    text = "Search station, area, or city…",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = GoTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoBlueSoft,
                                ) {
                                    Text(
                                        text = "Line 5",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoBlueDeep,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Proposed / Not Operational Disclaimer (tap for full status info)
            item {
                ProposedDisclaimerBanner(
                    onClick = { showDisclaimerDialog = true },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }

            // GPS Nearest Station Card
            item {
                NearestStationCard(
                    uiState = uiState,
                    onRequestLocation = onRequestLocation,
                    onRefreshLocation = onRefreshLocation,
                    onOpenSettings = { openLocationSettings(context) },
                    onStationClick = onStationClick,
                    onOpenMap = { onOpenMap(it.id) },
                    onNavigate = { openStationNavigation(context, it) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Corridor Snapshot Stats Row
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CorridorMetricCard(
                        value = "16",
                        label = "Proposed\nStations",
                        accent = GoBluePrimary,
                        onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.ALL) },
                        modifier = Modifier.weight(1f),
                    )
                    CorridorMetricCard(
                        value = "24.9",
                        label = "Corridor\nLength (km)",
                        accent = Line5Orange,
                        onClick = { onOpenMap(null) },
                        modifier = Modifier.weight(1f),
                    )
                    CorridorMetricCard(
                        value = "2",
                        label = "Project\nPhases",
                        accent = GoBlueSky,
                        onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.PHASE_1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Quick Hub & Phase Chips
            item {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Browse by Phase & City",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        QuickHubCard(
                            title = "Phase 1 • Dev",
                            subtitle = "7 stations (Thane–Bhiwandi)",
                            onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.PHASE_1) },
                            accentColor = Line5Orange,
                        )
                    }
                    item {
                        QuickHubCard(
                            title = "Phase 2 • Proposed",
                            subtitle = "9 stations (Bhiwandi–Kalyan)",
                            onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.PHASE_2) },
                            accentColor = GoBluePrimary,
                        )
                    }
                    item {
                        QuickHubCard(
                            title = "Thane Hub",
                            subtitle = "Kapurbawdi & Balkum",
                            onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.THANE) },
                            accentColor = GoBlueSky,
                        )
                    }
                    item {
                        QuickHubCard(
                            title = "Bhiwandi Belt",
                            subtitle = "10 corridor stations",
                            onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.BHIWANDI) },
                            accentColor = GoBlueDeep,
                        )
                    }
                    item {
                        QuickHubCard(
                            title = "Kalyan Hub",
                            subtitle = "Kon Gaon to APMC",
                            onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.KALYAN) },
                            accentColor = GoBluePrimary,
                        )
                    }
                }
            }

            // Interactive Corridor Map Preview CTA Card
            item {
                Spacer(Modifier.height(20.dp))
                Surface(
                    onClick = { onOpenMap(null) },
                    shape = RoundedCornerShape(22.dp),
                    color = GoWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_open_map_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(listOf(GoBluePrimary, GoBlueSky))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = null,
                                tint = GoWhite,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Interactive Line 5 Map",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Pan, zoom & inspect all 16 proposed station markers with live GPS.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open map",
                            tint = GoBluePrimary,
                        )
                    }
                }
            }

            // Key Corridor Stations
            item {
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Key Proposed Stations",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(
                        onClick = { onOpenStationsWithFilter(com.example.ui.StationFilter.ALL) },
                        modifier = Modifier.testTag("home_see_all_stations"),
                    ) {
                        Text("View all 16")
                    }
                }
            }

            items(keyStations, key = { it.id }) { station ->
                val dist = uiState.userLocation?.let {
                    MetroLine5Repository.distanceKm(it.latitude, it.longitude, station.latitude, station.longitude)
                }
                FeaturedStationCard(
                    station = station,
                    distanceKm = dist,
                    onClick = { onStationClick(station) },
                    onNavigateClick = { openStationNavigation(context, station) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                )
            }
        }
    }

    if (showDisclaimerDialog) {
        DisclaimerInfoDialog(onDismiss = { showDisclaimerDialog = false })
    }
}

@Composable
private fun NearestStationCard(
    uiState: MainUiState,
    onRequestLocation: () -> Unit,
    onRefreshLocation: () -> Unit,
    onOpenSettings: () -> Unit,
    onStationClick: (MetroStation) -> Unit,
    onOpenMap: (MetroStation) -> Unit,
    onNavigate: (MetroStation) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = GoWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
    ) {
        when (val gps = uiState.gpsState) {
            is GpsUiState.Available -> {
                val nearest = uiState.nearestStation
                if (nearest != null) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(GoBlueSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GpsFixed,
                                        contentDescription = null,
                                        tint = GoBluePrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Nearest Proposed Station",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoBluePrimary,
                                    )
                                    Text(
                                        text = "Via ${gps.location.providerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoTextMuted,
                                    )
                                }
                            }
                            IconButton(
                                onClick = onRefreshLocation,
                                modifier = Modifier.testTag("gps_refresh_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh GPS location",
                                    tint = GoBluePrimary,
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = nearest.station.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = nearest.station.localArea,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            nearest.distanceKm?.let {
                                DistanceBadge(distanceKm = it)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        StationStatusBadge(status = nearest.station.status)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onNavigate(nearest.station) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoBluePrimary),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("nearest_navigate_button"),
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Navigate", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onOpenMap(nearest.station) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("nearest_map_button"),
                            ) {
                                Icon(Icons.Rounded.Map, contentDescription = "View on map", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Map", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onStationClick(nearest.station) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("nearest_details_button"),
                            ) {
                                Text("Details", maxLines = 1)
                            }
                        }
                    }
                }
            }

            is GpsUiState.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CircularProgressIndicator(
                        color = GoBluePrimary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp),
                    )
                    Column {
                        Text(
                            text = "Finding your GPS location…",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Calculating distance to proposed Line 5 stations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            is GpsUiState.GpsDisabled -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoBlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.LocationOff, contentDescription = null, tint = GoBluePrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Device GPS is off",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Turn on Location Services to measure distance to stations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_gps_settings_button"),
                    ) {
                        Text("Settings")
                    }
                }
            }

            is GpsUiState.Error -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoBlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = GoBluePrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Location unavailable",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = gps.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalButton(
                        onClick = onRefreshLocation,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Retry")
                    }
                }
            }

            else -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoBlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = GoBluePrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Find Nearest Station",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Enable GPS to see live distance along Line 5.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onRequestLocation,
                        colors = ButtonDefaults.buttonColors(containerColor = GoBluePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("enable_gps_button"),
                    ) {
                        Text("Enable")
                    }
                }
            }
        }
    }
}

@Composable
private fun CorridorMetricCard(
    value: String,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = GoWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuickHubCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = GoWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FeaturedStationCard(
    station: MetroStation,
    distanceKm: Double?,
    onClick: () -> Unit,
    onNavigateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = GoWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("featured_station_${station.id}"),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (station.phase == StationPhase.PHASE_1) GoBlueSoft
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Train,
                        contentDescription = null,
                        tint = if (station.phase == StationPhase.PHASE_1) GoBluePrimary else GoTextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = station.orderIndex.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoBlueDeep,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = "• ${station.city.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoTextMuted,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StationStatusBadge(status = station.status)
                    if (distanceKm != null) {
                        DistanceBadge(distanceKm = distanceKm)
                    }
                }
                if (station.interchange != null) {
                    Spacer(Modifier.height(6.dp))
                    InterchangeChip(text = station.interchange)
                }
            }
            IconButton(
                onClick = onNavigateClick,
                modifier = Modifier.testTag("featured_nav_${station.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Directions,
                    contentDescription = "Navigate to ${station.name}",
                    tint = GoBluePrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

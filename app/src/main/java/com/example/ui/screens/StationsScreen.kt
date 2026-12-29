package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MetroStation
import com.example.data.StationPhase
import com.example.ui.MainUiState
import com.example.ui.StationFilter
import com.example.ui.StationWithDistance
import com.example.ui.components.DisclaimerInfoDialog
import com.example.ui.components.DistanceBadge
import com.example.ui.components.InterchangeChip
import com.example.ui.components.ProposedDisclaimerBanner
import com.example.ui.components.StationSearchField
import com.example.ui.components.StationStatusBadge
import com.example.ui.components.openStationNavigation
import com.example.ui.theme.GoBlueDeep
import com.example.ui.theme.GoBluePrimary
import com.example.ui.theme.GoBlueSoft
import com.example.ui.theme.GoTextMuted
import com.example.ui.theme.GoWhite
import com.example.ui.theme.Line5Orange

@Composable
fun StationsScreen(
    uiState: MainUiState,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onFilterSelected: (StationFilter) -> Unit,
    onToggleSort: () -> Unit,
    onRequestLocation: () -> Unit,
    onStationClick: (MetroStation) -> Unit,
    onOpenOnMap: (MetroStation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val itemsList = uiState.filteredStations
    var showDisclaimerDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            // Crisp Blue-accented Top Search Header
            Surface(
                color = GoWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(
                        top = statusBarTop + 14.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 12.dp,
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Metro Line 5 Stations",
                                style = MaterialTheme.typography.headlineSmall,
                                color = GoBlueDeep,
                            )
                            Text(
                                text = "Kapurbawdi (Thane) → Bhiwandi → Kalyan APMC",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (uiState.userLocation != null) {
                            Surface(
                                onClick = onToggleSort,
                                shape = RoundedCornerShape(12.dp),
                                color = if (uiState.sortByNearest) GoBluePrimary else GoBlueSoft,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("stations_sort_toggle"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = if (uiState.sortByNearest) Icons.Rounded.NearMe else Icons.Rounded.Route,
                                        contentDescription = null,
                                        tint = if (uiState.sortByNearest) GoWhite else GoBluePrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (uiState.sortByNearest) "Nearest" else "Route",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (uiState.sortByNearest) GoWhite else GoBlueDeep,
                                    )
                                }
                            }
                        } else {
                            Surface(
                                onClick = onRequestLocation,
                                shape = RoundedCornerShape(12.dp),
                                color = GoBlueSoft,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("stations_gps_enable"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = null,
                                        tint = GoBluePrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "GPS",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoBlueDeep,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    StationSearchField(
                        query = uiState.searchQuery,
                        onQueryChange = onQueryChange,
                        onClear = onClearSearch,
                        elevated = false,
                    )

                    Spacer(Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(StationFilter.entries) { filter ->
                            val selected = uiState.activeFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { onFilterSelected(filter) },
                                label = { Text(filter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoBluePrimary,
                                    selectedLabelColor = GoWhite,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                                border = null,
                                modifier = Modifier
                                    .testTag("filter_chip_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Station Directory List
            if (itemsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(GoBlueSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = GoBluePrimary,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "No stations match your search",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Try \"Bhiwandi\", \"Kapurbawdi\", \"Kalyan\", \"Phase 1\", or clear your filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        TextButton(
                            onClick = {
                                onClearSearch()
                                onFilterSelected(StationFilter.ALL)
                            },
                            modifier = Modifier.testTag("reset_filters_button"),
                        ) {
                            Text("Reset Search & Filters")
                        }
                    }
                }
            } else {
                val showSpine = !uiState.sortByNearest && uiState.searchQuery.isBlank()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(if (showSpine) 0.dp else 10.dp),
                ) {
                    item {
                        ProposedDisclaimerBanner(
                            compact = true,
                            onClick = { showDisclaimerDialog = true },
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                    item {
                        Text(
                            text = "Showing ${itemsList.size} proposed station${if (itemsList.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    }

                    itemsIndexed(
                        items = itemsList,
                        key = { _, item -> item.station.id },
                    ) { index, item ->
                        StationListRow(
                            entry = item,
                            showSpine = showSpine,
                            isFirst = index == 0,
                            isLast = index == itemsList.lastIndex,
                            onClick = { onStationClick(item.station) },
                            onMapClick = { onOpenOnMap(item.station) },
                            onNavigateClick = { openStationNavigation(context, item.station) },
                        )
                    }
                }
            }
        }
    }

    if (showDisclaimerDialog) {
        DisclaimerInfoDialog(onDismiss = { showDisclaimerDialog = false })
    }
}

@Composable
private fun StationListRow(
    entry: StationWithDistance,
    showSpine: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
    onMapClick: () -> Unit,
    onNavigateClick: () -> Unit,
) {
    val station = entry.station
    val isPhase1 = station.phase == StationPhase.PHASE_1
    val nodeColor = if (isPhase1) Line5Orange else GoBluePrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        if (showSpine) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .weight(1f)
                            .background(
                                if (isFirst) androidx.compose.ui.graphics.Color.Transparent
                                else nodeColor.copy(alpha = 0.45f)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(nodeColor)
                            .padding(3.5.dp)
                            .clip(CircleShape)
                            .background(GoWhite)
                    )
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .weight(1f)
                            .background(
                                if (isLast) androidx.compose.ui.graphics.Color.Transparent
                                else nodeColor.copy(alpha = 0.45f)
                            )
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
        }

        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            color = GoWhite,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (showSpine && !isLast) 10.dp else 0.dp)
                .testTag("station_row_${station.id}"),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPhase1) GoBlueSoft else MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = station.code,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GoBlueDeep,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = station.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    entry.distanceKm?.let { DistanceBadge(distanceKm = it) }
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${station.localArea} • ${station.phase.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        StationStatusBadge(status = station.status)
                        if (station.interchange != null) {
                            InterchangeChip(text = station.interchange)
                        }
                    }
                    Row {
                        IconButton(
                            onClick = onMapClick,
                            modifier = Modifier.testTag("station_map_btn_${station.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "View ${station.name} on map",
                                tint = GoBluePrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = onNavigateClick,
                            modifier = Modifier.testTag("station_nav_btn_${station.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Directions,
                                contentDescription = "Navigate to ${station.name}",
                                tint = GoBluePrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

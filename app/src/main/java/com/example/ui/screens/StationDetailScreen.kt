package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DevelopmentStatus
import com.example.data.MetroLine5Repository
import com.example.data.MetroStation
import com.example.ui.components.StationStatusBadge
import com.example.ui.components.copyStationCoordinates
import com.example.ui.components.openStationNavigation
import com.example.ui.components.shareStationInfo
import com.example.ui.theme.GoBlueDeep
import com.example.ui.theme.GoBluePrimary
import com.example.ui.theme.GoBlueSky
import com.example.ui.theme.GoBlueSoft
import com.example.ui.theme.GoTextMuted
import com.example.ui.theme.GoWhite
import com.example.ui.theme.Line5Orange
import com.example.ui.theme.StatusDevBg
import com.example.ui.theme.StatusDevBorder
import com.example.ui.theme.StatusDevText
import com.example.ui.theme.StatusWarningBannerBg
import com.example.ui.theme.StatusWarningBannerBorder
import com.example.ui.theme.StatusWarningText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StationDetailScreen(
    station: MetroStation,
    distanceKm: Double?,
    onBack: () -> Unit,
    onViewOnMap: (MetroStation) -> Unit,
    onSelectNeighbor: (MetroStation) -> Unit,
    onRequestLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val (prevStation, nextStation) = MetroLine5Repository.getNeighbors(station)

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
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            // Blue & White Hero Station Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(GoBlueDeep, GoBluePrimary, GoBlueSky))
                        )
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = statusBarTop + 8.dp,
                                start = 12.dp,
                                end = 12.dp,
                                bottom = 24.dp,
                            )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(GoWhite.copy(alpha = 0.16f))
                                    .testTag("detail_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Go back",
                                    tint = GoWhite,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = { shareStationInfo(context, station) },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(GoWhite.copy(alpha = 0.16f))
                                        .testTag("detail_share_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share station",
                                        tint = GoWhite,
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = GoWhite,
                                ) {
                                    Text(
                                        text = station.code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GoBluePrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Line5Orange,
                                ) {
                                    Text(
                                        text = station.phase.shortLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.displaySmall,
                                color = GoWhite,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = GoWhite.copy(alpha = 0.88f),
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = station.localArea,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GoWhite.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }
            }

            // Prominent Non-Operational Notice Card
            item {
                Spacer(Modifier.height(14.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("detail_status_warning"),
                    shape = RoundedCornerShape(18.dp),
                    color = StatusWarningBannerBg,
                    border = BorderStroke(1.dp, StatusWarningBannerBorder),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        StationStatusBadge(status = station.status, verbose = true)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = station.status.operationalNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusWarningText,
                        )
                    }
                }
            }

            // Primary Action Buttons
            item {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { openStationNavigation(context, station) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoBluePrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("detail_navigate_button"),
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Navigate")
                    }
                    FilledTonalButton(
                        onClick = { onViewOnMap(station) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("detail_view_map_button"),
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("View on Map")
                    }
                }
            }

            // Distance & Travel Estimate Card
            item {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    if (distanceKm != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Distance from your GPS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoTextMuted,
                                )
                                Text(
                                    text = MetroLine5Repository.formatDistance(distanceKm),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoBluePrimary,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                TravelEstimatePill(
                                    icon = Icons.Rounded.DirectionsCar,
                                    label = "~${MetroLine5Repository.estimateDriveMinutes(distanceKm)} min",
                                )
                                if (distanceKm <= 8.0) {
                                    TravelEstimatePill(
                                        icon = Icons.Rounded.DirectionsWalk,
                                        label = "~${MetroLine5Repository.estimateWalkMinutes(distanceKm)} min",
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(GoBlueSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = GoBluePrimary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "See live distance",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Enable GPS to estimate travel time to ${station.name}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            FilledTonalButton(
                                onClick = onRequestLocation,
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Enable")
                            }
                        }
                    }
                }
            }

            // Overview Description
            item {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Station Overview",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = station.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Specifications Grid
            item {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Project Details",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        DetailSpecRow(
                            icon = Icons.Rounded.Train,
                            label = "Corridor Phase",
                            value = station.phase.label,
                        )
                        DetailSpecRow(
                            icon = Icons.Rounded.Schedule,
                            label = "Timeline Note",
                            value = station.expectedTimeline,
                        )
                        DetailSpecRow(
                            icon = Icons.Rounded.Place,
                            label = "Structure & Hub",
                            value = "${station.structureType} • ${station.city.label}",
                        )
                        if (station.interchange != null) {
                            DetailSpecRow(
                                icon = Icons.Rounded.SwapHoriz,
                                label = "Planned Interchange",
                                value = station.interchange,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Coordinates (Approx.)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoTextMuted,
                                )
                                Text(
                                    text = MetroLine5Repository.formatCoords(station.latitude, station.longitude),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            OutlinedButton(
                                onClick = { copyStationCoordinates(context, station) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("detail_copy_coords_button"),
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                        }
                    }
                }
            }

            // Nearby Landmarks
            item {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Nearby Landmarks",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            station.landmarks.forEach { landmark ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoBlueSoft,
                                ) {
                                    Text(
                                        text = landmark,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoBlueDeep,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Previous / Next Corridor Stations
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (prevStation != null) {
                        NeighborStationCard(
                            direction = "Previous",
                            station = prevStation,
                            isNext = false,
                            onClick = { onSelectNeighbor(prevStation) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (nextStation != null) {
                        NeighborStationCard(
                            direction = "Next",
                            station = nextStation,
                            isNext = true,
                            onClick = { onSelectNeighbor(nextStation) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TravelEstimatePill(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GoBlueSoft,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = GoBluePrimary, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = GoBlueDeep,
            )
        }
    }
}

@Composable
private fun DetailSpecRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(GoBlueSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = GoBluePrimary, modifier = Modifier.size(18.dp))
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = GoTextMuted,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun NeighborStationCard(
    direction: String,
    station: MetroStation,
    isNext: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = GoWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag("neighbor_${station.id}"),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!isNext) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = GoBluePrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = if (isNext) Alignment.End else Alignment.Start,
            ) {
                Text(
                    text = direction,
                    style = MaterialTheme.typography.labelMedium,
                    color = GoTextMuted,
                )
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isNext) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = GoBluePrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

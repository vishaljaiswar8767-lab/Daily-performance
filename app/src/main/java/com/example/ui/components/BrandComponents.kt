package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DevelopmentStatus
import com.example.data.MetroLine5Repository
import com.example.data.MetroStation
import com.example.ui.theme.GoBlueDeep
import com.example.ui.theme.GoBluePrimary
import com.example.ui.theme.GoBlueSoft
import com.example.ui.theme.GoTextMuted
import com.example.ui.theme.GoWhite
import com.example.ui.theme.Line5Orange
import com.example.ui.theme.StatusDevBg
import com.example.ui.theme.StatusDevBorder
import com.example.ui.theme.StatusDevText
import com.example.ui.theme.StatusProposedBg
import com.example.ui.theme.StatusProposedBorder
import com.example.ui.theme.StatusProposedText
import com.example.ui.theme.StatusWarningBannerBg
import com.example.ui.theme.StatusWarningBannerBorder
import com.example.ui.theme.StatusWarningText

@Composable
fun GoBrandLogo(
    modifier: Modifier = Modifier,
    lightOnBlue: Boolean = true,
    iconSize: Dp = 40.dp,
    showTagline: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_go_logo_mark)
        } else {
            null
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = GoWhite,
            shadowElevation = if (lightOnBlue) 2.dp else 0.dp,
            border = if (lightOnBlue) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(iconSize),
        ) {
            AsyncImage(
                model = R.drawable.img_go_logo_mark,
                contentDescription = "GO Location Name logo",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(iconSize)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
        }
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "GO",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (lightOnBlue) GoWhite else GoBluePrimary,
                )
                Text(
                    text = "Location Name",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (lightOnBlue) GoWhite.copy(alpha = 0.96f) else GoBlueDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (showTagline) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Line5Orange)
                    )
                    Text(
                        text = "Bhiwandi Metro Line 5 • Proposed",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (lightOnBlue) GoWhite.copy(alpha = 0.85f) else GoTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun ProposedDisclaimerBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Line5Orange.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Proposed status notice",
                    tint = StatusDevText,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Not Operational • Proposed / Under Development",
                    style = MaterialTheme.typography.labelLarge,
                    color = StatusDevText,
                )
                if (!compact) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "All Metro Line 5 (Thane–Bhiwandi–Kalyan) stations are currently under development or proposed by MMRDA. Passenger service has not started.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusWarningText,
                    )
                }
            }
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .testTag("proposed_disclaimer_banner"),
            shape = RoundedCornerShape(16.dp),
            color = StatusWarningBannerBg,
            border = BorderStroke(1.dp, StatusWarningBannerBorder),
            content = content,
        )
    } else {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .testTag("proposed_disclaimer_banner"),
            shape = RoundedCornerShape(16.dp),
            color = StatusWarningBannerBg,
            border = BorderStroke(1.dp, StatusWarningBannerBorder),
            content = content,
        )
    }
}

@Composable
fun DisclaimerInfoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = StatusDevText,
            )
        },
        title = {
            Text(
                text = "About Metro Line 5 Status",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Mumbai Metro Line 5 (Orange Line) between Thane, Bhiwandi, and Kalyan is NOT operational yet.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusDevText,
                )
                Text(
                    text = "• Phase 1 (Kapurbawdi to Dhamankar Naka): Under development by MMRDA; stations are not open for public passenger service.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "• Phase 2 (Bhiwandi to Kalyan APMC): Proposed alignment and planning stages.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "Station coordinates shown in GO Location Name are approximate reference points for planning and navigation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoTextMuted,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("disclaimer_dialog_ok"),
            ) {
                Text("Got it")
            }
        },
    )
}

@Composable
fun StationStatusBadge(
    status: DevelopmentStatus,
    modifier: Modifier = Modifier,
    verbose: Boolean = false,
) {
    val isDev = status == DevelopmentStatus.UNDER_DEVELOPMENT
    val bgColor = if (isDev) StatusDevBg else StatusProposedBg
    val borderColor = if (isDev) StatusDevBorder else StatusProposedBorder
    val fgColor = if (isDev) StatusDevText else StatusProposedText
    val icon = if (isDev) Icons.Rounded.Construction else Icons.Rounded.Schedule
    val label = if (verbose) status.displayLabel else "${status.badgeShort} • Not Operational"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun DistanceBadge(
    distanceKm: Double,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = GoBlueSoft,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.NearMe,
                contentDescription = null,
                tint = GoBluePrimary,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = MetroLine5Repository.formatDistance(distanceKm),
                style = MaterialTheme.typography.labelMedium,
                color = GoBlueDeep,
            )
        }
    }
}

@Composable
fun InterchangeChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = null,
                tint = GoBluePrimary,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = GoBlueDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StationSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    placeholder: String = "Search station, locality, or city…",
    modifier: Modifier = Modifier,
    elevated: Boolean = true,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = GoWhite,
        shadowElevation = if (elevated) 6.dp else 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = GoBluePrimary,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.testTag("search_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = GoTextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = GoBluePrimary,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            ),
            textStyle = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("station_search_input"),
        )
    }
}

fun openStationNavigation(context: Context, station: MetroStation) {
    val label = Uri.encode("${station.name} Metro Station (Proposed Line 5)")
    val geoUri = Uri.parse("geo:${station.latitude},${station.longitude}?q=${station.latitude},${station.longitude}($label)")
    val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)

    if (geoIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(geoIntent)
    } else {
        val webUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&destination=${station.latitude},${station.longitude}"
        )
        val webIntent = Intent(Intent.ACTION_VIEW, webUri)
        runCatching { context.startActivity(webIntent) }.onFailure {
            Toast.makeText(context, "No maps or browser app found to open directions.", Toast.LENGTH_SHORT).show()
        }
    }
}

fun shareStationInfo(context: Context, station: MetroStation) {
    val coords = "${station.latitude}, ${station.longitude}"
    val message = buildString {
        appendLine("${station.name} — Mumbai Metro Line 5 (${station.code})")
        appendLine("Status: ${station.status.displayLabel}")
        appendLine("Area: ${station.localArea}")
        appendLine("Phase: ${station.phase.label}")
        if (station.interchange != null) {
            appendLine("Planned Interchange: ${station.interchange}")
        }
        appendLine("Coordinates: $coords")
        append("Maps: https://maps.google.com/?q=${station.latitude},${station.longitude}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${station.name} (Metro Line 5 Proposed)")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share ${station.name}"))
    }
}

fun copyStationCoordinates(context: Context, station: MetroStation) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val text = "${station.latitude}, ${station.longitude}"
    clipboard?.setPrimaryClip(ClipData.newPlainText("${station.name} coordinates", text))
    Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
}

fun openLocationSettings(context: Context) {
    runCatching {
        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    }
}

package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GpsUiState
import com.example.data.MetroLine5Repository
import com.example.data.MetroStation
import com.example.data.StationPhase
import com.example.ui.MainUiState
import com.example.ui.MapViewMode
import com.example.ui.components.DistanceBadge
import com.example.ui.components.StationSearchField
import com.example.ui.components.StationStatusBadge
import com.example.ui.components.openStationNavigation
import com.example.ui.theme.GoBlueDeep
import com.example.ui.theme.GoBluePrimary
import com.example.ui.theme.GoBlueSky
import com.example.ui.theme.GoBlueSoft
import com.example.ui.theme.GoTextMuted
import com.example.ui.theme.GoWhite
import com.example.ui.theme.Line5Orange
import com.example.ui.theme.PlusJakartaSans
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private const val TILE_SIZE = 256.0
private const val MIN_ZOOM = 11.2
private const val MAX_ZOOM = 16.5
private const val DEFAULT_CENTER_LAT = 19.252
private const val DEFAULT_CENTER_LNG = 73.058
private const val DEFAULT_ZOOM = 12.1

// Geographic bounds clamping for Thane–Bhiwandi–Kalyan corridor area
private const val MIN_LAT = 19.12
private const val MAX_LAT = 19.38
private const val MIN_LNG = 72.88
private const val MAX_LNG = 73.24

private object MapTileCache {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheKb = (maxKb / 10).coerceIn(4096, 24576)

    private val memoryCache = object : LruCache<String, Bitmap>(cacheKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private val failedKeys = mutableSetOf<String>()

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    fun get(key: String): Bitmap? = synchronized(memoryCache) { memoryCache.get(key) }

    fun put(key: String, bitmap: Bitmap) {
        synchronized(memoryCache) { memoryCache.put(key, bitmap) }
    }

    fun isFailed(key: String): Boolean = synchronized(failedKeys) { failedKeys.contains(key) }

    fun markFailed(key: String) {
        synchronized(failedKeys) {
            if (failedKeys.size > 200) failedKeys.clear()
            failedKeys.add(key)
        }
    }

    suspend fun fetchTile(z: Int, x: Int, y: Int): Bitmap? = withContext(Dispatchers.IO) {
        val key = "$z/$x/$y"
        get(key)?.let { return@withContext it }
        if (isFailed(key)) return@withContext null

        val url = "https://basemaps.cartocdn.com/rastertiles/voyager/$z/$x/$y.png"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "GoLocationNameAndroid/1.0 (Metro Line 5 Finder)")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    markFailed(key)
                    return@withContext null
                }
                val bytes = response.body?.bytes() ?: return@withContext null
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                if (bitmap != null) {
                    put(key, bitmap)
                }
                bitmap
            }
        } catch (_: Exception) {
            markFailed(key)
            null
        }
    }
}

private fun lngToWorldX(lng: Double, zoom: Double): Double {
    val scale = TILE_SIZE * 2.0.pow(zoom)
    return (lng + 180.0) / 360.0 * scale
}

private fun latToWorldY(lat: Double, zoom: Double): Double {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clamped)
    val scale = TILE_SIZE * 2.0.pow(zoom)
    return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * scale
}

private fun worldXToLng(worldX: Double, zoom: Double): Double {
    val scale = TILE_SIZE * 2.0.pow(zoom)
    return worldX / scale * 360.0 - 180.0
}

private fun worldYToLat(worldY: Double, zoom: Double): Double {
    val scale = TILE_SIZE * 2.0.pow(zoom)
    val n = PI - 2.0 * PI * worldY / scale
    return Math.toDegrees(atan(sinh(n)))
}

// Approximate river/creek contours for crisp offline schematic fallback
private val thaneCreekPoints = listOf(
    19.205 to 72.999,
    19.222 to 73.001,
    19.235 to 73.008,
    19.242 to 73.025,
    19.248 to 73.055,
    19.250 to 73.090,
    19.247 to 73.112,
    19.240 to 73.132,
    19.232 to 73.152,
)

@Composable
fun MapScreen(
    uiState: MainUiState,
    focusStationId: String?,
    onFocusHandled: () -> Unit,
    onSelectStation: (String) -> Unit,
    onOpenDetails: (MetroStation) -> Unit,
    onMapModeChange: (MapViewMode) -> Unit,
    onPhaseFilterChange: (StationPhase?) -> Unit,
    onRequestLocation: () -> Unit,
    onRefreshLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var centerLat by remember { mutableDoubleStateOf(DEFAULT_CENTER_LAT) }
    var centerLng by remember { mutableDoubleStateOf(DEFAULT_CENTER_LNG) }
    var zoom by remember { mutableDoubleStateOf(DEFAULT_ZOOM) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var tileRevision by remember { mutableIntStateOf(0) }
    var showPreviewCard by remember { mutableStateOf(true) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var mapSearchQuery by remember { mutableStateOf("") }
    var pendingCenterOnGps by remember { mutableStateOf(false) }

    val selectedStation = uiState.selectedMapStation
    val displayedStations = remember(uiState.allStations, uiState.mapPhaseFilter) {
        if (uiState.mapPhaseFilter == null) uiState.allStations
        else uiState.allStations.filter { it.phase == uiState.mapPhaseFilter }
    }

    val latestDisplayedStations by rememberUpdatedState(displayedStations)
    val latestCanvasSize by rememberUpdatedState(canvasSize)
    val latestOnSelectStation by rememberUpdatedState(onSelectStation)

    // Focus camera when coming from Home/Stations/Detail "View on Map"
    LaunchedEffect(focusStationId) {
        if (focusStationId != null) {
            MetroLine5Repository.getById(focusStationId)?.let { st ->
                centerLat = st.latitude
                centerLng = st.longitude
                zoom = 13.6
                onSelectStation(st.id)
                showPreviewCard = true
            }
            onFocusHandled()
        }
    }

    // Auto-center once GPS fix arrives after tapping the GPS button
    LaunchedEffect(uiState.userLocation, pendingCenterOnGps) {
        val loc = uiState.userLocation
        if (pendingCenterOnGps && loc != null) {
            centerLat = loc.latitude.coerceIn(MIN_LAT, MAX_LAT)
            centerLng = loc.longitude.coerceIn(MIN_LNG, MAX_LNG)
            zoom = 13.8
            pendingCenterOnGps = false
        }
    }

    // Clear pending flag if GPS fails or permission denied
    LaunchedEffect(uiState.gpsState) {
        if (pendingCenterOnGps && (uiState.gpsState is GpsUiState.PermissionRequired ||
                uiState.gpsState is GpsUiState.GpsDisabled ||
                uiState.gpsState is GpsUiState.Error)
        ) {
            pendingCenterOnGps = false
        }
    }

    // Load visible OpenStreetMap/CartoDB tiles asynchronously when in STREET mode
    val tileZoom = zoom.roundToInt().coerceIn(11, 16)
    LaunchedEffect(uiState.mapViewMode, tileZoom, centerLat, centerLng, canvasSize) {
        if (uiState.mapViewMode != MapViewMode.STREET || canvasSize.width == 0 || canvasSize.height == 0) {
            return@LaunchedEffect
        }
        val tileZoomD = tileZoom.toDouble()
        val scaleFactor = 2.0.pow(zoom - tileZoomD)
        val tilePxOnScreen = TILE_SIZE * scaleFactor
        val centerWorldX = lngToWorldX(centerLng, tileZoomD)
        val centerWorldY = latToWorldY(centerLat, tileZoomD)
        val halfW = (canvasSize.width / 2.0) / scaleFactor
        val halfH = (canvasSize.height / 2.0) / scaleFactor
        val minTx = floor((centerWorldX - halfW) / TILE_SIZE).toInt()
        val maxTx = ceil((centerWorldX + halfW) / TILE_SIZE).toInt()
        val minTy = floor((centerWorldY - halfH) / TILE_SIZE).toInt()
        val maxTy = ceil((centerWorldY + halfH) / TILE_SIZE).toInt()
        val maxIdx = (1 shl tileZoom) - 1

        if ((maxTx - minTx + 1) * (maxTy - minTy + 1) > 40) return@LaunchedEffect
        if (tilePxOnScreen < 120.0) return@LaunchedEffect

        for (tx in minTx..maxTx) {
            if (tx !in 0..maxIdx) continue
            for (ty in minTy..maxTy) {
                if (ty !in 0..maxIdx) continue
                val key = "$tileZoom/$tx/$ty"
                if (MapTileCache.get(key) == null && !MapTileCache.isFailed(key)) {
                    scope.launch {
                        val bmp = MapTileCache.fetchTile(tileZoom, tx, ty)
                        if (bmp != null) tileRevision++
                    }
                }
            }
        }
    }

    val markerHitRadiusPx = with(density) { 28.dp.toPx() }
    val selectedDistKm = uiState.userLocation?.let {
        MetroLine5Repository.distanceKm(it.latitude, it.longitude, selectedStation.latitude, selectedStation.longitude)
    }
    val isGpsLoading = uiState.gpsState is GpsUiState.Loading

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEAF2FC)),
    ) {
        // Interactive Canvas Map (stable pointerInput keys prevent gesture cancellation mid-drag!)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val currentZoom = zoom
                        val newZoom = (currentZoom + ln(zoomChange.toDouble()) / ln(2.0))
                            .coerceIn(MIN_ZOOM, MAX_ZOOM)
                        val oldWorldX = lngToWorldX(centerLng, newZoom)
                        val oldWorldY = latToWorldY(centerLat, newZoom)
                        centerLng = worldXToLng(oldWorldX - pan.x, newZoom).coerceIn(MIN_LNG, MAX_LNG)
                        centerLat = worldYToLat(oldWorldY - pan.y, newZoom).coerceIn(MIN_LAT, MAX_LAT)
                        zoom = newZoom
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = { tapOffset ->
                            val sz = latestCanvasSize
                            if (sz.width > 0 && sz.height > 0) {
                                val oldZoom = zoom
                                val newZoom = (oldZoom + 1.0).coerceAtMost(MAX_ZOOM)
                                val tapWorldX = lngToWorldX(centerLng, oldZoom) + (tapOffset.x - sz.width / 2.0)
                                val tapWorldY = latToWorldY(centerLat, oldZoom) + (tapOffset.y - sz.height / 2.0)
                                centerLng = worldXToLng(tapWorldX, oldZoom).coerceIn(MIN_LNG, MAX_LNG)
                                centerLat = worldYToLat(tapWorldY, oldZoom).coerceIn(MIN_LAT, MAX_LAT)
                                zoom = newZoom
                            }
                        },
                        onTap = { tapOffset ->
                            val sz = latestCanvasSize
                            val stations = latestDisplayedStations
                            val centerWorldX = lngToWorldX(centerLng, zoom)
                            val centerWorldY = latToWorldY(centerLat, zoom)
                            val hit = stations.minByOrNull { st ->
                                val sx = (lngToWorldX(st.longitude, zoom) - centerWorldX + sz.width / 2.0).toFloat()
                                val sy = (latToWorldY(st.latitude, zoom) - centerWorldY + sz.height / 2.0).toFloat()
                                hypot(tapOffset.x - sx, tapOffset.y - sy)
                            }
                            if (hit != null) {
                                val sx = (lngToWorldX(hit.longitude, zoom) - centerWorldX + sz.width / 2.0).toFloat()
                                val sy = (latToWorldY(hit.latitude, zoom) - centerWorldY + sz.height / 2.0).toFloat()
                                if (hypot(tapOffset.x - sx, tapOffset.y - sy) <= markerHitRadiusPx) {
                                    latestOnSelectStation(hit.id)
                                    showPreviewCard = true
                                } else {
                                    showPreviewCard = !showPreviewCard
                                }
                            }
                        },
                    )
                }
                .testTag("interactive_metro_map"),
        ) {
            // Force redraw when async tiles arrive
            val rev = tileRevision
            val w = size.width
            val h = size.height
            val centerWX = lngToWorldX(centerLng, zoom)
            val centerWY = latToWorldY(centerLat, zoom)

            fun toScreen(lat: Double, lng: Double): Offset {
                return Offset(
                    x = (lngToWorldX(lng, zoom) - centerWX + w / 2.0).toFloat(),
                    y = (latToWorldY(lat, zoom) - centerWY + h / 2.0).toFloat(),
                )
            }

            // 1. Base architectural blue-and-white grid (always visible offline & schematic)
            drawRect(color = Color(0xFFF0F5FD))
            val gridStep = 48.dp.toPx()
            val gridColor = Color(0xFFDCE8F8)
            var gx = (-(centerWX % gridStep)).toFloat()
            while (gx < w) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1.dp.toPx())
                gx += gridStep
            }
            var gy = (-(centerWY % gridStep)).toFloat()
            while (gy < h) {
                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1.dp.toPx())
                gy += gridStep
            }

            // Thane Creek / Ulhas River subtle blue contour for geographic context
            if (thaneCreekPoints.size > 1) {
                val riverPath = Path()
                val first = toScreen(thaneCreekPoints.first().first, thaneCreekPoints.first().second)
                riverPath.moveTo(first.x, first.y)
                for (i in 1 until thaneCreekPoints.size) {
                    val p = toScreen(thaneCreekPoints[i].first, thaneCreekPoints[i].second)
                    riverPath.lineTo(p.x, p.y)
                }
                drawPath(
                    path = riverPath,
                    color = Color(0xFFCDE2FA),
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            // Hub watermarks in schematic mode
            if (uiState.mapViewMode == MapViewMode.SCHEMATIC) {
                val hubStyle = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = GoBluePrimary.copy(alpha = 0.14f),
                    letterSpacing = 2.sp,
                )
                val hubs = listOf(
                    Triple("THANE", 19.205, 72.972),
                    Triple("BHIWANDI", 19.308, 73.060),
                    Triple("KALYAN", 19.222, 73.132),
                )
                hubs.forEach { (label, lat, lng) ->
                    val p = toScreen(lat, lng)
                    val measured = textMeasurer.measure(label, hubStyle)
                    drawText(
                        measured,
                        topLeft = Offset(p.x - measured.size.width / 2f, p.y - measured.size.height / 2f),
                    )
                }
            }

            // 2. Real Slippy Map Tiles (CartoDB Voyager light blue/white aesthetic)
            if (uiState.mapViewMode == MapViewMode.STREET && rev >= 0) {
                val tZoomD = tileZoom.toDouble()
                val scaleFactor = 2.0.pow(zoom - tZoomD)
                val tileCenterWX = lngToWorldX(centerLng, tZoomD)
                val tileCenterWY = latToWorldY(centerLat, tZoomD)
                val halfW = (w / 2.0) / scaleFactor
                val halfH = (h / 2.0) / scaleFactor
                val minTx = floor((tileCenterWX - halfW) / TILE_SIZE).toInt()
                val maxTx = ceil((tileCenterWX + halfW) / TILE_SIZE).toInt()
                val minTy = floor((tileCenterWY - halfH) / TILE_SIZE).toInt()
                val maxTy = ceil((tileCenterWY + halfH) / TILE_SIZE).toInt()
                val maxIdx = (1 shl tileZoom) - 1

                for (tx in minTx..maxTx) {
                    if (tx !in 0..maxIdx) continue
                    for (ty in minTy..maxTy) {
                        if (ty !in 0..maxIdx) continue
                        val bmp = MapTileCache.get("$tileZoom/$tx/$ty") ?: continue
                        val left = ((tx * TILE_SIZE - tileCenterWX) * scaleFactor + w / 2.0).roundToInt()
                        val top = ((ty * TILE_SIZE - tileCenterWY) * scaleFactor + h / 2.0).roundToInt()
                        val right = (((tx + 1) * TILE_SIZE - tileCenterWX) * scaleFactor + w / 2.0).roundToInt()
                        val bottom = (((ty + 1) * TILE_SIZE - tileCenterWY) * scaleFactor + h / 2.0).roundToInt()
                        drawImage(
                            image = bmp.asImageBitmap(),
                            dstOffset = IntOffset(left, top),
                            dstSize = IntSize((right - left).coerceAtLeast(1), (bottom - top).coerceAtLeast(1)),
                        )
                    }
                }
            }

            // 3. Draw Metro Line 5 corridor path (solid-underlay + dashed for proposed/under dev)
            val allStations = uiState.allStations
            if (allStations.size > 1) {
                val p1Stations = allStations.filter { it.phase == StationPhase.PHASE_1 }
                val p2Bridge = listOfNotNull(p1Stations.lastOrNull()) + allStations.filter { it.phase == StationPhase.PHASE_2 }

                // Phase 1 corridor (Under Development)
                if (p1Stations.size > 1) {
                    val path1 = Path().apply {
                        val s0 = toScreen(p1Stations.first().latitude, p1Stations.first().longitude)
                        moveTo(s0.x, s0.y)
                        p1Stations.drop(1).forEach { st ->
                            val p = toScreen(st.latitude, st.longitude)
                            lineTo(p.x, p.y)
                        }
                    }
                    drawPath(
                        path = path1,
                        color = GoWhite,
                        style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    drawPath(
                        path = path1,
                        color = Line5Orange,
                        style = Stroke(
                            width = 5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f),
                        ),
                    )
                }

                // Phase 2 corridor (Proposed)
                if (p2Bridge.size > 1) {
                    val path2 = Path().apply {
                        val s0 = toScreen(p2Bridge.first().latitude, p2Bridge.first().longitude)
                        moveTo(s0.x, s0.y)
                        p2Bridge.drop(1).forEach { st ->
                            val p = toScreen(st.latitude, st.longitude)
                            lineTo(p.x, p.y)
                        }
                    }
                    drawPath(
                        path = path2,
                        color = GoWhite.copy(alpha = 0.9f),
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    drawPath(
                        path = path2,
                        color = GoBluePrimary,
                        style = Stroke(
                            width = 4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f),
                        ),
                    )
                }
            }

            // 4. Current User GPS Blue Dot
            uiState.userLocation?.let { loc ->
                val userPt = toScreen(loc.latitude, loc.longitude)
                drawCircle(
                    color = GoBlueSky.copy(alpha = 0.18f),
                    radius = 22.dp.toPx(),
                    center = userPt,
                )
                drawCircle(
                    color = GoWhite,
                    radius = 9.dp.toPx(),
                    center = userPt,
                )
                drawCircle(
                    color = GoBluePrimary,
                    radius = 6.5.dp.toPx(),
                    center = userPt,
                )
            }

            // 5. Station Markers & Readable Labels
            val labelStyle = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = GoBlueDeep,
            )
            val selectedLabelStyle = labelStyle.copy(
                fontSize = 12.sp,
                color = GoWhite,
            )

            displayedStations.forEach { st ->
                val pt = toScreen(st.latitude, st.longitude)
                if (pt.x < -80 || pt.x > w + 80 || pt.y < -80 || pt.y > h + 80) return@forEach

                val isSelected = st.id == selectedStation.id
                val isPhase1 = st.phase == StationPhase.PHASE_1
                val pinColor = if (isPhase1) Line5Orange else GoBluePrimary

                if (isSelected) {
                    drawCircle(
                        color = pinColor.copy(alpha = 0.24f),
                        radius = 20.dp.toPx(),
                        center = pt,
                    )
                    drawCircle(
                        color = GoWhite,
                        radius = 12.5.dp.toPx(),
                        center = pt,
                    )
                    drawCircle(
                        color = pinColor,
                        radius = 9.dp.toPx(),
                        center = pt,
                    )
                    drawCircle(
                        color = GoWhite,
                        radius = 3.5.dp.toPx(),
                        center = pt,
                    )
                } else {
                    drawCircle(
                        color = GoWhite,
                        radius = 8.5.dp.toPx(),
                        center = pt,
                    )
                    drawCircle(
                        color = pinColor,
                        radius = 5.8.dp.toPx(),
                        center = pt,
                    )
                    if (st.interchange != null) {
                        drawCircle(
                            color = GoWhite,
                            radius = 2.2.dp.toPx(),
                            center = pt,
                        )
                    }
                }

                // Smart labels to prevent clutter at wide zoom
                val showLabel = isSelected ||
                    zoom >= 13.0 ||
                    st.interchange != null ||
                    st.id == "dhamankar_naka" ||
                    st.id == "bhiwandi" ||
                    st.id == "kasheli"

                if (showLabel) {
                    val style = if (isSelected) selectedLabelStyle else labelStyle
                    val layout = textMeasurer.measure(st.name, style)
                    val padH = 6.dp.toPx()
                    val padV = 2.5.dp.toPx()
                    val pillW = layout.size.width + padH * 2
                    val pillH = layout.size.height + padV * 2
                    val pillLeft = pt.x - pillW / 2f
                    val pillTop = pt.y - (if (isSelected) 22.dp.toPx() else 14.dp.toPx()) - pillH

                    drawRoundRect(
                        color = if (isSelected) GoBlueDeep else GoWhite.copy(alpha = 0.94f),
                        topLeft = Offset(pillLeft, pillTop),
                        size = androidx.compose.ui.geometry.Size(pillW, pillH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillH / 2f, pillH / 2f),
                    )
                    drawRoundRect(
                        color = if (isSelected) GoWhite else pinColor.copy(alpha = 0.45f),
                        topLeft = Offset(pillLeft, pillTop),
                        size = androidx.compose.ui.geometry.Size(pillW, pillH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillH / 2f, pillH / 2f),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    drawText(
                        layout,
                        topLeft = Offset(pillLeft + padH, pillTop + padV),
                    )
                }
            }
        }

        // Top Floating Controls HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = statusBarTop + 10.dp, start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = GoWhite.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .align(Alignment.CenterHorizontally),
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Line 5 Corridor Map",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoBlueDeep,
                        )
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
                                text = "Proposed / Not Operational",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    IconButton(
                        onClick = { showSearchDialog = true },
                        modifier = Modifier.testTag("map_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search station on map",
                            tint = GoBluePrimary,
                        )
                    }

                    // Street / Schematic toggle
                    Surface(
                        onClick = {
                            onMapModeChange(
                                if (uiState.mapViewMode == MapViewMode.STREET) MapViewMode.SCHEMATIC
                                else MapViewMode.STREET
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = GoBlueSoft,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("map_mode_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = "Toggle map style",
                                tint = GoBluePrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (uiState.mapViewMode == MapViewMode.STREET) "Street" else "Schematic",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoBlueDeep,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Phase Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.mapPhaseFilter == null,
                        onClick = { onPhaseFilterChange(null) },
                        label = { Text("All (16)", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoBlueDeep,
                            selectedLabelColor = GoWhite,
                            containerColor = GoWhite.copy(alpha = 0.95f),
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("map_filter_all"),
                    )
                    FilterChip(
                        selected = uiState.mapPhaseFilter == StationPhase.PHASE_1,
                        onClick = { onPhaseFilterChange(StationPhase.PHASE_1) },
                        label = { Text("Phase 1 • Dev", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Line5Orange,
                            selectedLabelColor = GoWhite,
                            containerColor = GoWhite.copy(alpha = 0.95f),
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("map_filter_p1"),
                    )
                    FilterChip(
                        selected = uiState.mapPhaseFilter == StationPhase.PHASE_2,
                        onClick = { onPhaseFilterChange(StationPhase.PHASE_2) },
                        label = { Text("Phase 2", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoBluePrimary,
                            selectedLabelColor = GoWhite,
                            containerColor = GoWhite.copy(alpha = 0.95f),
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("map_filter_p2"),
                    )
                }
            }
        }

        // Right-side Map Controls (Zoom In/Out, Fit Corridor, GPS)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 14.dp,
                    bottom = if (showPreviewCard) 224.dp else 44.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GoWhite.copy(alpha = 0.96f),
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column {
                    IconButton(
                        onClick = { zoom = (zoom + 0.7).coerceAtMost(MAX_ZOOM) },
                        modifier = Modifier.testTag("map_zoom_in"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = GoBlueDeep)
                    }
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                            .align(Alignment.CenterHorizontally)
                    )
                    IconButton(
                        onClick = { zoom = (zoom - 0.7).coerceAtLeast(MIN_ZOOM) },
                        modifier = Modifier.testTag("map_zoom_out"),
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = GoBlueDeep)
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = GoWhite.copy(alpha = 0.96f),
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                IconButton(
                    onClick = {
                        centerLat = DEFAULT_CENTER_LAT
                        centerLng = DEFAULT_CENTER_LNG
                        zoom = DEFAULT_ZOOM
                    },
                    modifier = Modifier.testTag("map_fit_corridor"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CenterFocusStrong,
                        contentDescription = "Fit entire Metro Line 5 corridor",
                        tint = GoBluePrimary,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = GoBluePrimary,
                shadowElevation = 6.dp,
            ) {
                IconButton(
                    onClick = {
                        val loc = uiState.userLocation
                        pendingCenterOnGps = true
                        if (loc != null) {
                            centerLat = loc.latitude.coerceIn(MIN_LAT, MAX_LAT)
                            centerLng = loc.longitude.coerceIn(MIN_LNG, MAX_LNG)
                            zoom = 13.8
                            pendingCenterOnGps = false
                            onRefreshLocation()
                        } else if (uiState.hasLocationPermission) {
                            onRefreshLocation()
                        } else {
                            onRequestLocation()
                        }
                    },
                    modifier = Modifier.testTag("map_gps_button"),
                ) {
                    if (isGpsLoading) {
                        CircularProgressIndicator(
                            color = GoWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Icon(
                            imageVector = if (uiState.userLocation != null) Icons.Rounded.GpsFixed else Icons.Rounded.MyLocation,
                            contentDescription = "Center on my GPS location",
                            tint = GoWhite,
                        )
                    }
                }
            }
        }

        // Bottom Attribution & Selected Station Preview Card
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = GoWhite.copy(alpha = 0.9f),
                modifier = Modifier.padding(bottom = 6.dp),
            ) {
                Text(
                    text = if (uiState.mapViewMode == MapViewMode.STREET) {
                        "© OpenStreetMap / CARTO • Dashed: Proposed alignment"
                    } else {
                        "Schematic corridor • Dashed: Proposed alignment"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = GoTextMuted,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }

            AnimatedVisibility(
                visible = showPreviewCard,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GoWhite,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .testTag("map_station_preview_card"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = selectedStation.code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GoBluePrimary,
                                    )
                                    Text(
                                        text = "• ${selectedStation.city.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoTextMuted,
                                    )
                                }
                                Text(
                                    text = selectedStation.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = selectedStation.localArea,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (selectedDistKm != null) {
                                DistanceBadge(distanceKm = selectedDistKm)
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        StationStatusBadge(status = selectedStation.status)
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { openStationNavigation(context, selectedStation) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoBluePrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_preview_navigate"),
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Navigate", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onOpenDetails(selectedStation) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_preview_details"),
                            ) {
                                Text("Details", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Station Search & Jump Dialog on Map
    if (showSearchDialog) {
        val q = mapSearchQuery.trim().lowercase()
        val matches = remember(uiState.allStations, q) {
            if (q.isEmpty()) uiState.allStations
            else uiState.allStations.filter { st ->
                st.name.lowercase().contains(q) ||
                    st.localArea.lowercase().contains(q) ||
                    st.city.label.lowercase().contains(q) ||
                    st.code.lowercase().contains(q)
            }
        }
        Dialog(
            onDismissRequest = { showSearchDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GoWhite,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 480.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Jump to Station",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoBlueDeep,
                        )
                        IconButton(
                            onClick = { showSearchDialog = false },
                            modifier = Modifier.testTag("map_search_close"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    StationSearchField(
                        query = mapSearchQuery,
                        onQueryChange = { mapSearchQuery = it },
                        onClear = { mapSearchQuery = "" },
                        placeholder = "Search Metro Line 5 station…",
                        elevated = false,
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        items(matches, key = { it.id }) { st ->
                            Surface(
                                onClick = {
                                    centerLat = st.latitude
                                    centerLng = st.longitude
                                    zoom = 13.8
                                    onSelectStation(st.id)
                                    showPreviewCard = true
                                    showSearchDialog = false
                                    mapSearchQuery = ""
                                },
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("map_jump_${st.id}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${st.code} • ${st.name}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoBlueDeep,
                                        )
                                        Text(
                                            text = "${st.city.label} • ${st.status.badgeShort} (Not Operational)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GoTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    uiState.userLocation?.let { loc ->
                                        DistanceBadge(
                                            distanceKm = MetroLine5Repository.distanceKm(
                                                loc.latitude, loc.longitude, st.latitude, st.longitude
                                            )
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

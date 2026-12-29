package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CityHub
import com.example.data.GpsUiState
import com.example.data.MetroLine5Repository
import com.example.data.MetroStation
import com.example.data.StationPhase
import com.example.data.UserLocation
import com.example.location.LocationTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StationFilter(val label: String) {
    ALL("All (16)"),
    PHASE_1("Phase 1"),
    PHASE_2("Phase 2"),
    THANE("Thane"),
    BHIWANDI("Bhiwandi"),
    KALYAN("Kalyan"),
    INTERCHANGE("Interchange"),
}

enum class MapViewMode {
    STREET,
    SCHEMATIC,
}

data class StationWithDistance(
    val station: MetroStation,
    val distanceKm: Double?,
)

data class MainUiState(
    val allStations: List<MetroStation> = MetroLine5Repository.stations,
    val searchQuery: String = "",
    val activeFilter: StationFilter = StationFilter.ALL,
    val sortByNearest: Boolean = false,
    val selectedMapStationId: String = "dhamankar_naka",
    val mapViewMode: MapViewMode = MapViewMode.STREET,
    val mapPhaseFilter: StationPhase? = null,
    val gpsState: GpsUiState = GpsUiState.Idle,
    val userLocation: UserLocation? = null,
    val hasLocationPermission: Boolean = false,
) {
    val filteredStations: List<StationWithDistance>
        get() {
            val q = searchQuery.trim().lowercase()
            val loc = userLocation
            val matched = allStations.filter { st ->
                val matchesFilter = when (activeFilter) {
                    StationFilter.ALL -> true
                    StationFilter.PHASE_1 -> st.phase == StationPhase.PHASE_1
                    StationFilter.PHASE_2 -> st.phase == StationPhase.PHASE_2
                    StationFilter.THANE -> st.city == CityHub.THANE
                    StationFilter.BHIWANDI -> st.city == CityHub.BHIWANDI
                    StationFilter.KALYAN -> st.city == CityHub.KALYAN
                    StationFilter.INTERCHANGE -> st.interchange != null
                }
                val matchesQuery = q.isEmpty() ||
                    st.name.lowercase().contains(q) ||
                    st.localArea.lowercase().contains(q) ||
                    st.city.label.lowercase().contains(q) ||
                    st.code.lowercase().contains(q) ||
                    st.phase.label.lowercase().contains(q) ||
                    (st.interchange?.lowercase()?.contains(q) == true) ||
                    st.landmarks.any { it.lowercase().contains(q) }
                matchesFilter && matchesQuery
            }.map { st ->
                val dist = loc?.let {
                    MetroLine5Repository.distanceKm(it.latitude, it.longitude, st.latitude, st.longitude)
                }
                StationWithDistance(st, dist)
            }
            return if (sortByNearest && loc != null) {
                matched.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
            } else {
                matched.sortedBy { it.station.orderIndex }
            }
        }

    val nearestStation: StationWithDistance?
        get() {
            val loc = userLocation ?: return null
            val (station, dist) = MetroLine5Repository.findNearest(loc.latitude, loc.longitude)
            return StationWithDistance(station, dist)
        }

    val selectedMapStation: MetroStation
        get() = allStations.find { it.id == selectedMapStationId } ?: allStations.first()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val locationTracker = LocationTracker(application.applicationContext)

    private val _uiState = MutableStateFlow(
        MainUiState(hasLocationPermission = locationTracker.hasLocationPermission())
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        if (locationTracker.hasLocationPermission()) {
            refreshLocation()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }

    fun onFilterSelected(filter: StationFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun toggleSortByNearest() {
        _uiState.update { state ->
            if (state.userLocation == null) state
            else state.copy(sortByNearest = !state.sortByNearest)
        }
    }

    fun selectMapStation(stationId: String) {
        _uiState.update { it.copy(selectedMapStationId = stationId) }
    }

    fun setMapViewMode(mode: MapViewMode) {
        _uiState.update { it.copy(mapViewMode = mode) }
    }

    fun setMapPhaseFilter(phase: StationPhase?) {
        _uiState.update { it.copy(mapPhaseFilter = phase) }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _uiState.update {
            it.copy(
                hasLocationPermission = granted,
                gpsState = if (granted) GpsUiState.Loading else GpsUiState.PermissionRequired,
            )
        }
        if (granted) {
            refreshLocation()
        }
    }

    fun refreshLocation() {
        val hasPerm = locationTracker.hasLocationPermission()
        if (!hasPerm) {
            _uiState.update {
                it.copy(
                    hasLocationPermission = false,
                    gpsState = GpsUiState.PermissionRequired,
                )
            }
            return
        }
        if (!locationTracker.isLocationEnabled()) {
            _uiState.update {
                it.copy(
                    hasLocationPermission = true,
                    gpsState = GpsUiState.GpsDisabled,
                )
            }
            return
        }

        _uiState.update { it.copy(hasLocationPermission = true, gpsState = GpsUiState.Loading) }
        viewModelScope.launch {
            val loc = locationTracker.getCurrentLocation()
            if (loc != null) {
                val (nearest, _) = MetroLine5Repository.findNearest(loc.latitude, loc.longitude)
                _uiState.update {
                    it.copy(
                        userLocation = loc,
                        gpsState = GpsUiState.Available(loc),
                        selectedMapStationId = if (it.userLocation == null) nearest.id else it.selectedMapStationId,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        gpsState = GpsUiState.Error("Couldn't acquire a GPS fix. Move outdoors or check location settings.")
                    )
                }
            }
        }
    }

    fun distanceTo(station: MetroStation): Double? {
        val loc = _uiState.value.userLocation ?: return null
        return MetroLine5Repository.distanceKm(loc.latitude, loc.longitude, station.latitude, station.longitude)
    }
}

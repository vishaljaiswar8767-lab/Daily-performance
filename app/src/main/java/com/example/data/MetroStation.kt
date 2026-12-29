package com.example.data

enum class CityHub(val label: String) {
    THANE("Thane"),
    BHIWANDI("Bhiwandi"),
    KALYAN("Kalyan"),
}

enum class StationPhase(val label: String, val shortLabel: String) {
    PHASE_1("Phase 1 • Thane–Bhiwandi", "Phase 1"),
    PHASE_2("Phase 2 • Bhiwandi–Kalyan", "Phase 2"),
}

enum class DevelopmentStatus(
    val displayLabel: String,
    val badgeShort: String,
    val operationalNote: String,
) {
    UNDER_DEVELOPMENT(
        displayLabel = "Under Development • Not Operational",
        badgeShort = "Under Dev",
        operationalNote = "Civil works & systems progressing under MMRDA Phase 1. Not yet open for passenger trains.",
    ),
    PROPOSED(
        displayLabel = "Proposed • Not Operational",
        badgeShort = "Proposed",
        operationalNote = "Planned Metro Line 5 Phase 2 station alignment between Bhiwandi and Kalyan. Not operational.",
    ),
}

data class MetroStation(
    val id: String,
    val code: String,
    val orderIndex: Int,
    val name: String,
    val localArea: String,
    val city: CityHub,
    val phase: StationPhase,
    val status: DevelopmentStatus,
    val latitude: Double,
    val longitude: Double,
    val structureType: String,
    val interchange: String? = null,
    val expectedTimeline: String,
    val landmarks: List<String>,
    val description: String,
)

enum class GpsPermissionStatus {
    UNKNOWN,
    GRANTED,
    DENIED,
}

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val providerName: String,
    val timestampMillis: Long,
)

sealed interface GpsUiState {
    data object Idle : GpsUiState
    data object Loading : GpsUiState
    data class Available(val location: UserLocation) : GpsUiState
    data object PermissionRequired : GpsUiState
    data object GpsDisabled : GpsUiState
    data class Error(val message: String) : GpsUiState
}

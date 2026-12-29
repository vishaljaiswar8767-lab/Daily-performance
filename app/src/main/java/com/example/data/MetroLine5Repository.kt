package com.example.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object MetroLine5Repository {

    const val LINE_LENGTH_KM = "24.9 km"
    const val LINE_NAME = "Mumbai Metro Line 5 (Orange Line)"
    const val AUTHORITY_NAME = "MMRDA"

    /**
     * All 16 proposed/under-development stations along Mumbai Metro Line 5
     * from Kapurbawdi (Thane) through Bhiwandi to Kalyan APMC.
     * None of these stations are currently operational for passenger service.
     */
    val stations: List<MetroStation> = listOf(
        MetroStation(
            id = "kapurbawdi",
            code = "L5-01",
            orderIndex = 1,
            name = "Kapurbawdi",
            localArea = "Ghodbunder Road Junction, Thane West",
            city = CityHub.THANE,
            phase = StationPhase.PHASE_1,
            status = DevelopmentStatus.UNDER_DEVELOPMENT,
            latitude = 19.2146,
            longitude = 72.9779,
            structureType = "Elevated",
            interchange = "Metro Line 4 (Green Line)",
            expectedTimeline = "Phase 1 target after CMRS clearance",
            landmarks = listOf("Kapurbawdi Junction", "Viviana Mall", "Ghodbunder Road"),
            description = "Western terminus of Metro Line 5 serving as a key interchange connecting Thane's Green Line (Line 4) directly toward Bhiwandi.",
        ),
        MetroStation(
            id = "balkum_naka",
            code = "L5-02",
            orderIndex = 2,
            name = "Balkum Naka",
            localArea = "Balkum, Old Agra Road, Thane",
            city = CityHub.THANE,
            phase = StationPhase.PHASE_1,
            status = DevelopmentStatus.UNDER_DEVELOPMENT,
            latitude = 19.2153,
            longitude = 72.9918,
            structureType = "Elevated",
            expectedTimeline = "Phase 1 target after CMRS clearance",
            landmarks = listOf("Balkum Fire Station", "Saket Road", "Majiwada–Bhiwandi Link"),
            description = "Serves dense residential neighborhoods in Balkum and eastern Thane before the corridor crosses Thane Creek toward Kasheli.",
        ),
        MetroStation(
            id = "kasheli",
            code = "L5-03",
            orderIndex = 3,
            name = "Kasheli",
            localArea = "Kasheli Bridge Road, Bhiwandi Taluka",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_1,
            status = DevelopmentStatus.UNDER_DEVELOPMENT,
            latitude = 19.2405,
            longitude = 73.0055,
            structureType = "Elevated",
            expectedTimeline = "Phase 1 target after CMRS clearance",
            landmarks = listOf("Kasheli Creek Bridge", "Kasheli Toll Naka", "Bhiwandi–Thane Road"),
            description = "First stop after crossing the Thane Creek corridor into the Bhiwandi belt, easing daily bus and road congestion.",
        ),
        MetroStation(
            id = "kalher",
            code = "L5-04",
            orderIndex = 4,
            name = "Kalher",
            localArea = "Kalher Main Road, Bhiwandi",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_1,
            status = DevelopmentStatus.UNDER_DEVELOPMENT,
            latitude = 19.2472,
            longitude = 73.0152,
            structureType = "Elevated",
            expectedTimeline = "Phase 1 target after CMRS clearance",
            landmarks = listOf("Kalher Market", "Kasheli–Kalher Highway", "Residential Estates"),
            description = "Elevated Phase 1 station along the rapidly growing Kalher residential and logistics corridor linking Thane with Bhiwandi.",
        ),
        MetroStation(
            id = "purna",
            code = "L5-05",
            orderIndex = 5,
            name = "Purna",
            localArea = "Purna Village Road, Bhiwandi",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_1,
            status = DevelopmentStatus.UNDER_DEVELOPMENT,
            latitude = 19.2563,
            longitude = 73.0278,
            structureType = "Elevated",
            expectedTimeline = "Phase 1 target after CMRS clearance",
            landmarks = listOf("Purna Logistics Belt", "NH-848 Access", "Industrial Parks"),
            description = "Designed to serve Purna's workforce hubs, warehousing clusters, and nearby housing zones along the Bhiwandi–Thane road.",
        ),
        MetroStation(
            id = "anjurphata",
            code = "L5-06",
            orderIndex = 6,
            name = "Anjurphata",
            localArea = "Anjur Phata Junction, Bhiwandi",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_1,
            status = DevelopmentStatus.UNDER_DEVELOPMENT,
            latitude = 19.2728,
            longitude = 73.0413,
            structureType = "Elevated",
            interchange = "Vasai–Diva Suburban Rail (nearby)",
            expectedTimeline = "Phase 1 target after CMRS clearance",
            landmarks = listOf("Anjurphata Junction", "Bhiwandi Road Railway Area", "Narpoli Road"),
            description = "Major junction station in western Bhiwandi providing convenient future access to the Vasai–Diva–Panvel rail corridor.",
        ),
        MetroStation(
            id = "dhamankar_naka",
            code = "L5-07",
            orderIndex = 7,
            name = "Dhamankar Naka",
            localArea = "Dhamankar Naka, Bhiwandi Central",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_1,
            status = DevelopmentStatus.UNDER_DEVELOPMENT,
            latitude = 19.2874,
            longitude = 73.0565,
            structureType = "Elevated",
            expectedTimeline = "Phase 1 terminal (under dev)",
            landmarks = listOf("Dhamankar Naka Circle", "Narpoli Market", "Kalyan–Bhiwandi Highway"),
            description = "Interim Phase 1 eastern terminal inside central Bhiwandi, serving commercial streets, markets, and textile trade hubs.",
        ),
        MetroStation(
            id = "bhiwandi",
            code = "L5-08",
            orderIndex = 8,
            name = "Bhiwandi",
            localArea = "Central Bhiwandi Core",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2932,
            longitude = 73.0638,
            structureType = "Elevated",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Bhiwandi Town Center", "BNCMC Civic Offices", "Old Agra Road"),
            description = "Proposed central city station connecting dense commercial areas of Bhiwandi toward Temghar and Kalyan.",
        ),
        MetroStation(
            id = "gopal_nagar",
            code = "L5-09",
            orderIndex = 9,
            name = "Gopal Nagar",
            localArea = "Gopal Nagar, Bhiwandi",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2845,
            longitude = 73.0735,
            structureType = "Elevated",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Gopal Nagar Locality", "Kalyan Road Corridor", "Local Trade Lanes"),
            description = "Proposed Phase 2 station aligned along the eastern stretch between Bhiwandi core and Temghar.",
        ),
        MetroStation(
            id = "temghar",
            code = "L5-10",
            orderIndex = 10,
            name = "Temghar",
            localArea = "Temghar Pipe Line Road, Bhiwandi",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2726,
            longitude = 73.0891,
            structureType = "Elevated",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Temghar Water Treatment Plant", "Temghar Junction", "Kalyan–Bhiwandi Road"),
            description = "Proposed elevated stop serving the Temghar junction and eastern Bhiwandi suburban neighborhoods.",
        ),
        MetroStation(
            id = "rajnouli",
            code = "L5-11",
            orderIndex = 11,
            name = "Rajnouli",
            localArea = "Rajnouli Village & Junction",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2612,
            longitude = 73.0975,
            structureType = "Elevated",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Rajnouli Bypass", "NH-160 / Agra Road Access", "Warehousing Estates"),
            description = "Connects growing industrial and residential pockets at Rajnouli junction along the Kalyan highway.",
        ),
        MetroStation(
            id = "gove_gaon",
            code = "L5-12",
            orderIndex = 12,
            name = "Gove Gaon",
            localArea = "Gove Gaon MIDC Road",
            city = CityHub.BHIWANDI,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2534,
            longitude = 73.1041,
            structureType = "Elevated",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Gove Gaon MIDC", "Ranjnoli–Kalyan Stretch", "Logistics Complexes"),
            description = "Proposed station catering to commuters working across the Gove Gaon industrial and logistics belt.",
        ),
        MetroStation(
            id = "kon_gaon",
            code = "L5-13",
            orderIndex = 13,
            name = "Kon Gaon",
            localArea = "Kongaon, Kalyan–Bhiwandi Border",
            city = CityHub.KALYAN,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2484,
            longitude = 73.1112,
            structureType = "Elevated",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Kongaon Bridge", "Ulhas River Crossing", "Residential Townships"),
            description = "Gateway station bridging Bhiwandi and Kalyan West across the Ulhas River transit corridor.",
        ),
        MetroStation(
            id = "lal_chowki",
            code = "L5-14",
            orderIndex = 14,
            name = "Lal Chowki",
            localArea = "Lal Chowki, Kalyan West",
            city = CityHub.KALYAN,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2421,
            longitude = 73.1205,
            structureType = "Elevated",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Lal Chowki Square", "Durgadi Fort Approach", "Khadakpada Road"),
            description = "Proposed station anchoring Kalyan West near historic Durgadi Fort and key civic and retail avenues.",
        ),
        MetroStation(
            id = "kalyan_station",
            code = "L5-15",
            orderIndex = 15,
            name = "Kalyan Station",
            localArea = "Kalyan Junction West",
            city = CityHub.KALYAN,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2356,
            longitude = 73.1296,
            structureType = "Elevated",
            interchange = "Central Railway (Kalyan Junction)",
            expectedTimeline = "Phase 2 (proposed / planning)",
            landmarks = listOf("Kalyan Junction Railway Station", "ST Bus Depot", "Shivaji Chowk"),
            description = "Major multimodal hub linking Metro Line 5 with Central Railway's suburban and outstation train network.",
        ),
        MetroStation(
            id = "kalyan_apmc",
            code = "L5-16",
            orderIndex = 16,
            name = "Kalyan APMC",
            localArea = "APMC Market, Kalyan West",
            city = CityHub.KALYAN,
            phase = StationPhase.PHASE_2,
            status = DevelopmentStatus.PROPOSED,
            latitude = 19.2437,
            longitude = 73.1392,
            structureType = "Elevated",
            interchange = "Proposed Metro Line 12 (Taloja)",
            expectedTimeline = "Phase 2 terminus (proposed)",
            landmarks = listOf("Kalyan APMC Market", "Murbad Road", "Line 12 Interchange Zone"),
            description = "Eastern terminus of Metro Line 5 with planned connectivity to Metro Line 12 toward Dombivli and Taloja.",
        ),
    )

    fun getById(id: String): MetroStation? = stations.find { it.id == id }

    fun getNeighbors(station: MetroStation): Pair<MetroStation?, MetroStation?> {
        val idx = stations.indexOfFirst { it.id == station.id }
        if (idx == -1) return null to null
        val prev = stations.getOrNull(idx - 1)
        val next = stations.getOrNull(idx + 1)
        return prev to next
    }

    /** Haversine distance in kilometers. */
    fun distanceKm(
        fromLat: Double,
        fromLng: Double,
        toLat: Double,
        toLng: Double,
    ): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(toLat - fromLat)
        val dLng = Math.toRadians(toLng - fromLng)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(fromLat)) * cos(Math.toRadians(toLat)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun formatDistance(km: Double): String {
        return when {
            km < 1.0 -> "${(km * 1000).roundToInt()} m"
            km < 10.0 -> String.format("%.1f km", km)
            else -> "${km.roundToInt()} km"
        }
    }

    fun formatCoords(lat: Double, lng: Double): String {
        return String.format("%.4f°N, %.4f°E", lat, lng)
    }

    fun estimateDriveMinutes(km: Double): Int {
        // Rough urban average ~22 km/h across Thane-Bhiwandi-Kalyan arterial roads
        val mins = (km / 22.0 * 60.0).roundToInt()
        return mins.coerceAtLeast(1)
    }

    fun estimateWalkMinutes(km: Double): Int {
        val mins = (km / 4.8 * 60.0).roundToInt()
        return mins.coerceAtLeast(1)
    }

    fun findNearest(lat: Double, lng: Double): Pair<MetroStation, Double> {
        val best = stations.minBy { distanceKm(lat, lng, it.latitude, it.longitude) }
        val dist = distanceKm(lat, lng, best.latitude, best.longitude)
        return best to dist
    }
}

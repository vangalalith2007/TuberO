package com.vjr.tubero.utils

import com.vjr.tubero.R

/**
 * Utility to map machinery type IDs and names to drawable resources.
 */
object MachineryIconMapper {

    /**
     * Map of machinery type IDs to drawable resources.
     */
    private val idMap = mapOf(
        "T001" to R.drawable.t001,
        "T002" to R.drawable.t002,
        "T003" to R.drawable.t003,
        "T004" to R.drawable.t004,
        "T005" to R.drawable.t005,
        "T006" to R.drawable.t006,
        "T007" to R.drawable.t007,
        "T008" to R.drawable.t008,
        "T009" to R.drawable.t009,
        "T010" to R.drawable.t010,
        "T011" to R.drawable.t011,
        "T012" to R.drawable.t012,
        "T013" to R.drawable.t013,
        "T014" to R.drawable.t014,
        "T015" to R.drawable.t015,
        "T016" to R.drawable.t016,
        "T017" to R.drawable.t017
    )

    /**
     * Map of machinery names to drawable resources (Fallback).
     */
    private val nameMap = mapOf(
        "Tractor" to R.drawable.t001,
        "Combine Harvester" to R.drawable.t002,
        "Rotavator/Tiller" to R.drawable.t003,
        "Seeder/Planter" to R.drawable.t004,
        "Plough / Harrow" to R.drawable.t005,
        "Sprayer" to R.drawable.t006,
        "Baler" to R.drawable.t007,
        "Excavator" to R.drawable.t008,
        "Backhoe Loader" to R.drawable.t009,
        "Wheel Loader" to R.drawable.t010,
        "Bulldozer" to R.drawable.t011,
        "Motor Grader" to R.drawable.t012,
        "Crane" to R.drawable.t013,
        "Concrete Mixer" to R.drawable.t014,
        "Road Roller / Compactor" to R.drawable.t015,
        "Forklift" to R.drawable.t016,
        "Drone" to R.drawable.t017
    )

    /**
     * Get the drawable resource ID for a machinery type.
     * @param id The machinery type ID (e.g., "T001")
     * @param name The machinery type name (e.g., "Tractor") - Optional fallback
     * @return The drawable resource ID, or a default gallery icon if not found.
     */
    fun getIconRes(id: String, name: String? = null): Int {
        // 1. Try exact ID match (case-insensitive)
        val resFromId = idMap[id.uppercase()]
        if (resFromId != null) return resFromId

        // 2. Try Name match (case-insensitive fallback)
        if (name != null) {
            val resFromName = nameMap.entries.find { it.key.equals(name, ignoreCase = true) }?.value
            if (resFromName != null) return resFromName
        }

        // 3. Try partial ID match (e.g., if ID is "1" instead of "T001")
        if (id.all { it.isDigit() }) {
            val paddedId = "T" + id.padStart(3, '0')
            val resFromPaddedId = idMap[paddedId]
            if (resFromPaddedId != null) return resFromPaddedId
        }

        // 4. Default fallback
        return android.R.drawable.ic_menu_gallery
    }
}

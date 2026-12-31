package com.example.voltiva

/**
 * One charging place at a station.
 * chargingMinutes is null when the place is free, otherwise it says how long the car has been charging.
 */
data class Spot(
    val number: Int,
    val chargingMinutes: Int?,
) {
    val isFree: Boolean
        get() = chargingMinutes == null
}

/**
 * The places of one station. There is no server, so who is charging is written in stations.json:
 * "spots": [0, 35, 17, 0] means four places, the first and the last one are free.
 */
fun spotsOf(station: Station): List<Spot> {
    val spots = mutableListOf<Spot>()
    var number = 1
    for (minutes in station.spots) {
        if (minutes == 0) {
            spots.add(Spot(number, null))
        } else {
            spots.add(Spot(number, minutes))
        }
        number++
    }
    return spots
}

/** How many of the places are free. */
fun countFreeSpots(spots: List<Spot>): Int {
    var spotCount = 0
    for (spot in spots) {
        if (spot.isFree) {
            spotCount++
        }
    }
    return spotCount
}

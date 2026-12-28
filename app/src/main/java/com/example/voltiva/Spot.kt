package com.example.voltiva

import kotlin.random.Random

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
 * Makes up the places of one station. There is no server, so who is charging is random:
 * about 6 places out of 10 are taken, each for 5 to 90 minutes.
 */
fun generateSpots(count: Int): List<Spot> {
    val spots = mutableListOf<Spot>()
    for (number in 1..count) {
        val isTaken = Random.nextInt(10) < 6
        if (isTaken) {
            val minutes = Random.nextInt(5, 91)
            spots.add(Spot(number, minutes))
        } else {
            spots.add(Spot(number, null))
        }
    }
    return spots
}

// The places made up so far, by station id. They stay the same until the app is closed,
// so the list and the detail screen show the same numbers.
private val spotsByStation = mutableMapOf<String, List<Spot>>()

/** The places of a station: made up the first time, then always the same list. */
fun spotsOf(station: Station): List<Spot> {
    var spots = spotsByStation[station.id]
    if (spots == null) {
        spots = generateSpots(station.spots)
        spotsByStation[station.id] = spots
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

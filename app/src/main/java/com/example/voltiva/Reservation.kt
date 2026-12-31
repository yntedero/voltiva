package com.example.voltiva

import android.content.Context
import androidx.core.content.edit

/** How long a reserved place is held for the user. */
const val RESERVATION_MINUTES = 10

/**
 * The one place the user has reserved.
 * endsAtMillis is the moment the reservation runs out, in milliseconds like System.currentTimeMillis().
 */
data class Reservation(
    val stationId: String,
    val spotNumber: Int,
    val endsAtMillis: Long,
)

private const val PREFS_NAME = "voltiva_reservation"
private const val KEY_STATION_ID = "station_id"
private const val KEY_SPOT_NUMBER = "spot_number"
private const val KEY_ENDS_AT = "ends_at"

/**
 * Reads the saved reservation. Returns null when there is none or when its 10 minutes are over.
 * Only the end time is saved, so the countdown is right even after the app was closed for a while.
 */
fun loadReservation(context: Context): Reservation? {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val stationId = prefs.getString(KEY_STATION_ID, null)
    if (stationId == null) {
        return null
    }
    val reservation = Reservation(
        stationId = stationId,
        spotNumber = prefs.getInt(KEY_SPOT_NUMBER, 0),
        endsAtMillis = prefs.getLong(KEY_ENDS_AT, 0),
    )

    if (secondsLeft(reservation) <= 0) {
        cancelReservation(context)
        return null
    }
    return reservation
}

/**
 * Reserves a place for the next 10 minutes and saves it in the phone.
 * The user can hold only one place, so this returns false and changes nothing when a reservation is already running.
 */
fun reserveSpot(context: Context, stationId: String, spotNumber: Int): Boolean {
    if (loadReservation(context) != null) {
        return false
    }

    val endsAtMillis = System.currentTimeMillis() + RESERVATION_MINUTES * 60 * 1000
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
        putString(KEY_STATION_ID, stationId)
        putInt(KEY_SPOT_NUMBER, spotNumber)
        putLong(KEY_ENDS_AT, endsAtMillis)
    }
    return true
}

/** Forgets the reservation, so the place is free again. */
fun cancelReservation(context: Context) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit { clear() }
}

/** How many seconds the reservation still has. Zero or less means it is over. */
fun secondsLeft(reservation: Reservation): Int {
    val millisLeft = reservation.endsAtMillis - System.currentTimeMillis()
    return (millisLeft / 1000).toInt()
}

/** Turns seconds into the text shown on the screen, for example 125 seconds into "2:05". */
fun formatTimeLeft(seconds: Int): String {
    val minutes = seconds / 60
    val rest = seconds % 60
    var restText = rest.toString()

    // 2:5 -> 2:05
    if (rest < 10) {
        restText = "0" + restText
    }

    return minutes.toString() + ":" + restText
}

/**
 * How many places of the station are free right now.
 * The place the user reserved is not free any more, so it is taken off.
 */
fun countFreeSpotsAt(station: Station, reservation: Reservation?): Int {
    var freeCount = countFreeSpots(spotsOf(station))
    if (reservation != null && reservation.stationId == station.id) {
        freeCount = freeCount - 1
    }
    return freeCount
}

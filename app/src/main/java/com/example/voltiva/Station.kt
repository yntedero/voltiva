package com.example.voltiva

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.text.Collator
import java.util.Locale

/** One charging station, as stored in assets/stations.json. */
@Serializable
data class Station(
    val id: String,
    val name: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val powerKw: Int,
    val connectors: List<String>,
    val open24h: Boolean,
    // How many cars can charge here at once. Every new field in stations.json needs a line here too.
    // One number for every charging place: how many minutes the car has been charging, 0 means free.
    val spots: List<Int>,
)

/** Reads all stations from the bundled assets/stations.json file. */
fun loadStations(context: Context): List<Station> {
    val json = context.assets.open("stations.json").bufferedReader().use { it.readText() }
    return Json.decodeFromString<List<Station>>(json)
}

/**
 * Sorts the stations by name. The list from the file stays as it is, the result is a new list.
 * The Slovak collator puts letters like C and S with a hacek in the right place.
 */
fun sortStations(stations: List<Station>): List<Station> {
    val result = mutableListOf<Station>()
    for (station in stations) {
        result.add(station)
    }

    // sortWith asks this question for pairs of stations: which name comes first?
    val collator = Collator.getInstance(Locale.forLanguageTag("sk"))
    result.sortWith { first, second -> collator.compare(first.name, second.name) }
    return result
}

/** Finds the station with the given id, or null when there is no such station. */
fun findStation(stations: List<Station>, id: String?): Station? {
    for (station in stations) {
        if (station.id == id) {
            return station
        }
    }
    return null
}

/** The string resource with the readable name of a connector value, or of "ALL". */
fun connectorLabel(connector: String): Int = when (connector) {
    "TYPE_2" -> R.string.connector_type_2
    "CCS" -> R.string.connector_ccs
    "CHADEMO" -> R.string.connector_chademo
    else -> error("Unknown connector: $connector")
}

/** The readable connector names of a station in one text, for example "CCS, Typ 2". */
@Composable
fun connectorNames(station: Station): String {
    var text = ""
    for (connector in station.connectors) {
        if (text != "") {
            text += ", "
        }
        text += stringResource(connectorLabel(connector))
    }
    return text
}

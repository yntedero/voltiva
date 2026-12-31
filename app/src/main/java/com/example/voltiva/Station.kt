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
 * Keeps only the stations that match the settings and sorts them by name.
 * The Slovak collator puts letters like C and S with a hacek in the right place.
 */
fun sortStations(stations: List<Station>, settings: AppSettings): List<Station> {
    val result = mutableListOf<Station>()
    for (station in stations) {
        var matches = true
        if (settings.connectorFilter != "ALL" && settings.connectorFilter !in station.connectors) {
            matches = false
        }
        if (settings.onlyOpen24h && !station.open24h) {
            matches = false
        }
        if (matches) {
            result.add(station)
        }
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
    "ALL" -> R.string.connector_all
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

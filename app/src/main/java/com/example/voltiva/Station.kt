package com.example.voltiva

import android.content.Context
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
    val spots: Int,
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
    val collator = Collator.getInstance(Locale.forLanguageTag("sk"))
    return stations
        .filter { settings.connectorFilter == "ALL" || settings.connectorFilter in it.connectors }
        .filter { !settings.onlyOpen24h || it.open24h }
        .sortedWith { first, second -> collator.compare(first.name, second.name) }
}

/** The string resource with the readable name of a connector value, or of "ALL". */
fun connectorLabel(connector: String): Int = when (connector) {
    "ALL" -> R.string.connector_all
    "TYPE_2" -> R.string.connector_type_2
    "CCS" -> R.string.connector_ccs
    "CHADEMO" -> R.string.connector_chademo
    else -> error("Unknown connector: $connector")
}

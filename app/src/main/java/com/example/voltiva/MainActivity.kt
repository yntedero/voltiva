package com.example.voltiva

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.voltiva.ui.theme.VoltivaTheme

/** First screen: the map and the list of charging stations. */
class MainActivity : ComponentActivity() {

    private var stations: List<Station> = emptyList()

    // Compose redraws the screen whenever one of these two values changes.
    private var settings by mutableStateOf(AppSettings())
    private var reservation by mutableStateOf<Reservation?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        stations = loadStations(this)

        setContent {
            VoltivaTheme {
                StationListScreen(
                    stations = sortStations(stations, settings),
                    reservation = reservation,
                    onStationClick = { station -> openStationDetail(station) },
                    onSettingsClick = { startActivity(Intent(this, SettingsActivity::class.java)) },
                )
            }
        }
    }

    // Runs also when the user comes back from another screen, so saved changes show at once.
    override fun onResume() {
        super.onResume()
        settings = loadSettings(this)
        reservation = loadReservation(this)
    }

    private fun openStationDetail(station: Station) {
        val intent = Intent(this, StationDetailActivity::class.java)
        intent.putExtra(StationDetailActivity.EXTRA_STATION_ID, station.id)
        startActivity(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationListScreen(
    stations: List<Station>,
    reservation: Reservation?,
    onStationClick: (Station) -> Unit,
    onSettingsClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                    }
                },
            )
        },
    ) { innerPadding ->
        // BoxWithConstraints tells us how wide the screen is (maxWidth).
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (maxWidth >= 600.dp) {
                // Tablet or a phone turned to landscape: the map on the left, the list on the right.
                Row(modifier = Modifier.fillMaxSize()) {
                    StationMap(stations, onStationClick, Modifier.weight(1f).fillMaxHeight())
                    StationList(stations, reservation, onStationClick, Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                // Phone in portrait: the map on top, the list under it.
                Column(modifier = Modifier.fillMaxSize()) {
                    StationMap(stations, onStationClick, Modifier.fillMaxWidth().height(260.dp))
                    StationList(stations, reservation, onStationClick, Modifier.fillMaxWidth().weight(1f))
                }
            }
        }
    }
}

@Composable
fun StationList(
    stations: List<Station>,
    reservation: Reservation?,
    onStationClick: (Station) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (stations.isEmpty()) {
        Box(modifier = modifier.padding(16.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.empty_list))
        }
        return
    }

    // One column on a narrow list, more columns when there is room.
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(stations, key = { it.id }) { station ->
            StationCard(
                station = station,
                freeCount = countFreeSpotsAt(station, reservation),
                onClick = { onStationClick(station) },
            )
        }
    }
}

@Composable
fun StationCard(station: Station, freeCount: Int, onClick: () -> Unit) {
    val connectorText = connectorNames(station)

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(station.name, style = MaterialTheme.typography.titleMedium)
            Text(station.city)
            Text(connectorText)
            Text(stringResource(R.string.spots_free, freeCount, station.spots.size))
        }
    }
}

// The preview shows only one card. The map needs a real device, so it is not in the preview.
@Preview(showBackground = true)
@Composable
fun StationCardPreview() {
    val station = Station(
        id = "bb-2", name = "Nabíjačka Európa", address = "Na Troskách, Banská Bystrica", city = "Banská Bystrica",
        latitude = 48.7378, longitude = 19.1521, powerKw = 150,
        connectors = listOf("CCS", "TYPE_2"), open24h = true, spots = listOf(0, 35, 0, 12),
    )
    VoltivaTheme {
        StationCard(station = station, freeCount = 2, onClick = {})
    }
}

package com.example.voltiva

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.voltiva.ui.theme.VoltivaTheme

/** Second screen: everything about one station, its charging places and the reservation. */
class StationDetailActivity : ComponentActivity() {

    // Compose redraws the screen whenever one of these two values changes.
    private var reservation by mutableStateOf<Reservation?>(null)
    private var timeLeftSeconds by mutableStateOf(0)

    // The handler runs tick once a second while the screen is visible, so the countdown moves.
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            refreshReservation()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val stationId = intent.getStringExtra(EXTRA_STATION_ID)
        val station = findStation(loadStations(this), stationId)
        if (station == null) {
            finish()
            return
        }

        setContent {
            VoltivaTheme {
                StationDetailScreen(
                    station = station,
                    spots = spotsOf(station),
                    reservation = reservation,
                    timeLeftSeconds = timeLeftSeconds,
                    onBackClick = { finish() },
                    onOpenInMapsClick = { openInMaps(station) },
                    onReserveClick = { spot -> reserve(station, spot) },
                    onCancelClick = {
                        cancelReservation(this)
                        refreshReservation()
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }

    /** Reads the reservation again, so the screen shows the truth: the time left, or nothing when it ran out. */
    private fun refreshReservation() {
        val saved = loadReservation(this)
        reservation = saved
        if (saved == null) {
            timeLeftSeconds = 0
        } else {
            timeLeftSeconds = secondsLeft(saved)
        }
    }

    private fun reserve(station: Station, spot: Spot) {
        val wasReserved = reserveSpot(this, station.id, spot.number)
        if (!wasReserved) {
            Toast.makeText(this, R.string.already_reserved, Toast.LENGTH_SHORT).show()
        }
        refreshReservation()
    }

    private fun openInMaps(station: Station) {
        val uri = "geo:0,0?q=${station.latitude},${station.longitude}(${Uri.encode(station.name)})".toUri()
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_maps_app, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_STATION_ID = "station_id"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationDetailScreen(
    station: Station,
    spots: List<Spot>,
    reservation: Reservation?,
    timeLeftSeconds: Int,
    onBackClick: () -> Unit,
    onOpenInMapsClick: () -> Unit,
    onReserveClick: (Spot) -> Unit,
    onCancelClick: () -> Unit,
) {
    val connectorText = connectorNames(station)

    val freeCount = countFreeSpotsAt(station, reservation)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(station.name) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_ev_station),
                contentDescription = stringResource(R.string.station_image),
            )
            Text(station.address)
            Text(stringResource(R.string.power_kw, station.powerKw))
            Text(stringResource(R.string.connectors, connectorText))
            Text(stringResource(if (station.open24h) R.string.open_24h_yes else R.string.open_24h_no))
            Text(stringResource(R.string.spots_free, freeCount, station.spots.size))
            Button(onClick = onOpenInMapsClick) {
                Text(stringResource(R.string.open_in_maps))
            }

            Text(stringResource(R.string.spots_title), style = MaterialTheme.typography.titleMedium)
            for (spot in spots) {
                val isMine = reservation != null &&
                    reservation.stationId == station.id &&
                    reservation.spotNumber == spot.number

                SpotRow(
                    spot = spot,
                    isMine = isMine,
                    canReserve = reservation == null,
                    timeLeftSeconds = timeLeftSeconds,
                    onReserveClick = { onReserveClick(spot) },
                    onCancelClick = onCancelClick,
                )
            }
        }
    }
}

/** One line of the places list: the place number, what is happening there and the button that fits. */
@Composable
fun SpotRow(
    spot: Spot,
    isMine: Boolean,
    canReserve: Boolean,
    timeLeftSeconds: Int,
    onReserveClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    // Three cases: my reserved place, somebody is charging here, or the place is free.
    val statusText: String
    if (isMine) {
        statusText = stringResource(R.string.spot_reserved, formatTimeLeft(timeLeftSeconds))
    } else if (spot.chargingMinutes != null) {
        statusText = stringResource(R.string.spot_charging, spot.chargingMinutes)
    } else {
        statusText = stringResource(R.string.spot_free)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.spot_number, spot.number))
            Text(statusText, style = MaterialTheme.typography.bodySmall)
        }

        if (isMine) {
            OutlinedButton(onClick = onCancelClick) {
                Text(stringResource(R.string.cancel_reservation))
            }
        } else if (spot.isFree) {
            // With one reservation running the button stays visible but cannot be pressed.
            Button(onClick = onReserveClick, enabled = canReserve) {
                Text(stringResource(R.string.reserve))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StationDetailScreenPreview() {
    val station = Station(
        id = "bb-9", name = "Nabijacka Kremnicka", address = "Kremnicka, Banska Bystrica", city = "Banska Bystrica",
        latitude = 48.7230, longitude = 19.1200, powerKw = 150,
        connectors = listOf("CCS", "CHADEMO", "TYPE_2"), open24h = true, spots = listOf(0, 35, 0, 12),
    )
    VoltivaTheme {
        StationDetailScreen(
            station = station,
            spots = listOf(Spot(1, null), Spot(2, 35), Spot(3, null), Spot(4, 12)),
            reservation = Reservation(stationId = "bb-9", spotNumber = 3, endsAtMillis = 0),
            timeLeftSeconds = 432,
            onBackClick = {},
            onOpenInMapsClick = {},
            onReserveClick = {},
            onCancelClick = {},
        )
    }
}

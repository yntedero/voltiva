package com.example.voltiva

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

// The middle of Banska Bystrica. The map starts here.
private const val START_LATITUDE = 48.7363
private const val START_LONGITUDE = 19.1462
private const val START_ZOOM = 12.5

// The name this app uses when it asks the OpenStreetMap server for the map pictures.
private const val MAP_USER_AGENT = "Voltiva/1.0 (Android; student project)"

/**
 * The map with one marker for every station.
 *
 * The map itself is an old style Android view (MapView from the osmdroid library),
 * AndroidView puts it into a Compose screen.
 */
@Composable
fun StationMap(
    stations: List<Station>,
    onStationClick: (Station) -> Unit,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        // clipToBounds: without it the map draws over the list under it.
        modifier = modifier.clipToBounds(),
        // factory runs once and creates the map.
        factory = { context -> createMapView(context) },
        // update runs every time the list of stations changes, for example after a new filter.
        update = { mapView -> showStationsOnMap(mapView, stations, onStationClick) },
        onRelease = { mapView -> mapView.onDetach() },
    )
}

private fun createMapView(context: Context): MapView {
    // OpenStreetMap wants to know which app asks for the map pictures.
    // With the default name (com.example...) the server sends "Access blocked" pictures instead of the map.
    Configuration.getInstance().userAgentValue = MAP_USER_AGENT

    val mapView = MapView(context)
    mapView.setTileSource(TileSourceFactory.MAPNIK)
    mapView.setMultiTouchControls(true)
    mapView.controller.setZoom(START_ZOOM)
    mapView.controller.setCenter(GeoPoint(START_LATITUDE, START_LONGITUDE))
    return mapView
}

private fun showStationsOnMap(
    mapView: MapView,
    stations: List<Station>,
    onStationClick: (Station) -> Unit,
) {
    // Throw away the old markers and draw everything again.
    mapView.overlays.clear()

    // The small text "© OpenStreetMap contributors", the map must show it.
    mapView.overlays.add(CopyrightOverlay(mapView.context))

    for (station in stations) {
        val marker = Marker(mapView)
        marker.position = GeoPoint(station.latitude, station.longitude)
        marker.title = station.name
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marker.setOnMarkerClickListener { _, _ ->
            onStationClick(station)
            true
        }
        mapView.overlays.add(marker)
    }

    // Ask the map to draw itself again.
    mapView.invalidate()
}

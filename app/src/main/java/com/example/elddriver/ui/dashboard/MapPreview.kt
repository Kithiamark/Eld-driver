package com.example.elddriver.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*

private val MapHeight = 180.dp

@Composable
fun MapPreview(
    path: List<Pair<Double, Double>>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = "Route Preview",
            style = MaterialTheme.typography.labelMedium
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(MapHeight)
                .clip(RoundedCornerShape(16.dp))
        ) {

            if (path.isEmpty()) {
                EmptyMapState()
            } else {
                RouteMap(path)
            }
        }
    }
}

@Composable
private fun EmptyMapState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No route data available",
            style = MaterialTheme.typography.bodySmall,
            color = Color.DarkGray
        )
    }
}

@Composable
private fun RouteMap(
    path: List<Pair<Double, Double>>
) {
    val points = remember(path) {
        path.map { LatLng(it.first, it.second) }
    }

    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(points) {
        if (points.size == 1) {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(points.first(), 15f)
            )
        } else {
            val bounds = LatLngBounds.builder().apply {
                points.forEach { include(it) }
            }.build()

            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngBounds(bounds, 64)
            )
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        uiSettings = MapUiSettings(
            zoomControlsEnabled = false,
            scrollGesturesEnabled = false,
            zoomGesturesEnabled = false,
            tiltGesturesEnabled = false
        ),
        properties = MapProperties(
            mapType = MapType.NORMAL,
            isMyLocationEnabled = false
        )
    ) {

        Polyline(
            points = points,
            color = Color(0xFF6B3E2E),
            width = 6f,
            startCap = RoundCap(),
            endCap = RoundCap()
        )

        Marker(
            state = MarkerState(position = points.first()),
            icon = BitmapDescriptorFactory.defaultMarker(
                BitmapDescriptorFactory.HUE_AZURE
            )
        )

        Marker(
            state = MarkerState(position = points.last()),
            icon = BitmapDescriptorFactory.defaultMarker(
                BitmapDescriptorFactory.HUE_RED
            )
        )
    }
}

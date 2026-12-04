package digital.muench.eric.simpleweather.presentation.features.map

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import digital.muench.eric.simpleweather.presentation.common.components.systembars.NavBarBackground
import digital.muench.eric.simpleweather.presentation.common.components.systembars.StatusBarBackground
import digital.muench.eric.simpleweather.presentation.features.map.state.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.seconds

@Composable
fun MapScreen(
    uiState: MapUiState,
    onEvent: (MapUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val systemBarColor = MaterialTheme.colorScheme.background.copy(alpha = 0.75f)

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(
            uri = when (isSystemInDarkTheme()) {
                true -> "https://tiles.openfreemap.org/styles/dark"
                false -> "https://tiles.openfreemap.org/styles/positron"
            }
        ),
        initialCameraPosition = CameraPosition(
            zoom = uiState.geoLocationUiState.toZoom(),
            center = uiState.geoLocationUiState.toPositionOrNull() ?: Position(0.0, 0.0)
        ),
    )

    GeoLocationSyncEffect(
        mapState = mapState,
        geoLocationUiState = uiState.geoLocationUiState,
        onSyncFinished = { onEvent(MapUiEvent.OnGeoLocationSyncFinished) }
    )

    Box(modifier = modifier) {

        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
        )

        StatusBarBackground(systemBarColor)
        NavBarBackground(systemBarColor)
    }
}

@Composable
private fun GeoLocationSyncEffect(
    geoLocationUiState: GeoLocationUiState,
    mapState: MapState,
    onSyncFinished: () -> Unit,
) {
    val onSyncFinished by rememberUpdatedState(onSyncFinished)
    LaunchedEffect(geoLocationUiState) {
        if (geoLocationUiState.isPositionSyncRequired) {
            mapState.animateCamera(
                update = CameraUpdate(
                    center = geoLocationUiState.toPositionOrNull(),
                    zoom = geoLocationUiState.toZoom()
                ),
                animation = CameraAnimation.Fly {
                    duration = 3.seconds
                },
            )
            onSyncFinished()
        }
    }
}

private fun GeoLocationUiState.toPositionOrNull(): Position? {
    return when (this) {
        is GeoLocationUiState.Data -> Position(
            longitude = location.longitude.value,
            latitude = location.latitude.value,
        )

        is GeoLocationUiState.PermissionsRequired -> null
        is GeoLocationUiState.None -> null
    }
}

private fun GeoLocationUiState.toZoom(): Double {
    return when (this) {
        is GeoLocationUiState.Data -> 10.0

        is GeoLocationUiState.PermissionsRequired,
        is GeoLocationUiState.None -> 2.5
    }
}
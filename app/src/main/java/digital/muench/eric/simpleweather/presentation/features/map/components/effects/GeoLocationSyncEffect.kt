package digital.muench.eric.simpleweather.presentation.features.map.components.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import digital.muench.eric.simpleweather.presentation.features.map.state.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.toPositionOrNull
import digital.muench.eric.simpleweather.presentation.features.map.state.toZoom
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun GeoLocationSyncEffect(
    geoLocationUiState: GeoLocationUiState,
    mapState: MapState,
    onSyncFinish: () -> Unit,
) {
    val onSyncFinished by rememberUpdatedState(onSyncFinish)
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
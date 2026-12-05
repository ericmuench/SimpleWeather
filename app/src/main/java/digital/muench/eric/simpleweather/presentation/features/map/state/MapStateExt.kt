package digital.muench.eric.simpleweather.presentation.features.map.state

import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toPositionOrNull
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toZoom
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import kotlin.time.Duration.Companion.seconds

internal suspend fun MapState.animateCameraTo(
    geoLocationUiState: GeoLocationUiState,
    animation: CameraAnimation = CameraAnimation.Fly {
        duration = 3.seconds
    },
) {
    animateCamera(
        update = CameraUpdate(
            center = geoLocationUiState.toPositionOrNull(),
            zoom = geoLocationUiState.toZoom()
        ),
        animation = animation,
    )
}
package digital.muench.eric.simpleweather.presentation.features.map.components.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import digital.muench.eric.simpleweather.presentation.features.map.state.animateCameraTo
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState
import org.maplibre.compose.map.MapState

@Composable
internal fun GeoLocationSyncEffect(
    geoLocationUiState: GeoLocationUiState,
    mapState: MapState,
    onSyncFinish: () -> Unit,
) {
    val onSyncFinished by rememberUpdatedState(onSyncFinish)
    LaunchedEffect(geoLocationUiState) {
        if (geoLocationUiState.isPositionSyncRequired) {
            mapState.animateCameraTo(geoLocationUiState.userGpsLocationState)
            onSyncFinished()
        }
    }
}
package digital.muench.eric.simpleweather.presentation.features.map

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import digital.muench.eric.simpleweather.presentation.common.components.systembars.NavBarBackground
import digital.muench.eric.simpleweather.presentation.common.components.systembars.StatusBarBackground
import digital.muench.eric.simpleweather.presentation.features.map.components.MapLocationPermissionRationale
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationPermissionEffect
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationSyncEffect
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.toPositionOrNull
import digital.muench.eric.simpleweather.presentation.features.map.state.toZoom
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun MapScreen(
    uiState: MapUiState,
    onEvent: (MapUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val systemBarColor = MaterialTheme.colorScheme.background.copy(alpha = 0.75f)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onEvent(MapUiEvent.OnGeoPermissionRequestCompleted)
    }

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
        onSyncFinish = { onEvent(MapUiEvent.OnGeoLocationSyncFinished) }
    )

    GeoLocationPermissionEffect(
        geoLocationUiState = uiState.geoLocationUiState,
        onShowRationale = { onEvent(MapUiEvent.OnShowPermissionRationaleChange(true)) },
        onRequestPermissions = { permissions ->
            permissionLauncher.launch(permissions.toTypedArray())
        }
    )

    Box(modifier = modifier) {

        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
        )

        StatusBarBackground(systemBarColor)
        NavBarBackground(systemBarColor)

        if (uiState.showPermissionRationale) {
            MapLocationPermissionRationale(
                geoLocationUiState = uiState.geoLocationUiState,
                onDismissRequest = { onEvent(MapUiEvent.OnShowPermissionRationaleChange(false)) },
                onRequestPermissions = { permissions ->
                    permissionLauncher.launch(permissions.toTypedArray())
                    onEvent(MapUiEvent.OnShowPermissionRationaleChange(false))
                }
            )
        }
    }
}
package digital.muench.eric.simpleweather.presentation.features.map

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import digital.muench.eric.simpleweather.presentation.common.components.systembars.NavBarBackground
import digital.muench.eric.simpleweather.presentation.common.components.systembars.StatusBarBackground
import digital.muench.eric.simpleweather.presentation.common.icons.AppIcons
import digital.muench.eric.simpleweather.presentation.common.icons.myLocation
import digital.muench.eric.simpleweather.presentation.features.map.components.MapLocationPermissionRationale
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationPermissionEffect
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationSyncEffect
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.animateCameraTo
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toPositionOrNull
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toZoom
import digital.muench.eric.simpleweather.presentation.features.map.state.rainradar.RainRadarUiState
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.RasterLayer
import org.maplibre.compose.map.CameraConstraints
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.rememberRasterTileSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun MapScreen(
    uiState: MapUiState,
    onEvent: (MapUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val systemBarColor =
        MaterialTheme.colorScheme.background.copy(alpha = MapScreenDefaults.OverlayAlpha)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { onEvent(MapUiEvent.OnGeoPermissionRequestCompleted) },
    )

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
        content = {
            when (uiState.rainRadarUiState) {
                is RainRadarUiState.None -> Unit
                is RainRadarUiState.Data -> {
                    val rainViewerSource = rememberRasterTileSource(
                        tiles = listOf(
                            "${uiState.rainRadarUiState.config.host}/v2/radar/55b02b4cf5ea/512/{z}/{x}/{y}/2/1_1.png"
                        ),
                        tileSize = 512,
                    ) {
                        maxZoom = MapScreenDefaults.MaxZoom.toInt()
                    }

                    RasterLayer(
                        id = "rainviewer-layer",
                        source = rainViewerSource,
                        opacity = const(MapScreenDefaults.OverlayAlpha),
                    )
                }
            }
        }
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

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(),
        floatingActionButton = {
            MyLocationFloatingActionButton(
                modifier = Modifier.padding(WindowInsets.safeContent.asPaddingValues()),
                onClick = { coroutineScope.launch { mapState.animateCameraTo(uiState.geoLocationUiState) } },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {

            MaplibreMap(
                modifier = Modifier.fillMaxSize(),
                state = mapState,
                overlay = {
                    val sliderState = rememberSliderState()
                    Slider(
                        state = sliderState,
                        onValueChange = { sliderState.value = it },
                    )
                },
                cameraConstraints = CameraConstraints { maxZoom = MapScreenDefaults.MaxZoom },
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

}


internal object MapScreenDefaults {
    const val MaxZoom = 7.0
    const val DefaultZoom = 2.5
    const val OverlayAlpha = 0.75f
}

@Composable
private fun MyLocationFloatingActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    FloatingActionButton(
        modifier = modifier,
        onClick = onClick,
    ) {
        Icon(
            imageVector = AppIcons.myLocation,
            contentDescription = null,
        )
    }
}


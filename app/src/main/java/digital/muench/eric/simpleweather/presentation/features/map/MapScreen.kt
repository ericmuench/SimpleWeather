package digital.muench.eric.simpleweather.presentation.features.map

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import digital.muench.eric.simpleweather.presentation.common.components.systembars.NavBarBackground
import digital.muench.eric.simpleweather.presentation.common.components.systembars.StatusBarBackground
import digital.muench.eric.simpleweather.presentation.common.icons.AppIcons
import digital.muench.eric.simpleweather.presentation.common.icons.locationOn
import digital.muench.eric.simpleweather.presentation.features.map.components.MapBottomBar
import digital.muench.eric.simpleweather.presentation.features.map.components.MapLocationPermissionRationale
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationPermissionEffect
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationSyncEffect
import digital.muench.eric.simpleweather.presentation.features.map.components.layers.MaterialCityNameLayer
import digital.muench.eric.simpleweather.presentation.features.map.components.layers.RainRadarLayer
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.animateCameraTo
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toPositionOrNull
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toZoom
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.Anchor
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.CameraConstraints
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.overlay.PointerPinButton
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.compose.sources.getBaseSource
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position

@Composable
fun MapScreen(
    uiState: MapUiState,
    onEvent: (MapUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val systemBarColor = MaterialTheme.colorScheme.background.copy(
        alpha = MapScreenDefaults.OverlayAlpha,
    )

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
            Anchor.Below({ it.sourceLayer == "place" }) {
                RainRadarLayer(uiState.rainRadarUiState)
            }
            getBaseSource<VectorTileSource>(id = "openmaptiles")?.let { source ->
                MaterialCityNameLayer(source = source)
            }

            uiState.geoLocationUiState.toPositionOrNull()?.let { position ->
                val source = rememberGeoJsonSource(
                    data = GeoJsonData.Features(
                        geoJson = Feature(geometry = Point(position), properties = null),
                    )
                )
                SymbolLayer(
                    id = "badge",
                    source = source,
                    iconImage = image(
                        value = rememberVectorPainter(AppIcons.locationOn),
                        drawAsSdf = true,
                    ),
                    iconColor = const(MaterialTheme.colorScheme.error),
                    iconAllowOverlap = const(true),
                    iconHaloColor = const(MaterialTheme.colorScheme.background),
                    iconHaloWidth = const(1.dp),
                )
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
    ) { padding ->
        MaplibreMap(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            state = mapState,
            interactions = MapInteractions {
                camera {
                    rotate {
                        enabled = false
                    }
                }
            },
            cameraConstraints = CameraConstraints {
                maxZoom = MapScreenDefaults.MaxZoom
            },
            overlay = {
                uiState.geoLocationUiState.toPositionOrNull()?.let {
                    PointerPinButton(targetPosition = it) {
                        Icon(
                            imageVector = AppIcons.locationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                MapBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    uiState = uiState,
                    onFabClick = { coroutineScope.launch { mapState.animateCameraTo(uiState.geoLocationUiState) } },
                    onSelectedSliderStepIndexChange = {
                        onEvent(MapUiEvent.OnSelectedTimeStampIndexChange(it))
                    },
                )

                StatusBarBackground(systemBarColor)
                NavBarBackground(systemBarColor)

                if (uiState.showPermissionRationale) {
                    MapLocationPermissionRationale(
                        geoLocationUiState = uiState.geoLocationUiState,
                        onDismissRequest = {
                            onEvent(MapUiEvent.OnShowPermissionRationaleChange(false))
                        },
                        onRequestPermissions = { permissions ->
                            permissionLauncher.launch(permissions.toTypedArray())
                            onEvent(MapUiEvent.OnShowPermissionRationaleChange(false))
                        }
                    )
                }
            },
        )
    }
}


object MapScreenDefaults {
    const val MaxZoom = 7.0
    const val DefaultZoom = 2.5
    const val OverlayAlpha = 0.75f
}


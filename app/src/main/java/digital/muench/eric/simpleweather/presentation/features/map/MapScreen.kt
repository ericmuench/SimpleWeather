package digital.muench.eric.simpleweather.presentation.features.map

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import digital.muench.eric.simpleweather.presentation.common.components.systembars.NavBarBackground
import digital.muench.eric.simpleweather.presentation.common.components.systembars.StatusBarBackground
import digital.muench.eric.simpleweather.presentation.features.map.components.MapBottomBar
import digital.muench.eric.simpleweather.presentation.features.map.components.MapLocationPermissionRationale
import digital.muench.eric.simpleweather.presentation.features.map.components.MapPinButton
import digital.muench.eric.simpleweather.presentation.features.map.components.MapWeatherDetails
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationPermissionEffect
import digital.muench.eric.simpleweather.presentation.features.map.components.effects.GeoLocationSyncEffect
import digital.muench.eric.simpleweather.presentation.features.map.components.layers.MaterialCityNameLayer
import digital.muench.eric.simpleweather.presentation.features.map.components.layers.RainRadarLayer
import digital.muench.eric.simpleweather.presentation.features.map.components.layers.UserPinnedLocationBadgeLayer
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.animateCameraTo
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toGeoLocation
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toPositionOrNull
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toZoom
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.Anchor
import org.maplibre.compose.map.CameraConstraints
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.compose.sources.getBaseSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@OptIn(ExperimentalMaterial3Api::class)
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
            zoom = uiState.geoLocationUiState.userGpsLocationState.toZoom(),
            center = uiState.geoLocationUiState.userGpsLocationState.toPositionOrNull() ?: Position(
                0.0,
                0.0
            )
        ),
        content = {
            Anchor.Below({ it.sourceLayer == "place" }) {
                RainRadarLayer(uiState.rainRadarUiState)
            }
            getBaseSource<VectorTileSource>(id = "openmaptiles")?.let { source ->
                MaterialCityNameLayer(source = source)
            }

            UserPinnedLocationBadgeLayer(
                geoLocationUiState = uiState.geoLocationUiState,
            )
        }
    )

    GeoLocationSyncEffect(
        mapState = mapState,
        geoLocationUiState = uiState.geoLocationUiState,
        onSyncFinish = { onEvent(MapUiEvent.OnGeoLocationSyncFinished) }
    )

    GeoLocationPermissionEffect(
        userGpsLocationUiState = uiState.geoLocationUiState.userGpsLocationState,
        onShowRationale = { onEvent(MapUiEvent.OnShowPermissionRationaleChange(true)) },
        onRequestPermissions = { permissions ->
            permissionLauncher.launch(permissions.toTypedArray())
        }
    )

    BottomSheetScaffold(
        modifier = modifier,
        sheetContent = {
            MapWeatherDetails(
                location = uiState.geoLocationUiState.userPinnedLocation,
                modifier = Modifier
                    .padding(
                        WindowInsets.navigationBars.asPaddingValues()
                    )
            )
        },
        sheetSwipeEnabled = false,
    ) { padding ->
        MaplibreMap(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            state = mapState,
            interactions = MapInteractions {
                callbacks {
                    longClick {
                        onEvent {
                            onEvent(
                                MapUiEvent.OnUserPinnedLocationChange(
                                    location = it.position?.toGeoLocation(),
                                )
                            )
                            ClickResult.Consume
                        }
                    }
                }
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
                MapPinButton(geoLocationUiState = uiState.geoLocationUiState)

                MapBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    uiState = uiState,
                    onFabClick = {
                        coroutineScope.launch {
                            mapState.animateCameraTo(
                                uiState.geoLocationUiState.userGpsLocationState
                            )
                        }
                    },
                    onSelectedSliderStepIndexChange = {
                        onEvent(MapUiEvent.OnSelectedTimeStampIndexChange(it))
                    },
                )

                /*if(uiState.geoLocationUiState.userPinnedLocation != null) {
                    ModalBottomSheet(
                        onDismissRequest = { onEvent(MapUiEvent.OnUserPinnedLocationChange(null)) },
                    ) {
                        Text(text = uiState.geoLocationUiState.userPinnedLocation.toString())
                    }
                }*/

                StatusBarBackground(systemBarColor)
                NavBarBackground(systemBarColor)

                if (uiState.showPermissionRationale) {
                    MapLocationPermissionRationale(
                        gpsLocationUiState = uiState.geoLocationUiState.userGpsLocationState,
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


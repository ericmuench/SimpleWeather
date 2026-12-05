package digital.muench.eric.simpleweather.presentation.features.map

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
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
                    uiState.rainRadarUiState.layerData.forEachIndexed { index, path ->
                        val rainViewerSource = rememberRasterTileSource(
                            tiles = listOf(
                                "${uiState.rainRadarUiState.host}${path}/512/{z}/{x}/{y}/2/1_1.png"
                            ),
                            tileSize = 512,
                        ) {
                            maxZoom = MapScreenDefaults.MaxZoom.toInt()
                        }

                        val isSelected = index == uiState.rainRadarUiState.selectedIndex
                        RasterLayer(
                            id = "rainviewer-layer-$path",
                            source = rainViewerSource,
                            opacity = const(
                                float = if (isSelected) MapScreenDefaults.OverlayAlpha else 0f,
                            ),
                        )
                    }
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
    ) { padding ->
        MaplibreMap(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            state = mapState,
            overlay = {
                MapBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    fab = {
                        MyLocationFloatingActionButton(
                            onClick = { coroutineScope.launch { mapState.animateCameraTo(uiState.geoLocationUiState) } },
                        )
                    },
                    sliderText = {
                        AnimatedContent(
                            targetState = uiState.rainRadarUiState,
                            contentKey = { it::class },
                            transitionSpec = SliderTransitionSpec,
                        ) { targetState ->
                            when(targetState) {
                                is RainRadarUiState.Data -> {
                                    SuggestionChip(
                                        onClick = {},
                                        label = {
                                            Text(text = targetState.sliderTextData)
                                        },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = MaterialTheme.colorScheme.background.copy(
                                                alpha = 0.75f,
                                            ),
                                            labelColor = MaterialTheme.colorScheme.onBackground,
                                        ),
                                    )
                                }
                                is RainRadarUiState.None -> Unit
                            }
                        }

                    },
                    slider = {
                        AnimatedContent(
                            targetState = uiState.rainRadarUiState,
                            contentKey = { it::class },
                            transitionSpec = SliderTransitionSpec,
                        ) { targetState ->
                            when (targetState) {
                                is RainRadarUiState.Data -> {
                                    val sliderState = rememberSliderState(
                                        value = targetState.selectedIndex.toFloat(),
                                        steps = (targetState.sliderData.size - 2).coerceAtLeast(0),
                                        trackRange = 0f..targetState.sliderData.lastIndex.toFloat(),
                                    )

                                    LaunchedEffect(targetState.selectedIndex) {
                                        sliderState.value = targetState.selectedIndex.toFloat()
                                    }

                                    Slider(
                                        modifier = Modifier,
                                        state = sliderState,
                                        onValueChange = {
                                            onEvent(
                                                MapUiEvent.OnSelectedTimeStampIndexChange(
                                                    it.toInt()
                                                )
                                            )
                                        },
                                    )
                                }

                                is RainRadarUiState.None -> Unit
                            }

                        }

                    },
                )

                StatusBarBackground(systemBarColor)
                NavBarBackground(systemBarColor)

                if (uiState.showPermissionRationale) {
                    MapLocationPermissionRationale(
                        geoLocationUiState = uiState.geoLocationUiState,
                        onDismissRequest = {
                            onEvent(
                                MapUiEvent.OnShowPermissionRationaleChange(
                                    false
                                )
                            )
                        },
                        onRequestPermissions = { permissions ->
                            permissionLauncher.launch(permissions.toTypedArray())
                            onEvent(MapUiEvent.OnShowPermissionRationaleChange(false))
                        }
                    )
                }
            },
            cameraConstraints = CameraConstraints { maxZoom = MapScreenDefaults.MaxZoom },
        )
    }
}


@Composable
private fun MapBottomBar(
    slider: @Composable () -> Unit,
    fab: @Composable () -> Unit,
    sliderText: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val space = 16.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(space)
            .padding(WindowInsets.safeContent.asPaddingValues()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(space)
    ) {
        sliderText()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                slider()
            }
            fab()
        }
    }
}

private val SliderTransitionSpec:  AnimatedContentTransitionScope<*>.() -> ContentTransform = {
    val enter = fadeIn() + slideInVertically()
    val exit = fadeOut()

    enter.togetherWith(exit).using(SizeTransform(clip = false))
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


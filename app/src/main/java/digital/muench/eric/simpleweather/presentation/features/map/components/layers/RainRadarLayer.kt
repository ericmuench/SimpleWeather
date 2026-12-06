package digital.muench.eric.simpleweather.presentation.features.map.components.layers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import digital.muench.eric.simpleweather.presentation.features.map.MapScreenDefaults
import digital.muench.eric.simpleweather.presentation.features.map.state.rainradar.RainRadarUiState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.RasterLayer
import org.maplibre.compose.sources.rememberRasterTileSource
import org.maplibre.compose.style.TransitionOptions
import org.maplibre.compose.util.MaplibreComposable
import kotlin.time.Duration.Companion.milliseconds

@Composable
@MaplibreComposable
fun RainRadarLayer(
    state: RainRadarUiState,
) {
    when (state) {
        is RainRadarUiState.None -> Unit
        is RainRadarUiState.Data -> {
            state.layerData.forEach { path ->
                key(path) {
                    val rainViewerSource = rememberRasterTileSource(
                        tiles = listOf(
                            "${state.host}${path}/512/{z}/{x}/{y}/2/1_1.png"
                        ),
                        tileSize = 512,
                    ) {
                        maxZoom = MapScreenDefaults.MaxZoom.toInt()
                    }

                    val isSelected = path == state.layerSelectedPath
                    RasterLayer(
                        id = "rainviewer-layer-$path",
                        source = rainViewerSource,
                        opacityTransition = TransitionOptions(
                            duration = 100.milliseconds,
                        ),
                        fadeDuration = const(0.milliseconds),
                        opacity = const(
                            float = if (isSelected) MapScreenDefaults.OverlayAlpha else 0.001f,
                        ),
                    )
                }

            }
        }
    }
}
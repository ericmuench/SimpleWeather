package digital.muench.eric.simpleweather.presentation.features.map.state.rainradar

import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarHost
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarPath
import kotlin.time.Instant

sealed interface RainRadarUiState {
    data object None : RainRadarUiState
    data class Data(
        val host: RainRadarHost,
        val timeBasedPaths: List<Pair<Instant, RainRadarPath>>,
        val selectedIndex: Int,
    ) : RainRadarUiState {
        val sliderData = timeBasedPaths.map { it.first }
        val layerData = timeBasedPaths.map { it.second }
        val selectedPath = timeBasedPaths[selectedIndex].second
    }
}
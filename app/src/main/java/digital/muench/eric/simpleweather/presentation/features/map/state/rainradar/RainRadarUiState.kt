package digital.muench.eric.simpleweather.presentation.features.map.state.rainradar

import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig

sealed interface RainRadarUiState {
    data object None : RainRadarUiState
    data class Data(
        val config: RainRadarConfig,
    ) : RainRadarUiState
}
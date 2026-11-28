package digital.muench.eric.simpleweather.presentation.features.map.state

import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocation

sealed interface GeoLocationUiState {
    data object None : GeoLocationUiState

    @JvmInline
    value class Data(val location: GeoLocation) : GeoLocationUiState
}
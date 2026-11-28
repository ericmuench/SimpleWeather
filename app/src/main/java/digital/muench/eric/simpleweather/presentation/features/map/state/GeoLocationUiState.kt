package digital.muench.eric.simpleweather.presentation.features.map.state

import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocation

sealed interface GeoLocationUiState {
    val isPositionSyncRequired: Boolean

    data object None : GeoLocationUiState {
        override val isPositionSyncRequired = false
    }

    data class Data(
        val location: GeoLocation,
        override val isPositionSyncRequired: Boolean,
    ) : GeoLocationUiState
}
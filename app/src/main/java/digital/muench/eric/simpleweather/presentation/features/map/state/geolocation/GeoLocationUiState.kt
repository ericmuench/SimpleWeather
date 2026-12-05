package digital.muench.eric.simpleweather.presentation.features.map.state.geolocation

import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationPermissionState

sealed interface GeoLocationUiState {
    val isPositionSyncRequired: Boolean

    data object None : GeoLocationUiState {
        override val isPositionSyncRequired = false
    }

    data class PermissionsRequired(val denial : GeoLocationPermissionState.Denied) : GeoLocationUiState {
        override val isPositionSyncRequired = false
    }

    data class Data(
        val location: GeoLocation,
        override val isPositionSyncRequired: Boolean,
    ) : GeoLocationUiState
}
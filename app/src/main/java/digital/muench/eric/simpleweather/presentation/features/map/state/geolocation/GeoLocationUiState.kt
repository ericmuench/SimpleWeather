package digital.muench.eric.simpleweather.presentation.features.map.state.geolocation

import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationPermissionState

data class GeoLocationUiState(
    val isPositionSyncRequired: Boolean,
    val userPinnedLocation: GeoLocation?,
    val userGpsLocationState: UserGpsLocationUiState,
)

sealed interface UserGpsLocationUiState {
    data object None : UserGpsLocationUiState

    data class PermissionsRequired(
        val denial: GeoLocationPermissionState.Denied
    ) : UserGpsLocationUiState

    data class Data(val location: GeoLocation) : UserGpsLocationUiState
}
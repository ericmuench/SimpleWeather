package digital.muench.eric.simpleweather.presentation.features.map.state

import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.rainradar.RainRadarUiState

data class MapUiState(
    val geoLocationUiState: GeoLocationUiState,
    val rainRadarUiState: RainRadarUiState,
    val showPermissionRationale : Boolean,
)
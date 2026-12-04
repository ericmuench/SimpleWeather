package digital.muench.eric.simpleweather.presentation.features.map.state

data class MapUiState(
    val geoLocationUiState: GeoLocationUiState,
    val showPermissionRationale : Boolean,
)
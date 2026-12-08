package digital.muench.eric.simpleweather.presentation.features.map.state.geolocation

import digital.muench.eric.simpleweather.presentation.features.map.MapScreenDefaults
import org.maplibre.spatialk.geojson.Position

internal fun UserGpsLocationUiState.toPositionOrNull(): Position? {
    return when (this) {
        is UserGpsLocationUiState.Data -> location.toPosition()
        is UserGpsLocationUiState.PermissionsRequired -> null
        is UserGpsLocationUiState.None -> null
    }
}

internal fun UserGpsLocationUiState.toZoom(): Double {
    return when (this) {
        is UserGpsLocationUiState.Data -> MapScreenDefaults.MaxZoom

        is UserGpsLocationUiState.PermissionsRequired,
        is UserGpsLocationUiState.None -> MapScreenDefaults.DefaultZoom
    }
}
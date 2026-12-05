package digital.muench.eric.simpleweather.presentation.features.map.state.geolocation

import digital.muench.eric.simpleweather.presentation.features.map.MapScreenDefaults
import org.maplibre.spatialk.geojson.Position

internal fun GeoLocationUiState.toPositionOrNull(): Position? {
    return when (this) {
        is GeoLocationUiState.Data -> Position(
            longitude = location.longitude.value,
            latitude = location.latitude.value,
        )

        is GeoLocationUiState.PermissionsRequired -> null
        is GeoLocationUiState.None -> null
    }
}

internal fun GeoLocationUiState.toZoom(): Double {
    return when (this) {
        is GeoLocationUiState.Data -> MapScreenDefaults.MaxZoom

        is GeoLocationUiState.PermissionsRequired,
        is GeoLocationUiState.None -> MapScreenDefaults.DefaultZoom
    }
}
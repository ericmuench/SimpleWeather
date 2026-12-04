package digital.muench.eric.simpleweather.presentation.features.map.state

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
        is GeoLocationUiState.Data -> 10.0

        is GeoLocationUiState.PermissionsRequired,
        is GeoLocationUiState.None -> 2.5
    }
}
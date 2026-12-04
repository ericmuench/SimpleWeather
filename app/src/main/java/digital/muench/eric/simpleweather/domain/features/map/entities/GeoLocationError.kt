package digital.muench.eric.simpleweather.domain.features.map.entities

sealed interface GeoLocationError {
    data class NoPermission(val state : GeoLocationPermissionState.Denied) : GeoLocationError
}
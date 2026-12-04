package digital.muench.eric.simpleweather.domain.features.geolocation.entities

sealed interface GeoLocationError {

    sealed interface Permission : GeoLocationError {
        data class NoPermission(val state: GeoLocationPermissionState.Denied) : Permission
    }

    sealed interface GeoApi : GeoLocationError {
        data object ServiceUnavailable : GeoApi
        data object GeoResolveError : GeoApi
        data object Timeout : GeoApi
    }
}
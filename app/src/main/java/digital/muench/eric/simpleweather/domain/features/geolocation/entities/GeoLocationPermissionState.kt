package digital.muench.eric.simpleweather.domain.features.geolocation.entities

sealed interface GeoLocationPermissionState {

    val allPermissions: List<String>

    data class Allowed(override val allPermissions : List<String>) : GeoLocationPermissionState

    /*sealed interface Denied : GeoLocationPermissionState {
        data object NeverAsked : Denied
        data object RequiresRationale : Denied
        data object PermanentlyDenied : Denied
    }*/

    data class Denied(
        override val allPermissions : List<String>,
        val hasAskedBefore: Boolean,
    ) : GeoLocationPermissionState
}
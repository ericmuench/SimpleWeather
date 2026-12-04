package digital.muench.eric.simpleweather.data.features.geolocation.datasources.geo

internal interface GoogleAvailabilityProvider {
    fun isGooglePlayServicesAvailable() : Boolean
}
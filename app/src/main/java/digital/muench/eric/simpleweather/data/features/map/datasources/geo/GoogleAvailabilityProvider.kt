package digital.muench.eric.simpleweather.data.features.map.datasources.geo

internal interface GoogleAvailabilityProvider {
    fun isGooglePlayServicesAvailable() : Boolean
}
package digital.muench.eric.simpleweather.domain.features.geolocation.abstractions

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import kotlinx.coroutines.flow.Flow

interface GeoLocationRepository {
    fun getGeoLocation() : Flow<AppResult<Unit, GeoLocation, GeoLocationError>>
    fun completeGeoLocationPermissionRequest()
}
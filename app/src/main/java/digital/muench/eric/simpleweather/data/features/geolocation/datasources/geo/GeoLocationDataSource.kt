package digital.muench.eric.simpleweather.data.features.geolocation.datasources.geo

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import kotlinx.coroutines.flow.Flow

interface GeoLocationDataSource {
    fun getGeoLocation(): Flow<AppResult<Unit, GeoLocation, GeoLocationError.GeoApi>>
}
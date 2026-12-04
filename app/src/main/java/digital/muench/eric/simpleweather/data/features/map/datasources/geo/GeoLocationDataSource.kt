package digital.muench.eric.simpleweather.data.features.map.datasources.geo

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocationError
import kotlinx.coroutines.flow.Flow

interface GeoLocationDataSource {
    fun getGeoLocation(): Flow<AppResult<Unit, GeoLocation, GeoLocationError.GeoApi>>
}
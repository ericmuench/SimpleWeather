package digital.muench.eric.simpleweather.data.features.geolocation.datasources.permission

import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationPermissionState
import kotlinx.coroutines.flow.Flow

interface GeoLocationPermissionDataSource {
    fun getGeoLocationPermissionState() : Flow<GeoLocationPermissionState>
    fun completePermissionRequest()
}
package digital.muench.eric.simpleweather.data.features.map.datasources.permission

import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocationPermissionState
import kotlinx.coroutines.flow.Flow

interface GeoLocationPermissionDataSource {
    fun getGeoLocationPermissionState() : Flow<GeoLocationPermissionState>
    fun completePermissionRequest()
}
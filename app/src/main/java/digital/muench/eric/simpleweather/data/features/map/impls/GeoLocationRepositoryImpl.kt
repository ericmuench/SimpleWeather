package digital.muench.eric.simpleweather.data.features.map.impls

import digital.muench.eric.simpleweather.data.features.map.datasources.permission.GeoLocationPermissionDataSource
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.map.abstractions.GeoLocationRepository
import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocationError
import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocationPermissionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Singleton

@Singleton
internal class GeoLocationRepositoryImpl(
    private val permissionDataSource: GeoLocationPermissionDataSource,
) : GeoLocationRepository {
    override fun getGeoLocation(): Flow<AppResult<Unit, GeoLocation, GeoLocationError>> {
        return permissionDataSource
            .getGeoLocationPermissionState()
            .map { state ->
                when (state) {
                    is GeoLocationPermissionState.Allowed -> AppResult.Loading(Unit) // TODO Implement this
                    is GeoLocationPermissionState.Denied -> AppResult.Error(
                        error = GeoLocationError.NoPermission(state),
                    )
                }
            }
    }

    override fun completeGeoLocationPermissionRequest() {
        permissionDataSource.completePermissionRequest()
    }
}
package digital.muench.eric.simpleweather.data.features.geolocation.impls

import digital.muench.eric.simpleweather.data.features.geolocation.datasources.geo.GeoLocationDataSource
import digital.muench.eric.simpleweather.data.features.geolocation.datasources.permission.GeoLocationPermissionDataSource
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.abstractions.GeoLocationRepository
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationPermissionState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Factory

@OptIn(ExperimentalCoroutinesApi::class)
@Factory
internal class GeoLocationRepositoryImpl(
    private val permissionDataSource: GeoLocationPermissionDataSource,
    private val geoLocationDataSource: GeoLocationDataSource,
) : GeoLocationRepository {
    override fun getGeoLocation(): Flow<AppResult<Unit, GeoLocation, GeoLocationError>> {
        return permissionDataSource
            .getGeoLocationPermissionState()
            .flatMapLatest { state ->
                when (state) {
                    is GeoLocationPermissionState.Allowed -> {
                        geoLocationDataSource.getGeoLocation()
                    }

                    is GeoLocationPermissionState.Denied -> {
                        flowOf(AppResult.Error(error = GeoLocationError.Permission.NoPermission(state)))
                    }
                }
            }.distinctUntilChanged()
    }

    override fun completeGeoLocationPermissionRequest() {
        permissionDataSource.completePermissionRequest()
    }
}
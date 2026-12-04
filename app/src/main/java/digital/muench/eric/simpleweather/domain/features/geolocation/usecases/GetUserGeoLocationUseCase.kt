package digital.muench.eric.simpleweather.domain.features.geolocation.usecases

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.abstractions.GeoLocationRepository
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class GetUserGeoLocationUseCase(
    private val geoLocationRepository: GeoLocationRepository,
) {
    operator fun invoke(): Flow<AppResult<Unit, GeoLocation, GeoLocationError>> {
        return geoLocationRepository.getGeoLocation()
    }
}
package digital.muench.eric.simpleweather.domain.features.geolocation.usecases

import digital.muench.eric.simpleweather.domain.features.geolocation.abstractions.GeoLocationRepository
import org.koin.core.annotation.Factory

@Factory
class CompleteGeoPermissionRequestUseCase(
    private val geoLocationRepository: GeoLocationRepository,
) {
    operator fun invoke() = geoLocationRepository.completeGeoLocationPermissionRequest()
}
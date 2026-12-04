package digital.muench.eric.simpleweather.domain.features.map.usecases

import digital.muench.eric.simpleweather.domain.features.map.abstractions.GeoLocationRepository
import org.koin.core.annotation.Factory

@Factory
class CompleteGeoPermissionRequestUseCase(
    private val geoLocationRepository: GeoLocationRepository,
) {
    operator fun invoke() = geoLocationRepository.completeGeoLocationPermissionRequest()
}
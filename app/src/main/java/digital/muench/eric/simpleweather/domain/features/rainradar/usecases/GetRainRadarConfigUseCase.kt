package digital.muench.eric.simpleweather.domain.features.rainradar.usecases

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.rainradar.abstractions.RainRadarRepository
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfigError
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class GetRainRadarConfigUseCase(
    private val rainRadarRepository: RainRadarRepository,
) {

    operator fun invoke() : Flow<AppResult<Unit, RainRadarConfig, RainRadarConfigError>> {
        return rainRadarRepository.getRainRadarConfig()
    }
}
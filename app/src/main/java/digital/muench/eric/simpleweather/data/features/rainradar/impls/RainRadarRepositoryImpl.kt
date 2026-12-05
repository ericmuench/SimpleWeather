package digital.muench.eric.simpleweather.data.features.rainradar.impls

import digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.RainRadarApiDataSource
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.rainradar.abstractions.RainRadarRepository
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfigError
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
internal class RainRadarRepositoryImpl(
    private val rainRadarApiDataSource: RainRadarApiDataSource,
) : RainRadarRepository {
    override fun getRainRadarConfig(): Flow<AppResult<Unit, RainRadarConfig, RainRadarConfigError>> {
        return rainRadarApiDataSource.getRainRadarConfig()
    }
}
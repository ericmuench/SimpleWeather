package digital.muench.eric.simpleweather.data.features.rainradar.datasources.api

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfigError
import kotlinx.coroutines.flow.Flow

interface RainRadarApiDataSource {
    fun getRainRadarConfig() : Flow<AppResult<Unit, RainRadarConfig, RainRadarConfigError>>
}
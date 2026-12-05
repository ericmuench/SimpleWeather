package digital.muench.eric.simpleweather.data.features.rainradar.datasources.api

import digital.muench.eric.simpleweather.data.common.network.apiRequest
import digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.entities.ApiRainRadarConfig
import digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.mapper.toEntityOrNull
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.common.entities.flatMap
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfigError
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Factory

@Factory
internal class RainViewerRainRadarApiDataSourceImpl(
    private val ktorClient: HttpClient,
): RainRadarApiDataSource {
    override fun getRainRadarConfig(): Flow<AppResult<Unit, RainRadarConfig, RainRadarConfigError>> {
        return apiRequest<ApiRainRadarConfig>(
            request = {
                ktorClient.get("https://api.rainviewer.com/public/weather-maps.json")
            },
        ).map { result ->
            result.flatMap(
                transformData = { apiConfig ->
                    val entity = apiConfig.toEntityOrNull()
                    if(entity == null) {
                        AppResult.Error(error = RainRadarConfigError.ApiParsing)
                    } else {
                        AppResult.Success(entity)
                    }
                },
                transformError = { networkError ->
                    AppResult.Error(RainRadarConfigError.Network(networkError))
                }
            )
        }
    }
}
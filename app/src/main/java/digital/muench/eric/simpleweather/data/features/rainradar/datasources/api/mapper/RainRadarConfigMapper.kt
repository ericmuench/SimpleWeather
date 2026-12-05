package digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.mapper

import digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.entities.ApiPast
import digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.entities.ApiRainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarHost
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarPath
import kotlin.time.Instant

internal fun ApiRainRadarConfig.toEntityOrNull() : RainRadarConfig? {
    return when {
        host == null -> null
        radar?.past == null -> null
        else -> RainRadarConfig(
            host = RainRadarHost(host),
            timeBasedPaths = buildMap {
                radar.past.forEach { past ->
                    val entity = past?.toEntityOrNull()
                    if(entity != null) {
                        put(entity.first, entity.second)
                    }
                }
            },
        )
    }
}

private fun ApiPast.toEntityOrNull() : Pair<Instant, RainRadarPath>? {
    return when {
        time == null -> null
        path == null -> null
        else -> Instant.fromEpochSeconds(time) to RainRadarPath(path)
    }
}
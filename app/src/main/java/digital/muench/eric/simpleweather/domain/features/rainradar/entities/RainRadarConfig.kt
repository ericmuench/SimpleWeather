package digital.muench.eric.simpleweather.domain.features.rainradar.entities

import kotlin.time.Instant

data class RainRadarConfig(
    val host : RainRadarHost,
    val timeBasedPaths: Map<Instant, RainRadarPath>,
)
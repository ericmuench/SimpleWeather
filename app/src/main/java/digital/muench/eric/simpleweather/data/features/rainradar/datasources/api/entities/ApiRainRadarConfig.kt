package digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.entities


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiRainRadarConfig(
    @SerialName("host")
    val host: String? = null,
    @SerialName("radar")
    val radar: ApiRadar? = null
)
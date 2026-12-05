package digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.entities


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiPast(
    @SerialName("path")
    val path: String? = null,
    @SerialName("time")
    val time: Long? = null
)
package digital.muench.eric.simpleweather.data.features.rainradar.datasources.api.entities


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiRadar(
    @SerialName("past")
    val past: List<ApiPast?>? = null
)
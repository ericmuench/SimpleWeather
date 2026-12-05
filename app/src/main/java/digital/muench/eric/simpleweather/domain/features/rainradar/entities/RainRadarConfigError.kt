package digital.muench.eric.simpleweather.domain.features.rainradar.entities

import digital.muench.eric.simpleweather.data.common.network.NetworkError

sealed interface RainRadarConfigError {
    data object ApiParsing : RainRadarConfigError
    data class Network(val networkError: NetworkError) : RainRadarConfigError
}
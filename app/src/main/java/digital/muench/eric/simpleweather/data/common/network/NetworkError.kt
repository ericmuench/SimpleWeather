package digital.muench.eric.simpleweather.data.common.network

import io.ktor.http.HttpStatusCode

sealed interface NetworkError {
    data object IO : NetworkError
    data class Http(val statusCode: HttpStatusCode) : NetworkError
}

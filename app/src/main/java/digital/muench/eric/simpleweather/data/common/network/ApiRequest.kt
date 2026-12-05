package digital.muench.eric.simpleweather.data.common.network

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.io.IOException

inline fun <reified Data> apiRequest(
    crossinline request: suspend () -> HttpResponse
): Flow<AppResult<Unit, Data, NetworkError>> {
    return flow {
        try {
            emit(AppResult.Loading(Unit))

            val response = request()

            if (response.status.isSuccess()) {
                emit(AppResult.Success<Data>(response.body()))
            } else {
                emit(AppResult.Error(NetworkError.Http(response.status)))
            }
        } catch (_: IOException) {
            emit(AppResult.Error(NetworkError.IO))
        }
    }.distinctUntilChanged()
}
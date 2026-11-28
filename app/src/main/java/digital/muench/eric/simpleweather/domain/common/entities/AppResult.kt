package digital.muench.eric.simpleweather.domain.common.entities

sealed interface AppResult<out Progress, out Data, out Error> {
    @JvmInline
    value class Loading<P>(val progress: P) : AppResult<P, Nothing, Nothing>

    @JvmInline
    value class Error<E>(val error: E) : AppResult<Nothing, Nothing, E>

    @JvmInline
    value class Success<T>(val data: T) : AppResult<Nothing, T, Nothing>
}
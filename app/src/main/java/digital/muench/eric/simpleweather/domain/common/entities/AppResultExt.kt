package digital.muench.eric.simpleweather.domain.common.entities

fun <P, D1, E1, D2, E2> AppResult<P, D1, E1>.flatMap(
    transformData: (D1) -> AppResult<P, D2, E2>,
    transformError: (E1) -> AppResult<P, D2, E2>,
): AppResult<P, D2, E2> {
    return when (this) {
        is AppResult.Loading -> this
        is AppResult.Error -> transformError(error)
        is AppResult.Success -> transformData(data)
    }
}

fun <P, D1, E1, D2, E2> AppResult<P, D1, E1>.map(
    mapData: (D1) -> D2,
    mapError: (E1) -> E2,
): AppResult<P, D2, E2> {
    return map(
        mapData = mapData,
        mapError = mapError,
        mapProgress = { it },
    )
}

fun <P1, D1, E1, P2, D2, E2> AppResult<P1, D1, E1>.map(
    mapProgress: (P1) -> P2,
    mapData: (D1) -> D2,
    mapError: (E1) -> E2,
): AppResult<P2, D2, E2> {
    return when (this) {
        is AppResult.Loading -> AppResult.Loading(mapProgress(progress))
        is AppResult.Error -> AppResult.Error(mapError(error))
        is AppResult.Success -> AppResult.Success(mapData(data))
    }
}
package digital.muench.eric.simpleweather.domain.features.map.usecases

import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.map.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.map.entities.Latitude
import digital.muench.eric.simpleweather.domain.features.map.entities.Longitude
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Factory
import kotlin.time.Duration.Companion.seconds

@Factory
class GetUserGeoLocationUseCase {
    operator fun invoke(): Flow<AppResult<Unit, GeoLocation, Unit>> {
        return flow {
            emit(AppResult.Loading(Unit))
            delay(5.seconds)
            emit(
                AppResult.Success(
                    GeoLocation(
                        latitude = Latitude(50.845540),
                        longitude = Longitude(14.514794),
                    )
                )
            )
        }
    }
}
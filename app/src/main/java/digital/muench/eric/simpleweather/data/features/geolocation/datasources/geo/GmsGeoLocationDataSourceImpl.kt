package digital.muench.eric.simpleweather.data.features.geolocation.datasources.geo

import androidx.annotation.RequiresPermission
import com.google.android.gms.location.FusedLocationProviderClient
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.Latitude
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.Longitude
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.core.annotation.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@Singleton
internal class GmsGeoLocationDataSourceImpl(
    private val locationClient: FusedLocationProviderClient,
    private val googleAvailabilityProvider: GoogleAvailabilityProvider,
    private val timeout: Duration = 10.seconds,
) : GeoLocationDataSource {

    @RequiresPermission(
        anyOf = [
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
        ],
    )
    override fun getGeoLocation(): Flow<AppResult<Unit, GeoLocation, GeoLocationError.GeoApi>> {
        return callbackFlow {
            send(AppResult.Loading(Unit))

            if (!googleAvailabilityProvider.isGooglePlayServicesAvailable()) {
                send(AppResult.Error(GeoLocationError.GeoApi.ServiceUnavailable))
                close()
            }

            locationClient
                .lastLocation
                .addOnFailureListener {
                    trySend(AppResult.Error(error = GeoLocationError.GeoApi.GeoResolveError))
                    close()
                }.addOnSuccessListener { location ->
                    trySend(
                        AppResult.Success(
                            data = GeoLocation(
                                longitude = Longitude(location.longitude),
                                latitude = Latitude(location.latitude),
                            ),
                        ),
                    )
                    close()
                }

            awaitCloseOrTimeout(timeout)
        }.distinctUntilChanged()
    }

    private suspend fun <T> ProducerScope<T>.awaitCloseOrTimeout(timeout: Duration) {
        launch {
            delay(timeout)
            this@awaitCloseOrTimeout.close()
        }

        awaitClose()
    }
}
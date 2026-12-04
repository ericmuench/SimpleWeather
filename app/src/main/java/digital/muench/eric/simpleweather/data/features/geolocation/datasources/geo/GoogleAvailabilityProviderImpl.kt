package digital.muench.eric.simpleweather.data.features.geolocation.datasources.geo

import android.content.Context
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import org.koin.core.annotation.Factory

@Factory
internal class GoogleAvailabilityProviderImpl(
    private val context: Context
) : GoogleAvailabilityProvider {

    override fun isGooglePlayServicesAvailable(): Boolean {
        return GoogleApiAvailability
            .getInstance()
            .isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
    }
}
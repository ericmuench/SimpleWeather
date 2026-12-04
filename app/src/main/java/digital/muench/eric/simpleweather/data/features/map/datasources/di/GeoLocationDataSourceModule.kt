package digital.muench.eric.simpleweather.data.features.map.datasources.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton


@Module
object GeoLocationDataSourceModule {

    @Singleton
    @GeoLocationDataStore
    fun provideGeoLocationDataStore(context: Context): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = {
                context.preferencesDataStoreFile("geolocation-prefs")
            },
        )
    }
}

@Retention(AnnotationRetention.BINARY)
annotation class GeoLocationDataStore
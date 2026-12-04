package digital.muench.eric.simpleweather.di

import digital.muench.eric.simpleweather.data.features.geolocation.datasources.di.GeoLocationDataSourceModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

@Module(
    includes = [GeoLocationDataSourceModule::class]
)
@ComponentScan("digital.muench.eric.simpleweather")
@Configuration
data object AppModule
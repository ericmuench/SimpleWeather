package digital.muench.eric.simpleweather.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

@Module
@ComponentScan("digital.muench.eric.simpleweather")
@Configuration
data object AppModule
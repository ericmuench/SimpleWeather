package digital.muench.eric.simpleweather.presentation.features.map.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import digital.muench.eric.simpleweather.R
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation

@Composable
fun MapWeatherDetails(
    location: GeoLocation?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
    ) {
        location?.let {
            Headline(it)
        }
    }
}

@Composable
private fun Headline(
    location: GeoLocation,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = stringResource(
            R.string.headline_weather_details_at,
            location.latitude.value.toString(),
            location.longitude.value.toString(),
        ),
    )
}
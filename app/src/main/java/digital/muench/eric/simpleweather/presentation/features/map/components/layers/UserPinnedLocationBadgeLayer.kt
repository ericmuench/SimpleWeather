package digital.muench.eric.simpleweather.presentation.features.map.components.layers

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import digital.muench.eric.simpleweather.presentation.common.icons.AppIcons
import digital.muench.eric.simpleweather.presentation.common.icons.locationOn
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.util.MaplibreComposable
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.Point

@Composable
@MaplibreComposable
fun UserPinnedLocationBadgeLayer(
    geoLocationUiState: GeoLocationUiState,
) {
    geoLocationUiState.userPinnedLocation?.let { geoLocation ->
        val source = rememberGeoJsonSource(
            data = GeoJsonData.Features(
                geoJson = Feature(
                    geometry = Point(coordinates = geoLocation.toPosition()),
                    properties = null,
                ),
            )
        )
        SymbolLayer(
            id = "user-pinned-location-badge",
            source = source,
            iconImage = image(
                value = rememberVectorPainter(AppIcons.locationOn),
                drawAsSdf = true,
            ),
            iconColor = const(MaterialTheme.colorScheme.error),
            iconAllowOverlap = const(true),
            iconHaloColor = const(MaterialTheme.colorScheme.background),
            iconHaloWidth = const(1.dp),
        )
    }

}
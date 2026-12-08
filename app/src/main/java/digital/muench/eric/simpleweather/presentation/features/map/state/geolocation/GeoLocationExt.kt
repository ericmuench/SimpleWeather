package digital.muench.eric.simpleweather.presentation.features.map.state.geolocation

import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.Latitude
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.Longitude
import org.maplibre.spatialk.geojson.Position

internal fun GeoLocation.toPosition() : Position {
    return Position(
        latitude = latitude.value,
        longitude = longitude.value,
    )
}

internal fun Position.toGeoLocation(): GeoLocation {
    return GeoLocation(
        latitude = Latitude(latitude),
        longitude = Longitude(longitude),
    )
}
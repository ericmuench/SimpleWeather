package digital.muench.eric.simpleweather.presentation.features.map.state

import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation

sealed interface MapUiEvent {
    data object OnGeoLocationSyncFinished : MapUiEvent
    data object OnGeoPermissionRequestCompleted : MapUiEvent
    data class OnShowPermissionRationaleChange(val showRationale: Boolean) : MapUiEvent
    data class OnSelectedTimeStampIndexChange(val index: Int) : MapUiEvent
    data class OnUserPinnedLocationChange(val location: GeoLocation?) : MapUiEvent
}
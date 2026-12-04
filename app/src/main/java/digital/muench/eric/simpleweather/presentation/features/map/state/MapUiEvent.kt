package digital.muench.eric.simpleweather.presentation.features.map.state

sealed interface MapUiEvent {
    data object OnGeoLocationSyncFinished : MapUiEvent
    data object OnGeoPermissionRequestCompleted : MapUiEvent
    data class OnShowPermissionRationaleChange(val showRationale: Boolean) : MapUiEvent
}
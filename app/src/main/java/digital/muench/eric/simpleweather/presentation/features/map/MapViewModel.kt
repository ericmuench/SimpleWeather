package digital.muench.eric.simpleweather.presentation.features.map

import androidx.lifecycle.ViewModel
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import digital.muench.eric.simpleweather.domain.features.geolocation.usecases.CompleteGeoPermissionRequestUseCase
import digital.muench.eric.simpleweather.domain.features.geolocation.usecases.GetUserGeoLocationUseCase
import digital.muench.eric.simpleweather.presentation.common.stateIn
import digital.muench.eric.simpleweather.presentation.features.map.state.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MapViewModel(
    getGeoLocation: GetUserGeoLocationUseCase,
    private val completeGeoPermission: CompleteGeoPermissionRequestUseCase,
) : ViewModel() {

    private val isPositionSyncRequired = MutableStateFlow(true)
    private val showPermissionRationale = MutableStateFlow(false)

    val state: StateFlow<MapUiState> = combine(
        getGeoLocation(),
        isPositionSyncRequired,
        showPermissionRationale,
    ) { result, isPositionSyncRequired, showPermissionRationale ->
        MapUiState(
            geoLocationUiState = when (result) {
                is AppResult.Loading -> GeoLocationUiState.None
                is AppResult.Error -> when (result.error) {
                    is GeoLocationError.Permission.NoPermission -> GeoLocationUiState.PermissionsRequired(
                        denial = result.error.state,
                    )

                    is GeoLocationError.GeoApi -> GeoLocationUiState.None
                }

                is AppResult.Success -> GeoLocationUiState.Data(
                    location = result.data,
                    isPositionSyncRequired = isPositionSyncRequired,
                )
            },
            showPermissionRationale = showPermissionRationale,
        )
    }.stateIn(
        initialValue = MapUiState(
            geoLocationUiState = GeoLocationUiState.None,
            showPermissionRationale = false,
        )
    )

    fun onEvent(event: MapUiEvent) {
        when (event) {
            is MapUiEvent.OnGeoLocationSyncFinished -> isPositionSyncRequired.update { false }
            is MapUiEvent.OnGeoPermissionRequestCompleted -> completeGeoPermission()
            is MapUiEvent.OnShowPermissionRationaleChange -> showPermissionRationale.update { event.showRationale }
        }
    }
}
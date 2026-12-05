package digital.muench.eric.simpleweather.presentation.features.map

import androidx.lifecycle.ViewModel
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import digital.muench.eric.simpleweather.domain.features.geolocation.usecases.CompleteGeoPermissionRequestUseCase
import digital.muench.eric.simpleweather.domain.features.geolocation.usecases.GetUserGeoLocationUseCase
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.usecases.GetRainRadarConfigUseCase
import digital.muench.eric.simpleweather.presentation.common.stateIn
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.rainradar.RainRadarUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MapViewModel(
    getGeoLocation: GetUserGeoLocationUseCase,
    getRainRadarConfig: GetRainRadarConfigUseCase,
    private val completeGeoPermission: CompleteGeoPermissionRequestUseCase,
) : ViewModel() {

    private val isPositionSyncRequired = MutableStateFlow(true)
    private val showPermissionRationale = MutableStateFlow(false)

    val state: StateFlow<MapUiState> = combine(
        getGeoLocation(),
        isPositionSyncRequired,
        showPermissionRationale,
        getRainRadarConfig()
    ) { geoLocationResult, isPositionSyncRequired, showPermissionRationale, rainRadarConfigResult ->
        MapUiState(
            geoLocationUiState = geoLocationResult.toGeoLocationUiState(
                isPositionSyncRequired = isPositionSyncRequired,
            ),
            rainRadarUiState = rainRadarConfigResult.toRainRadarUiState(),
            showPermissionRationale = showPermissionRationale,
        )
    }.stateIn(
        initialValue = MapUiState(
            geoLocationUiState = GeoLocationUiState.None,
            rainRadarUiState = RainRadarUiState.None,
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

    private fun AppResult<*, GeoLocation, GeoLocationError>.toGeoLocationUiState(
        isPositionSyncRequired: Boolean,
    ) : GeoLocationUiState {
        return when (this) {
            is AppResult.Loading -> GeoLocationUiState.None
            is AppResult.Error -> when (error) {
                is GeoLocationError.Permission.NoPermission -> GeoLocationUiState.PermissionsRequired(
                    denial = error.state,
                )

                is GeoLocationError.GeoApi -> GeoLocationUiState.None
            }

            is AppResult.Success -> GeoLocationUiState.Data(
                location = data,
                isPositionSyncRequired = isPositionSyncRequired,
            )
        }
    }
    
    private fun AppResult<*, RainRadarConfig, *>.toRainRadarUiState() : RainRadarUiState {
        return when(this) {
            is AppResult.Error -> RainRadarUiState.None
            is AppResult.Loading -> RainRadarUiState.None
            is AppResult.Success -> RainRadarUiState.Data(data)
        }
    }
}
package digital.muench.eric.simpleweather.presentation.features.map

import androidx.lifecycle.ViewModel
import digital.muench.eric.simpleweather.domain.common.combine
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocation
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationError
import digital.muench.eric.simpleweather.domain.features.geolocation.usecases.CompleteGeoPermissionRequestUseCase
import digital.muench.eric.simpleweather.domain.features.geolocation.usecases.GetUserGeoLocationUseCase
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarConfig
import digital.muench.eric.simpleweather.domain.features.rainradar.usecases.GetRainRadarConfigUseCase
import digital.muench.eric.simpleweather.presentation.common.stateIn
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.UserGpsLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.rainradar.RainRadarUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MapViewModel(
    getGeoLocation: GetUserGeoLocationUseCase,
    getRainRadarConfig: GetRainRadarConfigUseCase,
    private val completeGeoPermission: CompleteGeoPermissionRequestUseCase,
) : ViewModel() {

    private val isPositionSyncRequired = MutableStateFlow(true)
    private val userPinnedLocation = MutableStateFlow<GeoLocation?>(null)

    private val showPermissionRationale = MutableStateFlow(false)

    private val selectedTimestampIndex = MutableStateFlow(0)

    val state: StateFlow<MapUiState> = combine(
        getGeoLocation(),
        userPinnedLocation,
        isPositionSyncRequired,
        showPermissionRationale,
        getRainRadarConfig().coerceSelectedTimeStampIndex(),
        selectedTimestampIndex
    ) { geoLocationResult, userPinnedLocation, isPositionSyncRequired, showPermissionRationale, rainRadarConfigResult, selectedTSIndex ->
        MapUiState(
            geoLocationUiState = geoLocationResult.toGeoLocationUiState(
                isPositionSyncRequired = isPositionSyncRequired,
                userPinnedLocation = userPinnedLocation,
            ),
            rainRadarUiState = rainRadarConfigResult.toRainRadarUiState(
                selectedIndex = selectedTSIndex,
            ),
            showPermissionRationale = showPermissionRationale,
        )
    }.stateIn(
        initialValue = MapUiState(
            geoLocationUiState = GeoLocationUiState(
                isPositionSyncRequired = false,
                userPinnedLocation = null,
                userGpsLocationState = UserGpsLocationUiState.None,
            ),
            rainRadarUiState = RainRadarUiState.None,
            showPermissionRationale = false,
        )
    )

    fun onEvent(event: MapUiEvent) {
        when (event) {
            is MapUiEvent.OnGeoLocationSyncFinished -> isPositionSyncRequired.update { false }
            is MapUiEvent.OnGeoPermissionRequestCompleted -> completeGeoPermission()
            is MapUiEvent.OnShowPermissionRationaleChange -> showPermissionRationale.update { event.showRationale }
            is MapUiEvent.OnSelectedTimeStampIndexChange -> selectedTimestampIndex.update { event.index }
            is MapUiEvent.OnUserPinnedLocationChange -> userPinnedLocation.update { event.location }
        }
    }

    private fun AppResult<*, GeoLocation, GeoLocationError>.toGeoLocationUiState(
        isPositionSyncRequired: Boolean,
        userPinnedLocation: GeoLocation?
    ): GeoLocationUiState {
        return GeoLocationUiState(
            userPinnedLocation = userPinnedLocation,
            isPositionSyncRequired = isPositionSyncRequired,
            userGpsLocationState = when (this) {
                is AppResult.Loading -> UserGpsLocationUiState.None
                is AppResult.Error -> when (error) {
                    is GeoLocationError.Permission.NoPermission -> UserGpsLocationUiState.PermissionsRequired(
                        denial = error.state,
                    )

                    is GeoLocationError.GeoApi -> UserGpsLocationUiState.None
                }

                is AppResult.Success -> UserGpsLocationUiState.Data(location = data)
            }
        )
    }

    private fun AppResult<*, RainRadarConfig, *>.toRainRadarUiState(
        selectedIndex: Int,
    ): RainRadarUiState {
        return when (this) {
            is AppResult.Error -> RainRadarUiState.None
            is AppResult.Loading -> RainRadarUiState.None
            is AppResult.Success -> RainRadarUiState.Data(
                host = data.host,
                timeBasedPaths = data.timeBasedPaths.toList(),
                selectedIndex = selectedIndex
            )
        }
    }

    private fun <P, E> Flow<AppResult<P, RainRadarConfig, E>>.coerceSelectedTimeStampIndex(): Flow<AppResult<P, RainRadarConfig, E>> {
        return onEach { result ->
            when (result) {
                is AppResult.Error -> Unit
                is AppResult.Loading -> Unit
                is AppResult.Success -> selectedTimestampIndex.update { index ->
                    val stamps = result.data.timeBasedPaths.keys.toList()
                    index.coerceIn(stamps.indices)
                }
            }
        }
    }
}
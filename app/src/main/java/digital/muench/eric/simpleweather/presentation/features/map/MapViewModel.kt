package digital.muench.eric.simpleweather.presentation.features.map

import androidx.lifecycle.ViewModel
import digital.muench.eric.simpleweather.domain.common.entities.AppResult
import digital.muench.eric.simpleweather.domain.features.map.usecases.GetUserGeoLocationUseCase
import digital.muench.eric.simpleweather.presentation.common.stateIn
import digital.muench.eric.simpleweather.presentation.features.map.state.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MapViewModel(
    getGeoLocation: GetUserGeoLocationUseCase,
) : ViewModel() {
    val state: StateFlow<MapUiState> = getGeoLocation()
        .map { result ->
            MapUiState(
                geoLocationUiState = when (result) {
                    is AppResult.Error -> GeoLocationUiState.None
                    is AppResult.Loading -> GeoLocationUiState.None
                    is AppResult.Success -> GeoLocationUiState.Data(result.data)
                }
            )
        }
        .stateIn(
            initialValue = MapUiState(
                geoLocationUiState = GeoLocationUiState.None,
            )
        )
}
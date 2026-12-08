package digital.muench.eric.simpleweather.presentation.features.map.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import digital.muench.eric.simpleweather.presentation.common.icons.AppIcons
import digital.muench.eric.simpleweather.presentation.common.icons.locationOn
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.toPosition
import org.maplibre.compose.overlay.MapOverlayScope
import org.maplibre.compose.overlay.PointerPinButton

@Composable
fun MapOverlayScope.MapPinButton(
    geoLocationUiState: GeoLocationUiState,
    modifier: Modifier = Modifier,
) {
    geoLocationUiState.userPinnedLocation?.let {
        PointerPinButton(
            modifier = modifier,
            targetPosition = it.toPosition()
        ) {
            Icon(
                imageVector = AppIcons.locationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}
package digital.muench.eric.simpleweather.presentation.features.map.components.effects

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.app.ActivityCompat
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState

@Composable
internal fun GeoLocationPermissionEffect(
    geoLocationUiState: GeoLocationUiState,
    onShowRationale: () -> Unit,
    onRequestPermissions: (permissions: List<String>) -> Unit,
) {
    val activity = LocalActivity.current
    val onRequestPermissions by rememberUpdatedState(onRequestPermissions)
    val onShowRationale by rememberUpdatedState(onShowRationale)

    LaunchedEffect(geoLocationUiState, activity) {
        when (geoLocationUiState) {
            is GeoLocationUiState.Data -> Unit
            is GeoLocationUiState.None -> Unit
            is GeoLocationUiState.PermissionsRequired -> when {
                activity?.shouldShowRationale(geoLocationUiState.denial.allPermissions) == true -> {
                    onShowRationale()
                }

                !geoLocationUiState.denial.hasAskedBefore -> onRequestPermissions(geoLocationUiState.denial.allPermissions)
            }
        }
    }
}

private fun Activity.shouldShowRationale(permissions: List<String>): Boolean {
    return permissions.any { permission ->
        ActivityCompat.shouldShowRequestPermissionRationale(this, permission)
    }
}
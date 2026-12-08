package digital.muench.eric.simpleweather.presentation.features.map.components.effects

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.app.ActivityCompat
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.UserGpsLocationUiState

@Composable
internal fun GeoLocationPermissionEffect(
    userGpsLocationUiState: UserGpsLocationUiState,
    onShowRationale: () -> Unit,
    onRequestPermissions: (permissions: List<String>) -> Unit,
) {
    val activity = LocalActivity.current
    val onRequestPermissions by rememberUpdatedState(onRequestPermissions)
    val onShowRationale by rememberUpdatedState(onShowRationale)

    LaunchedEffect(userGpsLocationUiState, activity) {
        when (userGpsLocationUiState) {
            is UserGpsLocationUiState.Data -> Unit
            is UserGpsLocationUiState.None -> Unit
            is UserGpsLocationUiState.PermissionsRequired -> when {
                activity?.shouldShowRationale(userGpsLocationUiState.denial.allPermissions) == true -> {
                    onShowRationale()
                }

                !userGpsLocationUiState.denial.hasAskedBefore -> onRequestPermissions(userGpsLocationUiState.denial.allPermissions)
            }
        }
    }
}

private fun Activity.shouldShowRationale(permissions: List<String>): Boolean {
    return permissions.any { permission ->
        ActivityCompat.shouldShowRequestPermissionRationale(this, permission)
    }
}
package digital.muench.eric.simpleweather.presentation.features.map.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import digital.muench.eric.simpleweather.R
import digital.muench.eric.simpleweather.presentation.common.components.permission.PermissionRationaleDialog
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.UserGpsLocationUiState

@Composable
fun MapLocationPermissionRationale(
    gpsLocationUiState: UserGpsLocationUiState,
    onDismissRequest: () -> Unit,
    onRequestPermissions: (permissions: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    PermissionRationaleDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        onConfirmButtonClick = {
            when (gpsLocationUiState) {
                is UserGpsLocationUiState.Data -> Unit
                is UserGpsLocationUiState.None -> Unit
                is UserGpsLocationUiState.PermissionsRequired -> onRequestPermissions(gpsLocationUiState.denial.allPermissions)
            }
        },
        title = stringResource(R.string.location_permission_rationale_title),
        description = stringResource(R.string.location_permission_rationale_description),
    )
}
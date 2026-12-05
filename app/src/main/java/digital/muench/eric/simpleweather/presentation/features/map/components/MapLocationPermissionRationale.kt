package digital.muench.eric.simpleweather.presentation.features.map.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import digital.muench.eric.simpleweather.R
import digital.muench.eric.simpleweather.presentation.common.components.permission.PermissionRationaleDialog
import digital.muench.eric.simpleweather.presentation.features.map.state.geolocation.GeoLocationUiState

@Composable
fun MapLocationPermissionRationale(
    geoLocationUiState: GeoLocationUiState,
    onDismissRequest: () -> Unit,
    onRequestPermissions: (permissions: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    PermissionRationaleDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        onConfirmButtonClick = {
            when (geoLocationUiState) {
                is GeoLocationUiState.Data -> Unit
                is GeoLocationUiState.None -> Unit
                is GeoLocationUiState.PermissionsRequired -> onRequestPermissions(geoLocationUiState.denial.allPermissions)
            }
        },
        title = stringResource(R.string.location_permission_rationale_title),
        description = stringResource(R.string.location_permission_rationale_description),
    )
}
package digital.muench.eric.simpleweather

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.muench.eric.simpleweather.presentation.features.map.MapScreen
import digital.muench.eric.simpleweather.presentation.features.map.MapViewModel
import digital.muench.eric.simpleweather.presentation.features.map.state.GeoLocationUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiEvent
import digital.muench.eric.simpleweather.presentation.theme.SimpleWeatherTheme
import org.koin.compose.viewmodel.koinViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            SimpleWeatherTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets()
                ) { innerPadding ->

                    val viewModel = koinViewModel<MapViewModel>()
                    val uiState by viewModel.state.collectAsStateWithLifecycle()

                    val activity = LocalActivity.current
                    val permissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) {
                        viewModel.onEvent(MapUiEvent.OnGeoPermissionRequestCompleted)
                    }
                    var showPermissionRationale by retain { mutableStateOf(false) }

                    LaunchedEffect(uiState.geoLocationUiState) {
                        when (val locationState = uiState.geoLocationUiState) {
                            is GeoLocationUiState.Data -> Unit
                            is GeoLocationUiState.None -> Unit
                            is GeoLocationUiState.PermissionsRequired -> when {
                                activity?.shouldShowRationale(locationState.denial.allPermissions) == true -> {
                                    showPermissionRationale = true
                                }

                                !locationState.denial.hasAskedBefore -> permissionLauncher.launch(
                                    locationState.denial.allPermissions.toTypedArray(),
                                )
                            }
                        }
                    }

                    if(showPermissionRationale) {
                        AlertDialog(
                            onDismissRequest = { showPermissionRationale = false },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        when (val locationState = uiState.geoLocationUiState) {
                                            is GeoLocationUiState.Data -> Unit
                                            is GeoLocationUiState.None -> Unit
                                            is GeoLocationUiState.PermissionsRequired -> when {
                                                locationState.denial.hasAskedBefore -> {
                                                    permissionLauncher.launch(
                                                        locationState.denial.allPermissions.toTypedArray(),
                                                    )
                                                    showPermissionRationale = false
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.location_permission_rationale_confirm_button)
                                    )
                                }
                            },
                            dismissButton = {
                                Button(
                                    onClick = {
                                        viewModel.onEvent(MapUiEvent.OnGeoPermissionRequestCompleted)
                                        showPermissionRationale = false
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.location_permission_rationale_dismiss_button)
                                    )
                                }
                            },
                            title = {
                                Text(
                                    text = stringResource(R.string.location_permission_rationale_title),
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(R.string.location_permission_rationale_description),
                                )
                            },
                        )
                    }

                    MapScreen(
                        uiState = uiState,
                        onEvent = viewModel::onEvent,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    private fun Activity.shouldShowRationale(permissions: List<String>): Boolean {
        return permissions.any { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(this, permission)
        }
    }
}
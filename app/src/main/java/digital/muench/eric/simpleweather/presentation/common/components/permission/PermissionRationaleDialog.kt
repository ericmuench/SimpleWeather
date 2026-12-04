package digital.muench.eric.simpleweather.presentation.common.components.permission

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import digital.muench.eric.simpleweather.R

@Composable
fun PermissionRationaleDialog(
    onDismissRequest: () -> Unit,
    title: String, // stringResource(R.string.location_permission_rationale_title)
    description: String, // stringResource(R.string.location_permission_rationale_description)
    onConfirmButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissButtonClick: () -> Unit = onDismissRequest,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = onConfirmButtonClick
            ) {
                Text(text = stringResource(R.string.permission_rationale_confirm_button))
            }
        },
        dismissButton = {
            Button(
                onClick = onDismissButtonClick,
            ) {
                Text(text = stringResource(R.string.permission_rationale_dismiss_button))
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(text = description)
        },
    )
}
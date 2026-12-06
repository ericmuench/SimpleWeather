package digital.muench.eric.simpleweather.presentation.features.map.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import digital.muench.eric.simpleweather.presentation.common.icons.AppIcons
import digital.muench.eric.simpleweather.presentation.common.icons.myLocation

@Composable
fun MyLocationFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    FloatingActionButton(
        modifier = modifier,
        onClick = onClick,
    ) {
        Icon(
            imageVector = AppIcons.myLocation,
            contentDescription = contentDescription,
        )
    }
}
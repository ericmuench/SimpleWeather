package digital.muench.eric.simpleweather.ui.screen.map

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle

@Composable
fun MapScreen(modifier: Modifier = Modifier) {
    val systemBarColor = MaterialTheme.colorScheme.background.copy(alpha = 0.75f)

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(
            uri = when(isSystemInDarkTheme()) {
                true -> "https://tiles.openfreemap.org/styles/dark"
                false -> "https://tiles.openfreemap.org/styles/positron"
            }
        )
    )

    Box(modifier = modifier) {

        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
        )

        StatusBarBackground(systemBarColor)
        NavBarBackground(systemBarColor)
    }
}

@Composable
fun BoxScope.StatusBarBackground(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val insetPaddings = WindowInsets.systemBars.asPaddingValues().plus(PaddingValues(16.dp))

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(insetPaddings.calculateTopPadding())
            .background(
                Brush.verticalGradient(
                    listOf(
                        color,
                        Color.Transparent,
                    )
                )
            )
            .align(Alignment.TopCenter)
    )
}

@Composable
private fun BoxScope.NavBarBackground(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val insetPaddings = WindowInsets.navigationBars.asPaddingValues().plus(PaddingValues(32.dp))

    val bottom = insetPaddings.calculateBottomPadding()
    val start = insetPaddings.calculateStartPadding(LocalLayoutDirection.current)
    val end = insetPaddings.calculateEndPadding(LocalLayoutDirection.current)

    when {
        bottom > start && bottom > end -> {
            Spacer(
                modifier = modifier
                    .fillMaxWidth()
                    .height(bottom)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                color,
                            )
                        )
                    )
                    .align(Alignment.BottomCenter)
            )
        }
        start > end -> {
            Spacer(
                modifier = modifier
                    .fillMaxHeight()
                    .width(start)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                color,
                                Color.Transparent,
                            )
                        )
                    )
                    .align(Alignment.CenterStart)
            )
        }
        end > start -> {
            Spacer(
                modifier = modifier
                    .fillMaxHeight()
                    .width(end)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                color,
                                Color.Transparent,
                            )
                        )
                    )
                    .align(Alignment.CenterEnd)
            )
        }
    }
}
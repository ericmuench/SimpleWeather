package digital.muench.eric.simpleweather.presentation.common.components.systembars

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp

@Composable
internal fun BoxScope.StatusBarBackground(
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
internal fun BoxScope.NavBarBackground(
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
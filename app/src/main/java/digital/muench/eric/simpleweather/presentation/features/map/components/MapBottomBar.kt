package digital.muench.eric.simpleweather.presentation.features.map.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import digital.muench.eric.simpleweather.presentation.features.map.state.MapUiState
import digital.muench.eric.simpleweather.presentation.features.map.state.rainradar.RainRadarUiState

@Composable
internal fun MapBottomBar(
    uiState: MapUiState,
    onFabClick: () -> Unit,
    onSelectedSliderStepIndexChange: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    transitionSpec: AnimatedContentTransitionScope<*>.() -> ContentTransform = MapBottomBarDefaults.SliderTransitionSpec,
) {
    MapBottomBar(
        modifier = modifier,
        fab = {
            MyLocationFloatingActionButton(
                onClick = onFabClick,
            )
        },
        sliderText = {
            AnimatedContent(
                targetState = uiState.rainRadarUiState,
                contentKey = { it::class },
                transitionSpec = transitionSpec,
            ) { targetState ->
                when (targetState) {
                    is RainRadarUiState.Data -> {
                        SuggestionChip(
                            onClick = {},
                            label = {
                                Text(text = targetState.sliderTextData)
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.background.copy(
                                    alpha = 0.75f,
                                ),
                                labelColor = MaterialTheme.colorScheme.onBackground,
                            ),
                        )
                    }

                    is RainRadarUiState.None -> Unit
                }
            }

        },
        slider = {
            AnimatedContent(
                targetState = uiState.rainRadarUiState,
                contentKey = { it::class },
                transitionSpec = transitionSpec,
            ) { targetState ->
                when (targetState) {
                    is RainRadarUiState.Data -> {
                        val sliderState = rememberSliderState(
                            value = targetState.selectedIndex.toFloat(),
                            steps = (targetState.sliderData.size - 2).coerceAtLeast(0),
                            trackRange = 0f..targetState.sliderData.lastIndex.toFloat(),
                        )

                        LaunchedEffect(targetState.selectedIndex) {
                            sliderState.value = targetState.selectedIndex.toFloat()
                        }

                        Slider(
                            modifier = Modifier,
                            state = sliderState,
                            onValueChange = { onSelectedSliderStepIndexChange(it.toInt()) },
                        )
                    }

                    is RainRadarUiState.None -> Unit
                }

            }

        },
    )
}

internal object MapBottomBarDefaults {
    val SliderTransitionSpec: AnimatedContentTransitionScope<*>.() -> ContentTransform = {
        val enter = fadeIn() + slideInVertically()
        val exit = fadeOut()

        enter.togetherWith(exit).using(SizeTransform(clip = false))
    }
}

@Composable
internal fun MapBottomBar(
    slider: @Composable () -> Unit,
    fab: @Composable () -> Unit,
    sliderText: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val space = 16.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(space)
            .padding(WindowInsets.safeContent.asPaddingValues()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(space)
    ) {
        sliderText()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                slider()
            }
            fab()
        }
    }
}

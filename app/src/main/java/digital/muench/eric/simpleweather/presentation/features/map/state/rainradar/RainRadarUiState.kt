package digital.muench.eric.simpleweather.presentation.features.map.state.rainradar

import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarHost
import digital.muench.eric.simpleweather.domain.features.rainradar.entities.RainRadarPath
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.char
import kotlin.time.Instant

sealed interface RainRadarUiState {
    data object None : RainRadarUiState
    data class Data(
        val host: RainRadarHost,
        val timeBasedPaths: List<Pair<Instant, RainRadarPath>>,
        val selectedIndex: Int,
    ) : RainRadarUiState {

        companion object {
            private val DateTimeFormat = DateTimeComponents.Format {
                hour()
                char(':')
                minute()
            }
        }

        val sliderData = timeBasedPaths.map { it.first }

        val layerSelectedPath = timeBasedPaths[selectedIndex].second
        val layerData = timeBasedPaths
            .subList(
                fromIndex = selectedIndex.minus(1).coerceAtLeast(0),
                toIndex = selectedIndex.plus(2).coerceAtMost(timeBasedPaths.size),
            )
            .map { it.second }

        val sliderTextData = timeBasedPaths[selectedIndex]
            .first
            .format(DateTimeFormat)
    }
}
package digital.muench.eric.simpleweather.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.seconds

context(vm: ViewModel)
fun <T> Flow<T>.stateIn(
    started: SharingStarted = SharingStarted.WhileSubscribed(5.seconds.inWholeMilliseconds),
    initialValue: T
): StateFlow<T> {
    return stateIn(
        scope = vm.viewModelScope,
        started = started,
        initialValue = initialValue,
    )
}
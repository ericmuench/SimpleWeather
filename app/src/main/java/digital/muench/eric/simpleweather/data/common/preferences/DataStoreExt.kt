package digital.muench.eric.simpleweather.data.common.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

fun <T : Any> DataStore<Preferences>.getDataDistinct(
    onError: suspend FlowCollector<Preferences>.(cause: Throwable) -> Unit = {
        emit(emptyPreferences())
    },
    key: Preferences.Key<T>,
) : Flow<T?> {
    return getDataDistinct(
        onError = onError,
        query = { prefs ->
            prefs[key]
        },
    )
}

fun <T> DataStore<Preferences>.getDataDistinct(
    onError: suspend FlowCollector<Preferences>.(cause: Throwable) -> Unit = {
        emit(emptyPreferences())
    },
    query: (prefs: Preferences) -> T,
) : Flow<T> {
    return data
        .catch(onError)
        .map(query)
        .distinctUntilChanged()
}
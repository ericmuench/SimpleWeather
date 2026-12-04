package digital.muench.eric.simpleweather.data.features.geolocation.datasources.permission

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import digital.muench.eric.simpleweather.data.common.preferences.getDataDistinct
import digital.muench.eric.simpleweather.data.features.geolocation.datasources.di.GeoLocationDataStore
import digital.muench.eric.simpleweather.domain.features.geolocation.entities.GeoLocationPermissionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import org.koin.core.annotation.Singleton

@Singleton
internal class GeoLocationPermissionDataSourceImpl(
    @GeoLocationDataStore private val dataStore: DataStore<Preferences>,
    private val application: Application,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob())
) : GeoLocationPermissionDataSource {

    private companion object {
        val HAS_ASKED_FOR_PERMISSION_BEFORE_KEY = booleanPreferencesKey("location.permission.has-asked")
        val permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )
    }
    
    private val lifecycleCallback = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, bundle: Bundle?) = Unit
        override fun onActivityDestroyed(activity: Activity) = Unit
        override fun onActivityPaused(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, bundle: Bundle) = Unit
        override fun onActivityStarted(activity: Activity) = Unit
        override fun onActivityStopped(activity: Activity) = Unit

        override fun onActivityResumed(activity: Activity) {
            scope.launch {
                refreshTrigger.emit(Unit)
            }
        }
    }
    
    init {
        application.registerActivityLifecycleCallbacks(lifecycleCallback)
    }

    private val refreshTrigger = MutableSharedFlow<Unit>()

    override fun getGeoLocationPermissionState(): Flow<GeoLocationPermissionState> {
        return refreshTrigger
            .onStart { emit(Unit) }
            .map {
                val hasAnyPermission = permissions.any { application.hasPermission(it) }

                when {
                    hasAnyPermission -> {
                        // You can use the API that requires the permission.
                        GeoLocationPermissionState.Allowed(permissions)
                    }
                    
                    else -> GeoLocationPermissionState.Denied(
                        allPermissions = permissions,
                        hasAskedBefore = hasAskedForPermissionBefore(),
                    )
                }
            }.distinctUntilChanged()
    }

    override fun completePermissionRequest() {
        scope.launch {
            dataStore.edit { prefs ->
                prefs[HAS_ASKED_FOR_PERMISSION_BEFORE_KEY] = true
            }
            refreshTrigger.emit(Unit)
        }
    }

    private fun Context.hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    private suspend fun hasAskedForPermissionBefore() : Boolean {
        return dataStore
            .getDataDistinct(key = HAS_ASKED_FOR_PERMISSION_BEFORE_KEY)
            .firstOrNull()
            ?: false
    }
}
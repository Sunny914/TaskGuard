package dev.taskguard

import android.app.Application
import android.util.Log
import androidx.room.Room
import com.amplitude.android.Amplitude
import com.amplitude.android.Configuration
import com.amplitude.android.DefaultTrackingOptions
import com.amplitude.android.TrackingOptions
import com.amplitude.core.events.BaseEvent

class TaskGuardApp : Application() {
    val repository by lazy {
        val database = Room.databaseBuilder(this, TaskDb::class.java, "tasks.db").build()
        LocalRepository(database.tasks(), api())
    }
    val analytics: AnalyticsTracker by lazy {
        val key = BuildConfig.AMPLITUDE_API_KEY
        if (key.isBlank()) {
            silent
        } else {
            try {
                val configuration = Configuration(
                    apiKey = key,
                    context = this,
                    locationListening = false,
                    defaultTracking = DefaultTrackingOptions.NONE,
                    trackingOptions = TrackingOptions().disableIpAddress().disableLatLng().disableAdid()
                        .disableAppSetId().disableCity().disableRegion().disableCountry().disableCarrier()
                )
                val sdk = Amplitude(configuration)
                if (BuildConfig.DEBUG) {
                    Log.i("TaskGuardAnalytics", "Tracker initialized region=${configuration.serverZone}")
                }
                AnalyticsTracker { name, properties ->
                    if (BuildConfig.DEBUG) {
                        val event = BaseEvent().apply {
                            eventType = name
                            eventProperties = properties.toMutableMap()
                        }
                        sdk.track(event) { uploadedEvent, status, _ ->
                            Log.i("TaskGuardAnalytics", "Upload ${uploadedEvent.eventType} HTTP=$status")
                        }
                        Log.i("TaskGuardAnalytics", "Queued $name properties=$properties")
                        sdk.flush()
                    } else {
                        sdk.track(name, properties)
                    }
                }
            } catch (_: RuntimeException) {
                if (BuildConfig.DEBUG) {
                    Log.w("TaskGuardAnalytics", "Tracker initialization failed")
                }
                silent
            }
        }
    }
}

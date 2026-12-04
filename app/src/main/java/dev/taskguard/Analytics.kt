package dev.taskguard

import android.app.Application
import androidx.room.Room
import com.amplitude.android.Amplitude
import com.amplitude.android.Configuration
import com.amplitude.android.DefaultTrackingOptions
import com.amplitude.android.TrackingOptions

class TaskGuardApp : Application() {
    val repository by lazy {
        val database = Room.databaseBuilder(this, TaskDb::class.java, "tasks.db").build()
        LocalRepository(database.tasks(), api())
    }
    val analytics: AnalyticsTracker by lazy {
        val key = BuildConfig.AMPLITUDE_API_KEY
        if (key.isBlank()) silent else {
            val sdk = Amplitude(Configuration(apiKey = key, context = this,
                locationListening = false, defaultTracking = DefaultTrackingOptions.NONE,
                trackingOptions = TrackingOptions().disableIpAddress().disableLatLng().disableAdid()
                    .disableAppSetId().disableCity().disableRegion().disableCountry().disableCarrier()))
            AnalyticsTracker { name, properties -> sdk.track(name, properties) }
        }
    }
}

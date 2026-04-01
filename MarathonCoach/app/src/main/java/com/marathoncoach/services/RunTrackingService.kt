package com.marathoncoach.services

import android.app.*
import android.content.Intent
import android.location.Location
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.marathoncoach.MainActivity
import com.marathoncoach.utils.PaceCalculator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import org.json.JSONArray
import org.json.JSONObject

class RunTrackingService : Service() {

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        const val ACTION_STOP = "ACTION_STOP"
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "run_tracking_channel"

        private val _locationUpdates = MutableSharedFlow<LocationUpdate>(extraBufferCapacity = 64)
        val locationUpdates: SharedFlow<LocationUpdate> = _locationUpdates

        private val pathPoints = mutableListOf<Pair<Double, Double>>()

        fun getPathPointsJson(): String {
            val array = JSONArray()
            pathPoints.forEach { (lat, lng) ->
                array.put(JSONObject().apply {
                    put("lat", lat)
                    put("lng", lng)
                })
            }
            return array.toString()
        }
    }

    data class LocationUpdate(
        val latitude: Double,
        val longitude: Double,
        val totalDistanceMeters: Double,
        val currentPaceSecondsPerKm: Double,
        val speedMs: Double
    )

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var lastLocation: Location? = null
    private var totalDistanceMeters = 0.0
    private var isTracking = false
    private var lastSpeedMs = 0.0
    private var lastUpdateTime = 0L

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        pathPoints.clear()
        setupLocationCallback()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startForeground(NOTIFICATION_ID, buildNotification("Starting run..."))
                startLocationTracking()
                isTracking = true
            }
            ACTION_PAUSE -> {
                isTracking = false
                fusedLocationClient.removeLocationUpdates(locationCallback)
                updateNotification("Run paused")
            }
            ACTION_RESUME -> {
                isTracking = true
                startLocationTracking()
                updateNotification("Running...")
            }
            ACTION_STOP -> {
                isTracking = false
                fusedLocationClient.removeLocationUpdates(locationCallback)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun setupLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (!isTracking) return
                val location = result.lastLocation ?: return

                // Add to path
                pathPoints.add(Pair(location.latitude, location.longitude))

                // Calculate distance from last location
                val last = lastLocation
                var segmentDistance = 0.0
                if (last != null) {
                    segmentDistance = last.distanceTo(location).toDouble()
                    // Filter GPS noise — ignore implausible jumps
                    if (segmentDistance < 50 || location.accuracy < 30) {
                        totalDistanceMeters += segmentDistance
                    }
                }
                lastLocation = location

                // Calculate current pace from speed
                val speedMs = location.speed.takeIf { it > 0 } ?: lastSpeedMs
                lastSpeedMs = speedMs
                val currentPace = if (speedMs > 0.1) 1000.0 / speedMs else 0.0

                val update = LocationUpdate(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    totalDistanceMeters = totalDistanceMeters,
                    currentPaceSecondsPerKm = currentPace,
                    speedMs = speedMs.toDouble()
                )
                _locationUpdates.tryEmit(update)

                updateNotification(
                    "${PaceCalculator.formatDistance(totalDistanceMeters)} • ${PaceCalculator.formatPace(currentPace)}/km"
                )
            }
        }
    }

    private fun startLocationTracking() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 2000L
        ).apply {
            setMinUpdateIntervalMillis(1000L)
            setMinUpdateDistanceMeters(5f)
        }.build()

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            // Permission not granted — handled at UI layer
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Run Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Live run tracking notifications"
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(contentText: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Marathon Coach — Running")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(text))
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

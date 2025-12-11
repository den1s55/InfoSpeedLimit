package com.example.infospeedlimit

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.preference.PreferenceManager
import com.google.android.gms.location.*
import kotlin.math.roundToInt

class SpeedService : Service() {

    private val CHANNEL_ID = "speed_channel"
    private val NOTIF_ID = 1

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private lateinit var tone: ToneGenerator
    private var lastBeepTime = 0L
    private val beepCooldown = 2500L

    private var lastLocation: android.location.Location? = null
    private var gpsFix = false

    override fun onCreate() {
        super.onCreate()

        tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
        createNotificationChannel()

        // Начальное уведомление
        startForeground(NOTIF_ID, buildNotification("Ожидание GPS..."))

        fusedClient = LocationServices.getFusedLocationProviderClient(this)

        val req = LocationRequest.create().apply {
            interval = 1000
            fastestInterval = 500
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return

                // Первая локация → GPS найден!
                if (!gpsFix) {
                    gpsFix = true
                    updateNotification("0 км/ч")
                }

                var speed = 0f

                // Если у Android есть встроенная скорость
                if (loc.hasSpeed()) {
                    speed = loc.speed
                } else {
                    // Иначе считаем сами, через предыдущую точку
                    lastLocation?.let { prev ->
                        val dist = loc.distanceTo(prev) // метры
                        val dt = (loc.time - prev.time) / 1000f
                        if (dt > 0) speed = dist / dt
                    }
                }

                lastLocation = loc

                val kmh = (speed * 3.6).roundToInt()

                updateNotification("$kmh км/ч")
                checkLimit(kmh)
            }
        }

        try {
            fusedClient.requestLocationUpdates(req, locationCallback, mainLooper)
        } catch (e: SecurityException) {
            stopSelf()
        }
    }

    private fun checkLimit(kmh: Int) {
        val limit = PreferenceManager.getDefaultSharedPreferences(this)
            .getInt("speed_limit_kmh", 80)

        if (kmh > limit) {
            val now = SystemClock.elapsedRealtime()
            if (now - lastBeepTime >= beepCooldown) {
                lastBeepTime = now
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 300)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val chan = NotificationChannel(
                CHANNEL_ID, "Speed", NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(chan)
        }
    }

    private fun buildNotification(text: String): Notification {
        val intent = Intent(this, MainActivity::class.java)

        val pi = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("InfoSpeedLimit")
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(text))
    }

    override fun onDestroy() {
        super.onDestroy()
        fusedClient.removeLocationUpdates(locationCallback)
        tone.release()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

package com.example.semester

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.lifecycleScope
import com.example.semester.data.AppDatabase
import com.example.semester.pages.Catch
import com.example.semester.pages.Mons
import com.example.semester.pages.Settings
import com.example.semester.pages.Shop
import kotlinx.coroutines.launch
import kotlin.getValue

class MainActivity : ComponentActivity(), SensorEventListener {

    private val viewModel: MainViewModel by viewModels()

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // For high-pass filter to remove gravity
    private var gravity = FloatArray(3)
    private val alpha = 0.9f // filter constant, adjust for sensitivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 0)
        }

        // create/get the singleton DB once
        val db = AppDatabase.getDatabase(this)

        // pass DB into ViewModel so it can save/load itself
        viewModel.setDatabase(db)

        // load data async
        lifecycleScope.launch {
            viewModel.loadAllFromDatabase()
        }

        createNotificationChannel()

        // Initialize sensor manager and accelerometer
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            // Notifications when timer reaches 0
            LaunchedEffect(viewModel.timeLeft) {
                if (viewModel.timeLeft == 0 && viewModel.notificationsEnabled.value) {
                    sendTimerDoneNotification()
                }
            }

            when (viewModel.currentPage) {
                1 -> Catch(viewModel)
                2 -> Mons(viewModel)
                3 -> Shop(viewModel)
                4 -> Settings(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)

        // short blocking save to reduce chance of losing changes when user backgrounds the app
        lifecycleScope.launch {
            viewModel.saveAllSafely()
        }
    }

    override fun onStop() {
        super.onStop()
        // blocking save: give database writes a better chance to finish when app is swiped away
        viewModel.saveAllBlocking()
    }

    // Motion sensor callback
    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                val linearAccel = FloatArray(3)

                // High-pass filter to remove gravity
                for (i in 0..2) {
                    gravity[i] = alpha * gravity[i] + (1 - alpha) * it.values[i]
                    linearAccel[i] = it.values[i] - gravity[i]
                }

                // Delegate shake logic to ViewModel
                viewModel.handleShake(linearAccel)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "timer_channel",
            "Timer Notifications",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    private fun sendTimerDoneNotification() {
        // Check Android 13+ notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
            if (granted != PackageManager.PERMISSION_GRANTED) {
                return // User denied permission → silently ignore
            }
        }

        val builder = NotificationCompat.Builder(this, "timer_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Timer Finished")
            .setContentText("Your timer has completed!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        NotificationManagerCompat.from(this)
            .notify(1001, builder.build())
    }
}

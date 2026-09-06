package com.example.sonus

import android.app.Application
import android.content.Context
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import com.example.sonus.network.VpnConfig
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class SonusApp : Application() {

    companion object {
        const val CHANNEL_ID = "playback_channel"
        lateinit var appContext: Context
            private set
    }

    override fun onCreate() {
        super.onCreate()
        appContext = this
        
        initKoin(
            vpnConfig = VpnConfig(
                serverPublicKey = BuildConfig.WG_SERVER_PUBLIC_KEY,
                serverEndpoint = BuildConfig.WG_SERVER_ENDPOINT,
                clientPrivateKey = BuildConfig.WG_CLIENT_PRIVATE_KEY
            )
        ) {
            androidLogger()
            androidContext(this@SonusApp)
        }

        // Force dark mode for Retro Studio theme globally
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.playback_channel_name)
            val descriptionText = getString(R.string.playback_channel_desc)
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}

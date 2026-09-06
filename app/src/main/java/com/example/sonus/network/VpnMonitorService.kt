package com.example.sonus.network

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class VpnMonitorService : Service() {
    private val vpnManager: VpnManager by inject()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        Log.d("SonusVPN", "Aplikacja została usunięta z listy zadań. Zamykanie VPN...")
        scope.launch {
            vpnManager.stopVpn()
            stopSelf()
        }
    }
}

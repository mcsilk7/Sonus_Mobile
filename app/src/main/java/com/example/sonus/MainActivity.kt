package com.example.sonus

import android.net.VpnService
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import com.example.sonus.network.SessionRepository
import com.example.sonus.ui.navigation.*
import com.example.sonus.ui.theme.SonusTheme
import com.example.sonus.network.UpdateManager
import com.example.sonus.network.VpnManager
import com.example.sonus.repository.MusicRepository
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val sessionRepo: SessionRepository by inject()
    private val vpnManager: VpnManager by inject()
    private val repository: MusicRepository by inject()

    private val vpnPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            startVpn()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            SonusTheme {
                val onSave: (String, String, Long, String?) -> Unit = { token, user, id, role ->
                    sessionRepo.saveSession(token, user, id, role ?: "USER")
                }
                
                val startScreen = if (sessionRepo.isLoggedIn()) {
                    AdaptiveMainScreen(
                        userId = sessionRepo.getUserId(),
                        username = sessionRepo.getUsername() ?: "OPERATOR",
                        role = sessionRepo.getRole() ?: "USER",
                        onSaveSession = onSave,
                        isDesktop = false
                    )
                } else {
                    LoginScreen(
                        onSaveSession = onSave
                    )
                }

                Navigator(screen = startScreen) { navigator ->
                    SlideTransition(navigator)
                }
            }
        }

        // System logic
        checkVpnPermission()
        checkForUpdates()
    }

    private fun checkVpnPermission() {
        val vpnIntent = VpnService.prepare(this)
        if (vpnIntent != null) {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Wymagana Autoryzacja VPN")
                .setMessage("Aplikacja Sonus musi utworzyć bezpieczny tunel. Kliknij OK i zaakceptuj prośbę systemową.")
                .setPositiveButton("OK") { _, _ ->
                    try {
                        vpnPermissionLauncher.launch(vpnIntent)
                    } catch (e: Exception) {
                        android.util.Log.e("SonusVPN", "Launch failed", e)
                    }
                }
                .setCancelable(false)
                .show()
        } else {
            startVpn()
        }
    }

    private fun startVpn() {
        lifecycleScope.launch {
            try {
                vpnManager.startVpn()
                Toast.makeText(this@MainActivity, "VPN: Połączono", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Błąd VPN: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun checkForUpdates() {
        lifecycleScope.launch {
            try {
                val release = repository.getLatestRelease()
                val currentVersion = BuildConfig.VERSION_NAME
                val newVersion = release.tagName.removePrefix("v")
                
                if (newVersion != currentVersion) {
                    androidx.appcompat.app.AlertDialog.Builder(this@MainActivity)
                        .setTitle("Dostępna Aktualizacja v$newVersion")
                        .setMessage("Nowa wersja systemu jest gotowa do instalacji. Pobrać teraz?")
                        .setPositiveButton("::DOWNLOAD") { _, _ ->
                            UpdateManager.checkAndDownloadUpdate(this@MainActivity, release)
                        }
                        .setNegativeButton("[ ABORT ]", null)
                        .show()
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}

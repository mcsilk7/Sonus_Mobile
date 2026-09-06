import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import com.example.sonus.network.SessionRepository
import ui.DesktopDI
import ui.components.*
import com.example.sonus.ui.components.SonusLogoPainter
import com.example.sonus.ui.navigation.*
import com.example.sonus.ui.theme.SonusTheme
import com.example.sonus.ui.theme.StudioBg
import org.koin.core.component.get


fun main() {
    // Force Skiko to use a specific temp/data directory in Flatpak
    val skikoDir = java.io.File(System.getProperty("user.home") + "/.skiko")
    if (!skikoDir.exists()) skikoDir.mkdirs()
    val skikoLib = java.io.File(skikoDir, "libskiko-linux-x64.so")
    if (skikoLib.exists()) {
        System.setProperty("skiko.library.path", skikoDir.absolutePath)
    } else {
        System.setProperty("skiko.data.dir", skikoDir.absolutePath)
    }

    DesktopDI.init()
    val sessionRepo: SessionRepository = DesktopDI.get()
    
    application {
        val icon = SonusLogoPainter()
        val windowState = rememberWindowState(
            width = 1280.dp,
            height = 800.dp
        )

        Window(
            onCloseRequest = {
                try {
                    val isFlatpak = java.io.File("/.flatpak-info").exists()
                    val command = if (isFlatpak) {
                        arrayOf("flatpak-spawn", "--host", "sudo", "-n", "wg-quick", "down", "/tmp/sonus_vpn.conf")
                    } else {
                        arrayOf("sudo", "-n", "wg-quick", "down", "/tmp/sonus_vpn.conf")
                    }
                    Runtime.getRuntime().exec(command).waitFor()
                } catch (e: Exception) {}
                exitApplication()
            },
            title = "Sonus",
            icon = icon,
            state = windowState
        ) {
            LaunchedEffect(window) {
                val studioBgAwt = java.awt.Color(20, 18, 15) // #14120F
                window.background = studioBgAwt
                window.contentPane.background = studioBgAwt
            }

            SonusTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = StudioBg) {
                    val startScreen = if (sessionRepo.isLoggedIn()) {
                        AdaptiveMainScreen(
                            userId = sessionRepo.getUserId(),
                            username = sessionRepo.getUsername() ?: "OPERATOR",
                            role = sessionRepo.getRole() ?: "USER",
                            onSaveSession = { token, user, id, role ->
                                sessionRepo.saveSession(token, user, id, role ?: "USER")
                            },
                            isDesktop = true
                        )
                    } else {
                        LoginScreen(
                            onSaveSession = { token, user, id, role ->
                                sessionRepo.saveSession(token, user, id, role ?: "USER")
                            }
                        )
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Navigator(screen = startScreen) { navigator ->
                            SlideTransition(navigator)
                        }
                    }
                }
            }
        }
    }
}

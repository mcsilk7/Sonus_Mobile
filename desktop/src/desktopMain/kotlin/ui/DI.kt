package ui

import com.example.sonus.initKoin
import com.example.sonus.network.SessionRepository
import com.example.sonus.network.VpnConfig
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.io.File
import java.util.Properties

object DesktopDI : KoinComponent {

    fun init() {
        val props = Properties()
        var localPropsFile = File("local.properties")
        if (!localPropsFile.exists()) {
            localPropsFile = File("../local.properties")
        }
        
        if (localPropsFile.exists()) {
            localPropsFile.inputStream().use { props.load(it) }
        }

        initKoin(
            vpnConfig = VpnConfig(
                serverPublicKey = props.getProperty("WG_SERVER_PUBLIC_KEY") ?: "",
                serverEndpoint = props.getProperty("WG_SERVER_ENDPOINT") ?: "",
                clientPrivateKey = props.getProperty("WG_CLIENT_PRIVATE_KEY") ?: ""
            )
        )

        val sessionRepo: SessionRepository = get()

        // Start background synchronization
        network.DesktopSyncManager.startSyncCycle(sessionRepo)
    }
}

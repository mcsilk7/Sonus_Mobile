package network

import com.example.sonus.PlatformNetworkMonitor
import com.example.sonus.network.SessionRepository
import com.example.sonus.repository.MusicRepository
import kotlinx.coroutines.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object DesktopSyncManager : KoinComponent {
    private val repository: MusicRepository by inject()
    private val networkMonitor: PlatformNetworkMonitor by inject()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var syncJob: Job? = null

    fun startSyncCycle(sessionRepo: SessionRepository) {
        syncJob?.cancel()
        syncJob = scope.launch {
            while (isActive) {
                if (networkMonitor.isNetworkAvailable()) {
                    processSyncQueue(sessionRepo)
                }
                delay(30_000)
            }
        }
    }

    private suspend fun processSyncQueue(sessionRepo: SessionRepository) {
        val pendingActions = repository.getPendingSyncActions()
        if (pendingActions.isEmpty()) return

        val userId = sessionRepo.getUserId()
        if (userId == -1L) return

        println("SONUS_SYNC: Processing ${pendingActions.size} pending actions...")

        for (action in pendingActions) {
            try {
                val success = when (action.actionType) {
                    "TOGGLE_FAVORITE" -> {
                        val song = action.songId?.let { repository.getSongById(it) }
                        if (song != null) {
                            repository.toggleFavorite(userId, song)
                            true
                        } else false
                    }
                    "ADD_ALBUM" -> action.albumId?.let { repository.addAlbumToLibrary(userId, it) } ?: true
                    "REMOVE_ALBUM" -> action.albumId?.let { repository.removeAlbumFromLibrary(userId, it) } ?: true
                    "ADD_SONG_TO_PLAYLIST" -> {
                        val pId = action.playlistId
                        val sId = action.songId
                        if (pId != null && sId != null) {
                            repository.addSongToPlaylist(pId, sId)
                        } else true
                    }
                    "REMOVE_SONG_FROM_PLAYLIST" -> {
                        val pId = action.playlistId
                        val sId = action.songId
                        if (pId != null && sId != null) {
                            repository.removeSongFromPlaylist(pId, sId)
                        } else true
                    }
                    else -> true
                }

                if (success) {
                    repository.deleteSyncAction(action)
                    println("SONUS_SYNC: Action ${action.actionType} synced successfully.")
                }
            } catch (e: Exception) {
                println("SONUS_SYNC: Failed to sync action ${action.actionType}: ${e.message}")
            }
        }
    }
}

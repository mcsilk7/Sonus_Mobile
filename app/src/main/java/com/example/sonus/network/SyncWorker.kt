package com.example.sonus.network

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.sonus.repository.MusicRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params), KoinComponent {
    private val repository: MusicRepository by inject()
    private val sessionRepo: SessionRepository by inject()

    override suspend fun doWork(): Result {
        val pendingActions = repository.getPendingSyncActions()
        if (pendingActions.isEmpty()) return Result.success()
        
        val userId = sessionRepo.getUserId()
        if (userId == -1L) return Result.failure()

        var allSuccessful = true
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
                    else -> true
                }
                
                if (success) {
                    repository.deleteSyncAction(action)
                } else {
                    allSuccessful = false
                }
            } catch (e: Exception) {
                allSuccessful = false
            }
        }
        
        return if (allSuccessful) Result.success() else Result.retry()
    }
}

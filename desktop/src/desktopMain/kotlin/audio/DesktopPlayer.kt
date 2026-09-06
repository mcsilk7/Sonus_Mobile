package audio

import androidx.compose.runtime.*
import com.example.sonus.audio.AudioPlayer
import com.example.sonus.network.SongDTO
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ui.DesktopDI
import org.koin.core.component.get

object DesktopPlayer {
    private val audioPlayer: AudioPlayer by lazy { DesktopDI.get() }
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    var isPlaying by mutableStateOf(false)
        private set

    var currentSong by mutableStateOf<SongDTO?>(null)
        private set

    private val _progress = mutableStateOf(0f)
    var progress: Float
        get() = _progress.value
        set(value) {
            _progress.value = value
            audioPlayer.seekTo(value)
        }
    
    var volume by mutableStateOf(1f)

    init {
        scope.launch {
            audioPlayer.isPlaying.collect { isPlaying = it }
        }
        scope.launch {
            audioPlayer.currentSong.collect { currentSong = it }
        }
        scope.launch {
            audioPlayer.progress.collect { _progress.value = it }
        }
    }

    fun togglePlay() {
        audioPlayer.togglePlayPause()
    }
}

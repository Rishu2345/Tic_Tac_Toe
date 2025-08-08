package com.example.tictactoe

import android.content.Context
import android.media.MediaPlayer
import android.media.browse.MediaBrowser
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


class MainViewModel : ViewModel(),DefaultLifecycleObserver {
    private var mediaPlayer: MediaPlayer? = null
    private val auth = FirebaseAuth.getInstance()
    private val fireStoreFunction = FireStoreFunction()
    override fun onStart(owner: LifecycleOwner){
        super.onStart(owner)
        val userId = auth.currentUser?.email?:return
        fireStoreFunction.updateUserStatus(userId,"Online"){}
        fireStoreFunction.removePendingRequest(userId){}
        fireStoreFunction.removeGamingId(userId){}
    }

    override fun onStop(owner: LifecycleOwner){
        super.onStop(owner)
        val userId = auth.currentUser?.email?:return
        fireStoreFunction.updateUserStatus(userId,"Offline"){}
    }

    var currentUser: FirebaseUser? by mutableStateOf(auth.currentUser)
        private set

    fun checkUserSession() {
        currentUser = auth.currentUser
    }

    var symbol by mutableStateOf("")
        private set


    var opponentName by mutableStateOf("")
        private set


    // MutableStateFlow to track user sign-in details
    var userName by mutableStateOf("Rishu Singh")  // ✅ Correct usage
        private set

    var userId by mutableStateOf("rishuuchiha819@gmail.com")  // ✅ Correct usage
        private set

    @RequiresApi(Build.VERSION_CODES.O)
    fun getCurrentDate(): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        return LocalDateTime.now().format(formatter)
    }

    fun updateUserName(name: String) {
        userName = name
    }

    fun updateUserId(id: String) {
        userId = id
    }


    fun updateSymbol(id: String) {
        symbol = id
    }

    fun updateOpponent(id: String) {
        opponentName = id
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun storeGamingHistory(result: String,context: Context) {
        val db = GameDatabase.getDatabase(context)
        val gameDao = db.historyDao();
        viewModelScope.launch(Dispatchers.IO) { // Switch to IO thread for DB operations
            try {
                val historyEntry = UserGamesHistory(
                    opponentName = opponentName,
                    date = getCurrentDate(),
                    result = result
                )
                gameDao.setTheHistory(historyEntry)
            } catch (e: Exception) {
                Log.e("StoreGamingHistory", "Error storing game history", e)
            }
        }
    }



    private var exoPlayer: ExoPlayer? = null

    fun playAudio(context: Context, audioUri: String, volume: Float = 0.5f, loop: Boolean = false) {

        exoPlayer?.release()


        exoPlayer = ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(audioUri))
            prepare()
            playWhenReady = true
            setVolume(volume)
            repeatMode = if (loop) ExoPlayer.REPEAT_MODE_ONE else ExoPlayer.REPEAT_MODE_OFF // Enable looping
        }

    }


    fun stopAudio() {
        exoPlayer?.release()
        exoPlayer = null
    }


    fun playSound(context: Context, soundResId: Int) {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }

        val mediaPlayer = MediaPlayer.create(context, soundResId)
        mediaPlayer.start()
        mediaPlayer.setOnCompletionListener { it.release() } // Release resources
    }



    fun getRandomTheme(): Theme {
        return ThemeData.themes.random()
    }

    // Ready state (simulate loading)
    private var _isReady = MutableStateFlow(false)
    var isReady = _isReady.asStateFlow()

    init {
        viewModelScope.launch {
            delay(3000) // Simulate loading time
            _isReady.value = true
        }
    }
}

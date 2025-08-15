package com.example.tictactoe

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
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

    fun convertBoardIntoFloatArray(
        board: List<List<String>>,
        yourSymbol: String,      // Human player symbol
        opponentSymbol: String   // Bot's symbol
    ): FloatArray {
        val returnArray = FloatArray(9)
        for (i in 0 until 9) {
            returnArray[i] = when (board[i / 3][i % 3]) {
                yourSymbol -> -1f        // Player
                opponentSymbol -> 1f     // Bot
                else -> 0f               // Empty
            }
        }
        return returnArray
    }

    fun convertFloatArrayToBoard(
        floatArray: FloatArray,
        yourSymbol: String,
        opponentSymbol: String
    ): List<List<String>> {
        val board = mutableListOf(
            mutableListOf("", "", ""),
            mutableListOf("", "", ""),
            mutableListOf("", "", "")
        )
        for (i in 0 until 9) {
            board[i / 3][i % 3] = when (floatArray[i]) {
                -1f -> yourSymbol
                1f -> opponentSymbol
                else -> ""
            }
        }
        return board
    }

    fun botsMove(
        bot: TicTacToeBot,
        board: SnapshotStateList<MutableList<String>>,
        yourSymbol: String,
        opponentSymbol: String
    ): SnapshotStateList<MutableList<String>> {
        val boardArray = convertBoardIntoFloatArray(board, yourSymbol, opponentSymbol)
        var moveIndex: Int
        Log.d("board", "Board: ${boardArray.contentToString()}")
        if(boardArray.max() == 0f && boardArray.min() == 0f){
            moveIndex = (0..8).random()
        }
        else{
            val predication = bot.getBestMove(boardArray)
            Log.d("bot Output", predication.toString())
            moveIndex = predication[0]
            var i = 1
            while (i < 9 && boardArray[moveIndex] != 0f) {
                Log.d("moves", "wrong Move: $moveIndex")
                moveIndex = predication[i]
                i += 1
            }
        }
        boardArray[moveIndex] = 1f
        val newBoard = convertFloatArrayToBoard(boardArray, yourSymbol, opponentSymbol)

        board.clear()
        board.addAll(newBoard.map { it.toMutableList() })

        return board
    }

    fun resetGameBoard(
        board: SnapshotStateList<MutableList<String>>
    ): SnapshotStateList<MutableList<String>> {
        board.clear()
        board.addAll(
            listOf(
                mutableListOf("", "", ""),
                mutableListOf("", "", ""),
                mutableListOf("", "", "")
            )
        )
        return board
    }


}

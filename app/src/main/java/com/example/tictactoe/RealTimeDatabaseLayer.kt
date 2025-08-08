package com.example.tictactoe

import android.content.Context
import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue

class RealTimeDatabaseFunction(private val context: Context){
    private var gameListener: ValueEventListener? = null
    fun createGameSession(playerX: String, playerO: String, onResult: (String?) -> Unit) {
        val gameId = FirebaseDatabase.getInstance(context.getString(R.string.Database_Url)).reference.child("games").push().key ?: return

        val gameData = mapOf(
            "playerX" to playerX,
            "playerO" to playerO,
            "board" to listOf(
                listOf("", "", ""),
                listOf("", "", ""),
                listOf("", "", "")
            ),
            "turn" to playerX,
            "startingTurn" to playerX,
            "status" to "ongoing"
        )

        FirebaseDatabase.getInstance(context.getString(R.string.Database_Url)).reference.child("games").child(gameId)
            .setValue(gameData)
            .addOnSuccessListener {
                onResult(gameId) // Return the created game ID
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    fun listenForGameUpdates(gameId: String, onUpdate: (List<List<String>>, String) -> Unit) {
        val gameRef = FirebaseDatabase.getInstance(context.getString(R.string.Database_Url)).reference.child("games").child(gameId)

        gameListener?.let { gameRef.removeEventListener(it) }
        gameRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val board = snapshot.child("board").getValue<List<List<String>>>() ?: return
                val turn = snapshot.child("turn").getValue<String>() ?: return
                onUpdate(board, turn)

//                checkForWinner(board)?.let {
//                    gameRef.removeEventListener(this)
//                    gameListener = null
//                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Game", "Failed to read game data", error.toException())
            }
        })
    }

    fun makeMove(gameId: String, row: Int, col: Int, playerId: String, onSuccess: () -> Unit) {
        val gameRef = FirebaseDatabase.getInstance(context.getString(R.string.Database_Url)).reference.child("games").child(gameId)

        gameRef.get().addOnSuccessListener { snapshot ->
            val board = snapshot.child("board").getValue<List<List<String>>>()?.map { it.toMutableList() } ?: return@addOnSuccessListener
            val turn = snapshot.child("turn").getValue<String>() ?: return@addOnSuccessListener

            if (turn != playerId || board[row][col].isNotEmpty()) return@addOnSuccessListener

            // Update board
            board[row][col] = if (turn == snapshot.child("playerX").getValue<String>()) "X" else "O"
            val nextTurn = if (turn == snapshot.child("playerX").getValue<String>()) snapshot.child("playerO").getValue<String>() else snapshot.child("playerX").getValue<String>()

            gameRef.updateChildren(mapOf(
                "board" to board,
                "turn" to nextTurn
            )).addOnSuccessListener {
                onSuccess()
            }
        }
    }

    fun boardIsEmpty(board: List<List<String>>):Boolean{
        val emptyBoard = listOf(
            listOf("", "", ""),
            listOf("", "", ""),
            listOf("", "", "")
        )
        return (board.equals(emptyBoard))

    }
    fun resetBoard(gameId: String, onSuccess: () -> Unit) {
        val gameRef = FirebaseDatabase.getInstance(context.getString(R.string.Database_Url))
            .reference.child("games").child(gameId)

        gameRef.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) return@addOnSuccessListener

            val startingTurn = snapshot.child("startingTurn").getValue<String>() ?: return@addOnSuccessListener
            val playerX = snapshot.child("playerX").getValue<String>() ?: return@addOnSuccessListener
            val playerO = snapshot.child("playerO").getValue<String>() ?: return@addOnSuccessListener

            // Reset board to empty
            val board = listOf(
                listOf("", "", ""),
                listOf("", "", ""),
                listOf("", "", "")
            )

            // Decide next turn
            val nextTurn = if (startingTurn == playerX) playerO else playerX

            // Update Firebase
            gameRef.updateChildren(mapOf(
                "board" to board,
                "turn" to nextTurn
            )).addOnSuccessListener {
                onSuccess()
            }
        }
    }

    fun checkForWinner(board: List<List<String>>): String? {
        val winningCombinations = listOf(
            listOf(0 to 0, 0 to 1, 0 to 2), // Row 1
            listOf(1 to 0, 1 to 1, 1 to 2), // Row 2
            listOf(2 to 0, 2 to 1, 2 to 2), // Row 3
            listOf(0 to 0, 1 to 0, 2 to 0), // Column 1
            listOf(0 to 1, 1 to 1, 2 to 1), // Column 2
            listOf(0 to 2, 1 to 2, 2 to 2), // Column 3
            listOf(0 to 0, 1 to 1, 2 to 2), // Diagonal \
            listOf(0 to 2, 1 to 1, 2 to 0)  // Diagonal /
        )

        for (combo in winningCombinations) {
            val (a, b, c) = combo
            val symbol = board[a.first][a.second]
            if (symbol.isNotEmpty() && symbol == board[b.first][b.second] && symbol == board[c.first][c.second]) {
                return symbol // Winner ("X" or "O")
            }
        }

        if (board.all { row -> row.all { it.isNotEmpty() } }) return "Draw"
        return null
    }





}
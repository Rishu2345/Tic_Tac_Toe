package com.example.tictactoe

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TicTacToeBot(context: Context) {
    private val interpreter: Interpreter

    init {
        val modelBytes = context.assets.open("tic_tac_toe_model.tflite").readBytes()
        val buffer = ByteBuffer.allocateDirect(modelBytes.size)
            .order(ByteOrder.nativeOrder())
        buffer.put(modelBytes)
        buffer.rewind()
        interpreter = Interpreter(buffer)
    }

    fun getBestMove(boardState: FloatArray): List<Int> {
        require(boardState.size == 9) { "Board state must have exactly 9 elements" }

        Log.d("board", "Board: ${boardState.contentToString()}")

        val input = arrayOf(boardState) // shape [1,9]
        val output = Array(1) { FloatArray(9) }

        interpreter.run(input, output)

        Log.d("board", "Model Output: ${output.contentDeepToString()}")

        return output[0].indices.sortedByDescending{output[0][it]}
    }
}

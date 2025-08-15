package com.example.tictactoe

import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BotGameScreen(viewModel: MainViewModel) {

    val context = LocalContext.current
    val userId by remember { mutableStateOf(viewModel.userId) }
    var board = remember { mutableStateListOf(mutableListOf("","",""),mutableListOf("","",""),mutableListOf("","","")) }
    var turn by remember { mutableStateOf(true) }
    val realTimeDatabaseFunction = RealTimeDatabaseFunction(context)
    var showResult by remember{ mutableStateOf(false) }
    var result by remember {mutableStateOf("Draw !")}
    var msg by remember { mutableStateOf("It's a Draw")}
    val fireStoreFunction = FireStoreFunction()
    val theme by remember { mutableStateOf(viewModel.getRandomTheme()) }
    var moves by remember { mutableIntStateOf(0) }
    val ticTacToeBot = TicTacToeBot(LocalContext.current)
    val scope = rememberCoroutineScope()
    var chance by remember { mutableStateOf(true) }

    var color by remember { mutableStateOf(Color.LightGray) }

    val animatedSize by animateFloatAsState(if(showResult) 70f else 0f, label = "")



    LaunchedEffect(turn,chance) {
        if(!turn && realTimeDatabaseFunction.checkForWinner(board) == null){
            scope.launch {
                delay(listOf(500,1000,3000,2000,200).random().toLong())
                board = viewModel.botsMove(ticTacToeBot,board,"X","O")
                moves += 1
                turn = true
            }

        }
    }
    LaunchedEffect(moves) {
        if(moves > 2 && !showResult){
            Log.d("moves",board.toString())
            realTimeDatabaseFunction.checkForWinner(board)?.let { winner ->
                when (winner) {
                    "X" -> {
                        result = "Won"
                        msg = "Congratulation !"
                        color = Color(0xFF46A3FF)
                        fireStoreFunction.updateWins(userId){}
                    }
                    "O" -> {
                        result = "Lost"
                        msg = "Better Luck Next Time !"
                        color = Color(0xFFFF827E)
                        fireStoreFunction.updateLoss(userId){}
                    }
                    else -> {
                        result = "Draw"
                        msg = "Nice Fight"
                        color = Color.LightGray
                        fireStoreFunction.updateDraw(userId){}
                    }
                }
                showResult = true
            }
        }
    }



    Row(modifier = Modifier.fillMaxSize())
    {
        Image(painter = painterResource(theme.backgroundImage)
            ,contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            if(showResult) {
                Text(
                    text = result,
                    fontSize = 22.sp,
                    color = color
                )
                Text(
                    text = msg,
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }else
                Text(text = if(turn) "Your Turn" else "Please Wait",
                    fontSize = 20.sp,
                    color = Color(theme.primaryColor)
                )
        }


        FlowRow(
            modifier = Modifier
                .size(350.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(theme.primaryColor).copy(0.7f),
                            Color(theme.primaryColor).copy(0.3f)
                        ),
                        center = Offset(x = 0f, 100f),
                        radius = 1000f
                    ),
                    shape = RoundedCornerShape(30.dp)
                )
                .clip(RoundedCornerShape(30.dp)),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.SpaceEvenly,
            maxItemsInEachRow = 3
        ) {
            for (i in 0..2) {
                for (j in 0..2) {
                    BoardBlock(
                        symbol = board[i][j], // X, O, or empty
                        isPlayable = turn && board[i][j].isEmpty() && !showResult, // Allow only correct player to move
                        onMove = {
                            board[i][j] = "X"
                            moves += 1
                            turn = false
                        }
                    )
                }
            }
        }


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
        ){
            Button(onClick = {
                board = viewModel.resetGameBoard(board)
                viewModel.playSound(context,R.raw.click)
                showResult = false
                moves = 0
                turn = !chance
                chance = !chance

            },
                enabled = showResult,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(animatedSize.dp)
                    .align(Alignment.Center),
                colors = ButtonDefaults.buttonColors(containerColor = Color(theme.primaryColor), contentColor = Color(theme.secondaryColor)),
                shape = RoundedCornerShape(20.dp)

            ) {

                Icon(Icons.Outlined.Refresh,contentDescription = "")
                Text(text = " Play Again")

            }
        }

    }
}
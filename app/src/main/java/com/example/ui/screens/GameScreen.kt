package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameMode
import com.example.GameState
import com.example.Player
import com.example.ui.components.TicTacToeBoard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    state: GameState,
    isSoundEnabled: Boolean,
    onMove: (Int) -> Unit,
    onRematch: () -> Unit,
    onUndo: () -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TicTac", color = NeonText, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
                    }
                },
                actions = {
                    IconButton(onClick = onToggleSound) {
                        Icon(
                            if (isSoundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, 
                            contentDescription = "Toggle Sound",
                            tint = NeonText
                        )
                    }
                    IconButton(onClick = onUndo) {
                        Icon(Icons.Filled.Undo, contentDescription = "Undo", tint = NeonText)
                    }
                    IconButton(onClick = onRematch) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Rematch", tint = NeonText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Scores header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScoreCard(
                    title = if (state.mode == GameMode.AI) "YOU (X)" else "PLAYER 1 (X)",
                    score = state.scores[Player.X] ?: 0,
                    color = NeonCyan
                )
                Text("-", color = NeonText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                ScoreCard(
                    title = if (state.mode == GameMode.AI) "ROBOT (O)" else "PLAYER 2 (O)",
                    score = state.scores[Player.O] ?: 0,
                    color = NeonMagenta
                )
            }

            // Board
            TicTacToeBoard(
                board = state.board,
                winningLine = state.winningLine,
                onCellClick = onMove,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Game End Status & Rematch
            AnimatedVisibility(
                visible = state.winner != null || state.isDraw,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val statusText = when {
                        state.isDraw -> "DRAW!"
                        state.winner == Player.X -> if (state.mode == GameMode.AI) "YOU WON!" else "PLAYER 1 WINS!"
                        state.winner == Player.O -> if (state.mode == GameMode.AI) "ROBOT WINS!" else "PLAYER 2 WINS!"
                        else -> ""
                    }
                    val statusColor = when (state.winner) {
                        Player.X -> NeonCyan
                        Player.O -> NeonMagenta
                        else -> NeonText
                    }

                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        style = LocalTextStyle.current.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = statusColor.copy(alpha = 0.5f),
                                blurRadius = 20f
                            )
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = onRematch,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("PLAY AGAIN", color = NeonText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreCard(title: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(text = score.toString(), color = NeonText, fontSize = 32.sp, fontWeight = FontWeight.Black)
    }
}

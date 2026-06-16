package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.GameScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.theme.MyApplicationTheme

enum class Screen { MENU, GAME }

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TicTacApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun TicTacApp(viewModel: GameViewModel) {
    var currentScreen by remember { mutableStateOf(Screen.MENU) }
    val gameState by viewModel.state.collectAsState()

    Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            Screen.MENU -> {
                MenuScreen(
                    onStartGame = { mode, diff ->
                        viewModel.startGame(mode, diff)
                        currentScreen = Screen.GAME
                    }
                )
            }
            Screen.GAME -> {
                GameScreen(
                    state = gameState,
                    isSoundEnabled = viewModel.isSoundEnabled.value,
                    onMove = { viewModel.makeMove(it) },
                    onRematch = { viewModel.resetGame() },
                    onUndo = { viewModel.undoMove() },
                    onToggleSound = { viewModel.toggleSound() },
                    onBack = { currentScreen = Screen.MENU }
                )
            }
        }
    }
}

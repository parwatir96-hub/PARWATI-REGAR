package com.example

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class Player { X, O, NONE }
enum class Difficulty { EASY, MEDIUM, HARD }
enum class GameMode { AI, PvP }

data class GameState(
    val board: List<Player> = List(9) { Player.NONE },
    val currentTurn: Player = Player.X,
    val winner: Player? = null,
    val isDraw: Boolean = false,
    val winningLine: List<Int>? = null,
    val scores: Map<Player, Int> = mapOf(Player.X to 0, Player.O to 0),
    val mode: GameMode = GameMode.AI,
    val difficulty: Difficulty = Difficulty.HARD
)

class GameViewModel : ViewModel() {
    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state
    
    private val stateHistory = mutableListOf<GameState>()
    private var _isSoundEnabled = mutableStateOf(true)
    val isSoundEnabled: State<Boolean> = _isSoundEnabled

    private val winningCombinations = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Rows
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Columns
        listOf(0, 4, 8), listOf(2, 4, 6)                   // Diagonals
    )

    fun toggleSound() {
        _isSoundEnabled.value = !_isSoundEnabled.value
    }

    fun undoMove() {
        if (stateHistory.isEmpty()) return
        _state.update { stateHistory.removeLast() }
    }

    fun resetGame() {
        stateHistory.clear()
        val currentState = _state.value
        _state.update {
            it.copy(
                board = List(9) { Player.NONE },
                currentTurn = Player.X,
                winner = null,
                isDraw = false,
                winningLine = null
            )
        }
    }

    fun startGame(mode: GameMode, difficulty: Difficulty) {
        stateHistory.clear()
        _state.update {
            it.copy(
                mode = mode,
                difficulty = difficulty,
                board = List(9) { Player.NONE },
                currentTurn = Player.X,
                winner = null,
                isDraw = false,
                winningLine = null,
                scores = mapOf(Player.X to 0, Player.O to 0)
            )
        }
    }

    fun makeMove(index: Int) {
        val currentState = _state.value
        if (currentState.board[index] != Player.NONE || currentState.winner != null || currentState.isDraw) return

        stateHistory.add(currentState)

        // Make the human move
        val newBoard = currentState.board.toMutableList()
        newBoard[index] = currentState.currentTurn

        updateGameState(newBoard, currentState.currentTurn)

        // Trigger AI move if game is not over and it's AI mode
        val nextState = _state.value
        if (nextState.mode == GameMode.AI && nextState.winner == null && !nextState.isDraw && nextState.currentTurn == Player.O) {
            makeAIMove()
        }
    }

    private fun updateGameState(newBoard: List<Player>, lastTurn: Player) {
        val (winner, winningLine) = checkWinner(newBoard)
        val isDraw = winner == null && !newBoard.contains(Player.NONE)
        
        _state.update { currentState ->
            var newScores = currentState.scores
            if (winner != null) {
                newScores = newScores.toMutableMap().apply {
                    this[winner] = (this[winner] ?: 0) + 1
                }
            }
            
            currentState.copy(
                board = newBoard,
                currentTurn = if (lastTurn == Player.X) Player.O else Player.X,
                winner = winner,
                isDraw = isDraw,
                winningLine = winningLine,
                scores = newScores
            )
        }
    }

    private fun checkWinner(board: List<Player>): Pair<Player?, List<Int>?> {
        for (combo in winningCombinations) {
            val (a, b, c) = combo
            if (board[a] != Player.NONE && board[a] == board[b] && board[a] == board[c]) {
                return Pair(board[a], combo)
            }
        }
        return Pair(null, null)
    }

    // AI Logic
    private fun makeAIMove() {
        val currentState = _state.value
        val board = currentState.board

        val moveIndex = when (currentState.difficulty) {
            Difficulty.EASY -> getRandomMove(board)
            Difficulty.MEDIUM -> if (Math.random() > 0.5) getBestMove(board, Player.O) else getRandomMove(board)
            Difficulty.HARD -> getBestMove(board, Player.O)
        }

        if (moveIndex != -1) {
            val newBoard = board.toMutableList()
            newBoard[moveIndex] = Player.O
            updateGameState(newBoard, Player.O)
        }
    }

    private fun getRandomMove(board: List<Player>): Int {
        val availableMoves = board.indices.filter { board[it] == Player.NONE }
        return availableMoves.randomOrNull() ?: -1
    }

    private fun getBestMove(board: List<Player>, player: Player): Int {
        var bestScore = Int.MIN_VALUE
        var move = -1
        
        for (i in board.indices) {
            if (board[i] == Player.NONE) {
                val newBoard = board.toMutableList()
                newBoard[i] = player
                val score = minimax(newBoard, 0, false, player)
                if (score > bestScore) {
                    bestScore = score
                    move = i
                }
            }
        }
        return move
    }

    private fun minimax(board: List<Player>, depth: Int, isMaximizing: Boolean, aiPlayer: Player): Int {
        val opponent = if (aiPlayer == Player.O) Player.X else Player.O
        val (winner, _) = checkWinner(board)
        
        if (winner == aiPlayer) return 10 - depth
        if (winner == opponent) return -10 + depth
        if (!board.contains(Player.NONE)) return 0

        if (isMaximizing) {
            var bestScore = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i] == Player.NONE) {
                    val newBoard = board.toMutableList()
                    newBoard[i] = aiPlayer
                    val score = minimax(newBoard, depth + 1, false, aiPlayer)
                    bestScore = maxOf(bestScore, score)
                }
            }
            return bestScore
        } else {
            var bestScore = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i] == Player.NONE) {
                    val newBoard = board.toMutableList()
                    newBoard[i] = opponent
                    val score = minimax(newBoard, depth + 1, true, aiPlayer)
                    bestScore = minOf(bestScore, score)
                }
            }
            return bestScore
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.Player
import com.example.ui.theme.GridLineColor
import kotlinx.coroutines.launch

@Composable
fun TicTacToeBoard(
    board: List<Player>,
    winningLine: List<Int>?,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.aspectRatio(1f)) {
        // Draw Grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val cellWidth = canvasWidth / 3
            val cellHeight = canvasHeight / 3

            val gridPaint = Paint().apply {
                color = GridLineColor
                style = PaintingStyle.Stroke
                strokeWidth = 10f
                strokeCap = StrokeCap.Round
            }
            gridPaint.asFrameworkPaint().apply {
                setShadowLayer(20f, 0f, 0f, GridLineColor.toArgb())
            }

            drawIntoCanvas { canvas ->
                // Vertical lines
                canvas.drawLine(Offset(cellWidth, 0f), Offset(cellWidth, canvasHeight), gridPaint)
                canvas.drawLine(Offset(cellWidth * 2, 0f), Offset(cellWidth * 2, canvasHeight), gridPaint)
                // Horizontal lines
                canvas.drawLine(Offset(0f, cellHeight), Offset(canvasWidth, cellHeight), gridPaint)
                canvas.drawLine(Offset(0f, cellHeight * 2), Offset(canvasWidth, cellHeight * 2), gridPaint)
                
                // Draw Winning Line
                if (winningLine != null && winningLine.size == 3) {
                    val p1 = winningLine[0]
                    val p2 = winningLine[2]
                    
                    val startX = (p1 % 3) * cellWidth + cellWidth / 2
                    val startY = (p1 / 3) * cellHeight + cellHeight / 2
                    val endX = (p2 % 3) * cellWidth + cellWidth / 2
                    val endY = (p2 / 3) * cellHeight + cellHeight / 2
                    
                    val winPaint = Paint().apply {
                        color = Color.White
                        style = PaintingStyle.Stroke
                        strokeWidth = 16f
                        strokeCap = StrokeCap.Round
                    }
                    winPaint.asFrameworkPaint().apply {
                        setShadowLayer(30f, 0f, 0f, Color.White.toArgb())
                    }
                    canvas.drawLine(Offset(startX, startY), Offset(endX, endY), winPaint)
                }
            }
        }

        // Draw Interactive Cells
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0..2) {
                Row(modifier = Modifier.weight(1f)) {
                    for (col in 0..2) {
                        val index = row * 3 + col
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White)
                                ) { onCellClick(index) }
                                .padding(12.dp)
                        ) {
                           val player = board[index]
                           if (player == Player.X) {
                               NeonX()
                           } else if (player == Player.O) {
                               NeonO()
                           }
                        }
                    }
                }
            }
        }
    }
}

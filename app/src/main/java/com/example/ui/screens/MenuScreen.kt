package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Difficulty
import com.example.GameMode
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanGlow
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMagentaGlow
import com.example.ui.theme.NeonText

@Composable
fun MenuScreen(
    onStartGame: (GameMode, Difficulty) -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(Difficulty.HARD) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "TIC TAC",
            color = NeonCyan,
            fontSize = 56.sp,
            fontWeight = FontWeight.Black,
            style = LocalTextStyle.current.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = NeonCyanGlow,
                    blurRadius = 30f
                )
            )
        )
        Text(
            text = "TOE",
            color = NeonMagenta,
            fontSize = 56.sp,
            fontWeight = FontWeight.Black,
            style = LocalTextStyle.current.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = NeonMagentaGlow,
                    blurRadius = 30f
                )
            )
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Difficulty Selector
        Text(text = "AI DIFFICULTY", color = NeonText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Difficulty.entries.forEach { diff ->
                val isSelected = selectedDifficulty == diff
                val color = if (isSelected) NeonCyan else Color.Transparent
                val textColor = if (isSelected) MaterialTheme.colorScheme.background else NeonText
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color)
                        .border(1.dp, NeonCyan.copy(alpha = if (isSelected) 1f else 0.5f), RoundedCornerShape(8.dp))
                        .clickable { selectedDifficulty = diff }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = diff.name, color = textColor, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Play vs AI
        Button(
            onClick = { onStartGame(GameMode.AI, selectedDifficulty) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
            shape = RoundedCornerShape(12.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            Text("PLAY WITH ROBOT", color = MaterialTheme.colorScheme.background, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Play vs Human
        OutlinedButton(
            onClick = { onStartGame(GameMode.PvP, Difficulty.EASY) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, NeonCyan),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("PLAY WITH HUMAN", color = NeonCyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

package com.example.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

@Composable
fun NeonX(modifier: Modifier = Modifier, color: Color = NeonCyan) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val size = this.size
        val padding = size.width * 0.2f
        
        val paint = Paint().apply {
            this.color = color
            this.style = PaintingStyle.Stroke
            this.strokeWidth = 12f
            this.strokeCap = StrokeCap.Round
        }
        
        val frameworkPaint = paint.asFrameworkPaint().apply {
            setShadowLayer(25f, 0f, 0f, color.toArgb())
        }

        val path = Path().apply {
            moveTo(padding, padding)
            lineTo(size.width - padding, size.height - padding)
            moveTo(size.width - padding, padding)
            lineTo(padding, size.height - padding)
        }

        drawIntoCanvas { canvas ->
            canvas.drawPath(path, paint)
        }
    }
}

@Composable
fun NeonO(modifier: Modifier = Modifier, color: Color = NeonMagenta) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val size = this.size
        val radius = (size.width / 2) * 0.6f
        
        val paint = Paint().apply {
            this.color = color
            this.style = PaintingStyle.Stroke
            this.strokeWidth = 12f
        }
        
        val frameworkPaint = paint.asFrameworkPaint().apply {
            setShadowLayer(25f, 0f, 0f, color.toArgb())
        }

        drawIntoCanvas { canvas ->
            canvas.drawCircle(
                center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2),
                radius = radius,
                paint = paint
            )
        }
    }
}

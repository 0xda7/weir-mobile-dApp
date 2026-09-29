package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.WeirBorderBright
import com.example.ui.theme.WeirMint
import com.example.ui.theme.WeirViolet
import kotlin.math.abs

@Composable
fun WeirIdenticon(
    seed: String,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 40.dp,
    isAgent: Boolean = false
) {
    val pattern = remember(seed) {
        val hash = abs(seed.hashCode())
        val grid = Array(5) { BooleanArray(5) }
        var tempHash = hash
        for (row in 0 until 5) {
            for (col in 0 until 3) {
                val filled = (tempHash and 1) == 1
                grid[row][col] = filled
                grid[row][4 - col] = filled // symmetrical mirror
                tempHash = if (tempHash > 1) tempHash shr 1 else abs(seed.drop(row).hashCode())
            }
        }
        grid
    }

    val foregroundColor = if (isAgent) WeirMint else WeirViolet
    val borderColor = if (isAgent) WeirMint else WeirViolet

    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .border(1.5.dp, borderColor.copy(alpha = 0.6f), CircleShape)
    ) {
        Canvas(modifier = Modifier.size(sizeDp)) {
            // Draw background
            drawRect(Color(0xFF191324))

            val blockSize = size.width / 5f
            for (r in 0 until 5) {
                for (c in 0 until 5) {
                    if (pattern[r][c]) {
                        drawRect(
                            color = foregroundColor.copy(alpha = 0.9f),
                            topLeft = Offset(c * blockSize, r * blockSize),
                            size = Size(blockSize, blockSize)
                        )
                    }
                }
            }
        }
    }
}

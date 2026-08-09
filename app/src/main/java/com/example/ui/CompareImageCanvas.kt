package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun CompareImageCanvas(
    originalBitmap: Bitmap,
    upscaledBitmap: Bitmap?,
    splitPosition: Float,
    onSplitPositionChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
    ) {
        if (upscaledBitmap == null) {
            // Single view showing input bitmap
            Canvas(modifier = Modifier.fillMaxSize()) {
                val imgBitmap = originalBitmap.asImageBitmap()
                drawImage(
                    image = imgBitmap,
                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                )
            }

            // Original resolution badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                color = Color.Black.copy(alpha = 0.75f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Original: ${originalBitmap.width} x ${originalBitmap.height}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        } else {
            // Split Comparison View
            val origImage = originalBitmap.asImageBitmap()
            val upscaledImage = upscaledBitmap.asImageBitmap()

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val newPos = change.position.x / size.width
                            onSplitPositionChange(newPos)
                        }
                    }
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val splitX = canvasWidth * splitPosition.coerceIn(0.01f, 0.99f)

                // 1. Draw Upscaled Image on right side background
                val rightPath = Path().apply {
                    addRect(Rect(splitX, 0f, canvasWidth, canvasHeight))
                }
                clipPath(rightPath) {
                    drawImage(
                        image = upscaledImage,
                        dstSize = IntSize(canvasWidth.roundToInt(), canvasHeight.roundToInt())
                    )
                }

                // 2. Draw Original Image on left side
                val leftPath = Path().apply {
                    addRect(Rect(0f, 0f, splitX, canvasHeight))
                }
                clipPath(leftPath) {
                    drawImage(
                        image = origImage,
                        dstSize = IntSize(canvasWidth.roundToInt(), canvasHeight.roundToInt())
                    )
                }

                // 3. Draw Split Line Divider
                drawLine(
                    color = Color.White,
                    start = Offset(splitX, 0f),
                    end = Offset(splitX, canvasHeight),
                    strokeWidth = 3.dp.toPx()
                )

                // 4. Draw Drag Handle Circle in middle
                drawCircle(
                    color = Color.White,
                    radius = 16.dp.toPx(),
                    center = Offset(splitX, canvasHeight / 2f)
                )
            }

            // Top Badges (Before / After & Resolution Stats)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BEFORE (${originalBitmap.width}x${originalBitmap.height})",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Compare,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AFTER HD (${upscaledBitmap.width}x${upscaledBitmap.height})",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Drag Helper Chip at bottom
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp),
                color = Color.Black.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.UnfoldMore,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Drag left/right to compare",
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

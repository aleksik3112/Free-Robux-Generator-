package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ContentCatalog
import com.example.ui.theme.CobaltCard
import com.example.ui.theme.GoldSpark
import com.example.ui.theme.HeroNavy
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun LuckyWheelDialog(
    alreadySpunToday: Boolean,
    onClaimPrize: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val slices = ContentCatalog.wheelSlices
    val sliceAngle = 360f / slices.size
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var spinning by remember { mutableStateOf(false) }
    var wonPoints by remember { mutableStateOf<Int?>(null) }

    val sliceColors = remember {
        listOf(
            SuccessGreen,
            CobaltCard,
            GoldSpark,
            Color(0xFF0EA5E9),
            Color(0xFF10B981),
            Color(0xFF6366F1),
            Color(0xFFF59E0B),
            Color(0xFF14B8A6),
        )
    }

    AlertDialog(
        onDismissRequest = { if (!spinning) onDismiss() },
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Daily Bonus Wheel",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = when {
                        wonPoints != null -> "You won +$wonPoints virtual points!"
                        alreadySpunToday -> "You already used today's free spin. Come back tomorrow!"
                        else -> "One free safe spin daily — every slice awards virtual in-app points."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Box(
                    modifier = Modifier
                        .size(224.dp)
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(210.dp)) {
                        val diameter = size.minDimension
                        val radius = diameter / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        rotate(degrees = rotation.value, pivot = center) {
                            slices.forEachIndexed { i, slice ->
                                val startAngle = i * sliceAngle - 90f
                                drawArc(
                                    color = sliceColors[i % sliceColors.size],
                                    startAngle = startAngle,
                                    sweepAngle = sliceAngle,
                                    useCenter = true,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(diameter, diameter),
                                )
                                val textAngleRad = Math.toRadians((startAngle + sliceAngle / 2f).toDouble())
                                val tx = center.x + (radius * 0.63f * cos(textAngleRad)).toFloat()
                                val ty = center.y + (radius * 0.63f * sin(textAngleRad)).toFloat()
                                drawContext.canvas.nativeCanvas.apply {
                                    val paint = android.graphics.Paint().apply {
                                        color = android.graphics.Color.WHITE
                                        textSize = radius * 0.17f
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        isFakeBoldText = true
                                        isAntiAlias = true
                                    }
                                    drawText(slice.label, tx, ty + paint.textSize / 3f, paint)
                                }
                            }
                        }

                        // Outer ring & center hub
                        drawCircle(
                            color = HeroNavy,
                            radius = radius,
                            center = center,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.dp.toPx()),
                        )
                        drawCircle(color = Color.White, radius = radius * 0.18f, center = center)
                        drawCircle(color = HeroNavy, radius = radius * 0.11f, center = center)
                    }

                    // Pointer at top
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(width = 22.dp, height = 20.dp),
                    ) {
                        val path = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width / 2f, size.height)
                            close()
                        }
                        drawPath(path = path, color = HeroNavy)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !spinning && !alreadySpunToday && wonPoints == null,
                onClick = {
                    spinning = true
                    val targetIdx = Random.nextInt(slices.size)
                    // Pointer is at top (-90 deg). Slice i starts at i * sliceAngle - 90 deg.
                    // To bring slice center to top, rotate by 360 - (targetIdx * sliceAngle + sliceAngle/2).
                    val extraTurns = 5 * 360f
                    val landingOffset = 360f - (targetIdx * sliceAngle + sliceAngle / 2f)
                    val targetAngle = extraTurns + landingOffset
                    scope.launch {
                        rotation.animateTo(
                            targetValue = targetAngle,
                            animationSpec = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                        )
                        val prize = slices[targetIdx].points
                        wonPoints = prize
                        spinning = false
                        onClaimPrize(prize)
                    }
                },
                modifier = Modifier.testTag("wheel_spin_now_button"),
            ) {
                Text(
                    text = when {
                        spinning -> "Spinning..."
                        wonPoints != null -> "Claimed!"
                        alreadySpunToday -> "Used Today"
                        else -> "Spin Free"
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !spinning,
                onClick = onDismiss,
            ) {
                Text("Close")
            }
        },
    )
}

package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.SoundEffectsManager
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonCrash
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class WheelSlice(val label: String, val prize: Double, val color: Color)

private val wheelSlices = listOf(
    WheelSlice("5 Br", 5.0, EmeraldPrimary),
    WheelSlice("25 Br", 25.0, InfoBlue),
    WheelSlice("10 Br", 10.0, GoldAccent),
    WheelSlice("100 Br", 100.0, CrimsonCrash),
    WheelSlice("15 Br", 15.0, PurpleAccent),
    WheelSlice("0 Br", 0.0, Color(0xFF283548)),
    WheelSlice("50 Br", 50.0, GoldAccent),
    WheelSlice("20 Br", 20.0, EmeraldPrimary)
)

@Composable
fun LuckySpinDialog(
    lastSpinMillis: Long,
    onClaimPrize: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var wonSlice by remember { mutableStateOf<WheelSlice?>(null) }

    val cooldownMs = 24L * 60L * 60L * 1000L
    val elapsed = System.currentTimeMillis() - lastSpinMillis
    val canSpin = lastSpinMillis == 0L || elapsed >= cooldownMs

    Dialog(onDismissRequest = { if (!spinning) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CardSurface)
                .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Daily Lucky Spin", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("Win up to 100 ETB bonus credit", style = MaterialTheme.typography.bodySmall, color = GoldAccent)
                }
                IconButton(onClick = { if (!spinning) onDismiss() }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextMuted)
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val sweep = 360f / wheelSlices.size

                    rotate(degrees = rotation.value, pivot = center) {
                        wheelSlices.forEachIndexed { index, slice ->
                            val start = index * sweep - 90f
                            drawArc(
                                color = slice.color,
                                startAngle = start,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f)
                            )
                            val midRad = ((start + sweep / 2f) * PI / 180.0)
                            val tx = center.x + (radius * 0.64f * cos(midRad)).toFloat()
                            val ty = center.y + (radius * 0.64f * sin(midRad)).toFloat()
                            drawContext.canvas.nativeCanvas.drawText(
                                slice.label,
                                tx,
                                ty + 10f,
                                android.graphics.Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    textSize = 28f
                                    isFakeBoldText = true
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isAntiAlias = true
                                }
                            )
                        }
                    }

                    // Gold outer ring
                    drawCircle(
                        color = GoldAccent,
                        radius = radius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
                    )
                    // Pointer triangle at top
                    val pointer = Path().apply {
                        moveTo(center.x - 18f, 0f)
                        lineTo(center.x + 18f, 0f)
                        lineTo(center.x, 34f)
                        close()
                    }
                    drawPath(pointer, GoldAccent)
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg)
                        .border(2.dp, GoldAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("FB", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GoldAccent)
                }
            }

            Spacer(Modifier.height(14.dp))

            if (wonSlice != null) {
                Text(
                    text = if (wonSlice!!.prize > 0) "You won ${wonSlice!!.label}!" else "No prize this turn",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (wonSlice!!.prize > 0) EmeraldPrimary else TextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
            } else if (!canSpin) {
                val hoursLeft = ((cooldownMs - elapsed) / (1000L * 60L * 60L)).coerceAtLeast(1L)
                Text(
                    text = "Next free spin available in ~${hoursLeft}h",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(10.dp))
            }

            Button(
                onClick = {
                    if (!spinning && canSpin && wonSlice == null) {
                        spinning = true
                        SoundEffectsManager.playSpinStart()
                        val winningIndex = Random.nextInt(wheelSlices.size)
                        val sweep = 360f / wheelSlices.size
                        val targetSliceAngle = 360f - (winningIndex * sweep + sweep / 2f)
                        val targetTotal = 360f * 5f + targetSliceAngle
                        scope.launch {
                            rotation.snapTo(0f)
                            rotation.animateTo(
                                targetValue = targetTotal,
                                animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing)
                            )
                            val slice = wheelSlices[winningIndex]
                            wonSlice = slice
                            spinning = false
                            if (slice.prize > 0) SoundEffectsManager.playWin() else SoundEffectsManager.playLoss()
                            onClaimPrize(slice.prize)
                        }
                    } else if (wonSlice != null) {
                        onDismiss()
                    }
                },
                enabled = !spinning && (canSpin || wonSlice != null),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (wonSlice != null) EmeraldPrimary else GoldAccent,
                    contentColor = TextOnAccent,
                    disabledContainerColor = CardBorder,
                    disabledContentColor = TextMuted
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("spin_wheel_button")
            ) {
                Text(
                    text = when {
                        spinning -> "Spinning..."
                        wonSlice != null -> "Done"
                        canSpin -> "SPIN NOW (FREE)"
                        else -> "Already Claimed Today"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

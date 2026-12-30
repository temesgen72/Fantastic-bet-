package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectsManager
import com.example.crypto.ProvablyFairEngine
import com.example.data.GameDefinition
import com.example.data.RepoResult
import com.example.ui.components.AnimatedGameBackdrop
import com.example.ui.components.GameHeaderBar
import com.example.ui.components.ProvablyFairChip
import com.example.ui.components.StakeControlPanel
import com.example.ui.components.formatEtb
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

private val redNumbers = setOf(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36)

@Composable
fun RouletteGameScreen(
    game: GameDefinition,
    balanceEtb: Double,
    clientSeed: String,
    placeBet: suspend (Double, String) -> RepoResult<Pair<String, Long>>,
    onSettle: (Double, Double, Double, String, Long) -> Unit,
    onOpenProvablyFair: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val scope = rememberCoroutineScope()
    var stake by remember { mutableDoubleStateOf(10.0) }
    var selectedBet by remember { mutableStateOf("RED") }
    var spinning by remember { mutableStateOf(false) }
    var landedNumber by remember { mutableIntStateOf(-1) }
    var resultText by remember { mutableStateOf("Pick RED, BLACK, EVEN, ODD or GREEN (0)") }
    var activeNonce by remember { mutableLongStateOf(1L) }
    val wheelRotation = remember { Animatable(0f) }

    fun spinWheel() {
        if (spinning) return
        scope.launch {
            when (val res = placeBet(stake, game.title)) {
                is RepoResult.Success -> {
                    val (seed, nonce) = res.data
                    activeNonce = nonce
                    spinning = true
                    SoundEffectsManager.playSpinStart()
                    val number = ProvablyFairEngine.computeRouletteNumber(seed, clientSeed, nonce)
                    val targetDeg = wheelRotation.value + 360f * 5f + (number * (360f / 37f))
                    wheelRotation.animateTo(targetDeg, tween(2200, easing = FastOutSlowInEasing))
                    landedNumber = number
                    val isRed = redNumbers.contains(number)
                    val isBlack = number != 0 && !isRed
                    val mult = when (selectedBet) {
                        "GREEN" -> if (number == 0) 36.0 else 0.0
                        "RED" -> if (isRed) 2.0 else 0.0
                        "BLACK" -> if (isBlack) 2.0 else 0.0
                        "EVEN" -> if (number != 0 && number % 2 == 0) 2.0 else 0.0
                        "ODD" -> if (number % 2 == 1) 2.0 else 0.0
                        else -> 0.0
                    }
                    val payout = stake * mult
                    if (payout > 0) SoundEffectsManager.playWin() else SoundEffectsManager.playLoss()
                    val colorName = if (number == 0) "GREEN" else if (isRed) "RED" else "BLACK"
                    resultText = if (payout > 0) {
                        "Landed $number ($colorName) · WON +${formatEtb(payout)} ETB"
                    } else {
                        "Landed $number ($colorName) · Better luck next spin"
                    }
                    onSettle(stake, mult, payout, seed, nonce)
                    spinning = false
                }
                is RepoResult.Error -> Unit
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        GameHeaderBar(
            title = game.title,
            subtitle = "EUROPEAN 0–36",
            balanceEtb = balanceEtb,
            accentColor = game.accentColor,
            onBack = onBack,
            onOpenProvablyFair = onOpenProvablyFair
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProvablyFairChip(clientSeed, activeNonce, onOpenProvablyFair)
                Text(resultText, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = GoldBright)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            ) {
                AnimatedGameBackdrop(artworkRes = game.artworkRes)
                Canvas(modifier = Modifier.size(230.dp)) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(GoldAccent, radius = radius)
                    val inner = radius - 10f
                    val sweep = 360f / 37f
                    rotate(wheelRotation.value, pivot = center) {
                        for (i in 0..36) {
                            val col = when {
                                i == 0 -> EmeraldPrimary
                                redNumbers.contains(i) -> CrimsonAlert
                                else -> Color(0xFF151C26)
                            }
                            drawArc(
                                color = col,
                                startAngle = i * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(center.x - inner, center.y - inner),
                                size = Size(inner * 2f, inner * 2f)
                            )
                        }
                    }
                    drawCircle(ObsidianDeep, radius = radius * 0.45f, center = center)
                    drawCircle(GoldBright, radius = radius * 0.42f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                }
                Text(
                    text = if (landedNumber >= 0) landedNumber.toString() else "?",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = when {
                        landedNumber == 0 -> EmeraldBright
                        redNumbers.contains(landedNumber) -> CrimsonAlert
                        else -> GoldBright
                    }
                )
            }

            // Bet selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("RED" to CrimsonAlert, "BLACK" to Color(0xFF334155), "GREEN" to EmeraldPrimary, "EVEN" to GoldAccent, "ODD" to Color(0xFF38BDF8)).forEach { (key, col) ->
                    val active = selectedBet == key
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) col else CardSurfaceAlt)
                            .border(1.5.dp, if (active) Color.White else BorderSubtle, RoundedCornerShape(10.dp))
                            .clickable(enabled = !spinning) { selectedBet = key }
                    ) {
                        Text(
                            text = if (key == "GREEN") "0 (36x)" else key,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = if (active && key != "BLACK") ObsidianDeep else TextPrimary
                        )
                    }
                }
            }

            StakeControlPanel(
                stakeEtb = stake,
                balanceEtb = balanceEtb,
                enabled = !spinning,
                primaryLabel = if (spinning) "SPINNING..." else "SPIN WHEEL",
                primaryColor = EmeraldPrimary,
                onPrimaryClick = { spinWheel() },
                onStakeChange = { stake = it }
            )
            Spacer(Modifier.height(2.dp))
        }
    }
}

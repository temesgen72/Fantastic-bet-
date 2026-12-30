package com.example.ui.games

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.exp

@Composable
fun CrashGameScreen(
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
    var isFlying by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }
    var cashedOutAt by remember { mutableDoubleStateOf(0.0) }
    var currentMultiplier by remember { mutableDoubleStateOf(1.0) }
    var crashPoint by remember { mutableDoubleStateOf(0.0) }
    var activeServerSeed by remember { mutableStateOf("") }
    var activeNonce by remember { mutableLongStateOf(0L) }
    var flightJob by remember { mutableStateOf<Job?>(null) }
    val history = remember { mutableStateListOf(1.84, 3.42, 1.12, 6.75, 2.09) }

    fun startFlight() {
        if (isFlying) {
            // Cash out immediately
            flightJob?.cancel()
            isFlying = false
            val mult = currentMultiplier
            cashedOutAt = mult
            val payout = stake * mult
            SoundEffectsManager.playWin()
            onSettle(stake, mult, payout, activeServerSeed, activeNonce)
            history.add(0, crashPoint.coerceAtLeast(mult))
            if (history.size > 10) history.removeAt(history.lastIndex)
            return
        }

        scope.launch {
            when (val res = placeBet(stake, game.title)) {
                is RepoResult.Success -> {
                    activeServerSeed = res.data.first
                    activeNonce = res.data.second
                    crashPoint = ProvablyFairEngine.computeCrashMultiplier(activeServerSeed, clientSeed, activeNonce)
                    isFlying = true
                    crashed = false
                    cashedOutAt = 0.0
                    currentMultiplier = 1.0
                    SoundEffectsManager.playTakeoff()

                    flightJob = launch {
                        val startTime = System.currentTimeMillis()
                        while (true) {
                            delay(35L)
                            val elapsedSec = (System.currentTimeMillis() - startTime) / 1000.0
                            val next = (exp(elapsedSec * 0.28)).coerceAtMost(100.0)
                            if (next >= crashPoint) {
                                currentMultiplier = crashPoint
                                isFlying = false
                                crashed = true
                                SoundEffectsManager.playCrashBoom()
                                onSettle(stake, 0.0, 0.0, activeServerSeed, activeNonce)
                                history.add(0, crashPoint)
                                if (history.size > 10) history.removeAt(history.lastIndex)
                                break
                            } else {
                                currentMultiplier = next
                            }
                        }
                    }
                }
                is RepoResult.Error -> Unit
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        GameHeaderBar(
            title = game.title,
            subtitle = "PROVABLY FAIR CRASH",
            balanceEtb = balanceEtb,
            accentColor = game.accentColor,
            onBack = {
                flightJob?.cancel()
                onBack()
            },
            onOpenProvablyFair = onOpenProvablyFair
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // History multipliers
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(history) { mult ->
                    val high = mult >= 2.0
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (high) EmeraldDark else CrimsonSoft)
                            .border(1.dp, if (high) EmeraldPrimary.copy(alpha = 0.45f) else CrimsonAlert.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.2f", mult)}x",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (high) EmeraldBright else CrimsonAlert
                        )
                    }
                }
            }

            // Flight Canvas Arena
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(ObsidianDeep, if (crashed) CrimsonSoft.copy(alpha = 0.65f) else CardSurface)
                        )
                    )
                    .border(
                        1.dp,
                        when {
                            crashed -> CrimsonAlert
                            cashedOutAt > 0.0 -> EmeraldBright
                            isFlying -> GoldAccent.copy(alpha = 0.65f)
                            else -> BorderSubtle
                        },
                        RoundedCornerShape(22.dp)
                    )
            ) {
                AnimatedGameBackdrop(artworkRes = game.artworkRes)
                Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    val w = size.width
                    val h = size.height
                    // Subtle grid lines
                    for (i in 1..4) {
                        val y = h * i / 5f
                        drawLine(BorderSubtle.copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                        val x = w * i / 5f
                        drawLine(BorderSubtle.copy(alpha = 0.25f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }

                    val progress = ((currentMultiplier - 1.0) / 8.0).coerceIn(0.0, 1.0).toFloat()
                    val endX = (w * (0.08f + progress * 0.84f))
                    val endY = (h * (0.90f - progress * 0.78f))

                    val curve = Path().apply {
                        moveTo(0f, h * 0.92f)
                        quadraticTo(endX * 0.55f, h * 0.88f, endX, endY)
                    }
                    val fill = Path().apply {
                        moveTo(0f, h * 0.92f)
                        quadraticTo(endX * 0.55f, h * 0.88f, endX, endY)
                        lineTo(endX, h * 0.96f)
                        lineTo(0f, h * 0.96f)
                        close()
                    }
                    val curveColor = when {
                        crashed -> CrimsonAlert
                        cashedOutAt > 0.0 -> EmeraldBright
                        else -> game.accentColor
                    }
                    drawPath(fill, brush = Brush.verticalGradient(listOf(curveColor.copy(alpha = 0.38f), Color.Transparent)))
                    drawPath(curve, color = curveColor, style = Stroke(width = 7f, cap = StrokeCap.Round))

                    // Plane/rocket beacon dot
                    drawCircle(curveColor.copy(alpha = 0.3f), radius = 22f, center = Offset(endX, endY))
                    drawCircle(if (crashed) CrimsonAlert else GoldBright, radius = 10f, center = Offset(endX, endY))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = "${String.format(Locale.US, "%.2f", currentMultiplier)}x",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 52.sp,
                        color = when {
                            crashed -> CrimsonAlert
                            cashedOutAt > 0.0 -> EmeraldBright
                            isFlying -> GoldBright
                            else -> Color.White
                        }
                    )
                    val statusLine = when {
                        crashed -> "FLEW AWAY!"
                        cashedOutAt > 0.0 -> "CASHED OUT +${formatEtb(stake * cashedOutAt)} ETB"
                        isFlying -> "TAP CASHOUT TO LOCK ${formatEtb(stake * currentMultiplier)} Br"
                        else -> "READY FOR TAKEOFF"
                    }
                    Text(
                        text = statusLine,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (crashed) CrimsonAlert else if (cashedOutAt > 0.0) EmeraldBright else TextSecondary
                    )
                }

                Box(modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
                    ProvablyFairChip(clientSeed, activeNonce.coerceAtLeast(1L), onOpenProvablyFair)
                }
            }

            StakeControlPanel(
                stakeEtb = stake,
                balanceEtb = balanceEtb,
                enabled = !isFlying,
                primaryLabel = if (isFlying) "CASH OUT ${formatEtb(stake * currentMultiplier)}" else "BET & FLY",
                primaryColor = if (isFlying) GoldAccent else EmeraldPrimary,
                onPrimaryClick = { startFlight() },
                onStakeChange = { stake = it }
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

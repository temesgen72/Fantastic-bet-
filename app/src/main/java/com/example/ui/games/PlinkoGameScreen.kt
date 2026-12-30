package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlinkoGameScreen(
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
    val rows = 8
    val buckets = listOf(10.0, 3.0, 1.5, 0.7, 0.4, 0.7, 1.5, 3.0, 10.0)
    var stake by remember { mutableDoubleStateOf(10.0) }
    var dropping by remember { mutableStateOf(false) }
    var ballRow by remember { mutableIntStateOf(-1) }
    var ballXNorm by remember { mutableFloatStateOf(0.5f) }
    var hitBucket by remember { mutableIntStateOf(-1) }
    var lastText by remember { mutableStateOf("Drop the ball through 8 peg rows") }
    var activeNonce by remember { mutableLongStateOf(1L) }

    fun dropBall() {
        if (dropping) return
        scope.launch {
            when (val res = placeBet(stake, game.title)) {
                is RepoResult.Success -> {
                    val (seed, nonce) = res.data
                    activeNonce = nonce
                    dropping = true
                    hitBucket = -1
                    val path = ProvablyFairEngine.computePlinkoPath(seed, clientSeed, nonce, rows)
                    var rightCount = 0
                    ballRow = 0
                    ballXNorm = 0.5f
                    delay(120L)
                    path.forEachIndexed { idx, goRight ->
                        if (goRight) rightCount++
                        val row = idx + 1
                        ballRow = row
                        val spread = (rightCount - row / 2f) / (rows + 1f)
                        ballXNorm = 0.5f + spread * 0.85f
                        SoundEffectsManager.playPegBounce(row)
                        delay(150L)
                    }
                    hitBucket = rightCount
                    val mult = buckets[hitBucket]
                    val payout = stake * mult
                    if (mult >= 1.5) SoundEffectsManager.playWin() else SoundEffectsManager.playCoin()
                    lastText = "Landed in ${mult}x → +${formatEtb(payout)} ETB"
                    onSettle(stake, mult, payout, seed, nonce)
                    dropping = false
                }
                is RepoResult.Error -> Unit
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        GameHeaderBar(
            title = game.title,
            subtitle = "8-ROW PEG DROP",
            balanceEtb = balanceEtb,
            accentColor = game.accentColor,
            onBack = onBack,
            onOpenProvablyFair = onOpenProvablyFair
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProvablyFairChip(clientSeed, activeNonce, onOpenProvablyFair)
                Text(lastText, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp, color = GoldBright)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            ) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    AnimatedGameBackdrop(artworkRes = game.artworkRes)
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    val w = size.width
                    val h = size.height
                    val topY = h * 0.08f
                    val stepY = (h * 0.84f) / rows
                    val stepX = (w * 0.85f) / rows

                    for (r in 0 until rows) {
                        val pegsInRow = r + 3
                        val rowWidth = (pegsInRow - 1) * stepX
                        val startX = (w - rowWidth) / 2f
                        val y = topY + r * stepY
                        for (p in 0 until pegsInRow) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.72f),
                                radius = 6f,
                                center = Offset(startX + p * stepX, y)
                            )
                        }
                    }

                    if (ballRow >= 0) {
                        val by = (topY - 12f) + ballRow * stepY
                        val bx = w * ballXNorm
                        drawCircle(GoldBright.copy(alpha = 0.35f), radius = 20f, center = Offset(bx, by))
                        drawCircle(GoldAccent, radius = 11f, center = Offset(bx, by))
                    }
                }
                }

                // Multiplier buckets
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    buckets.forEachIndexed { idx, mult ->
                        val active = idx == hitBucket
                        val bg = when {
                            mult >= 10.0 -> CrimsonAlert
                            mult >= 3.0 -> GoldAccent
                            mult >= 1.5 -> EmeraldPrimary
                            else -> SkyInfo.copy(alpha = 0.65f)
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(bg)
                                .border(if (active) 2.dp else 0.dp, if (active) Color.White else Color.Transparent, RoundedCornerShape(6.dp))
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "${mult}x",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                color = ObsidianDeep,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            StakeControlPanel(
                stakeEtb = stake,
                balanceEtb = balanceEtb,
                enabled = !dropping,
                primaryLabel = if (dropping) "DROPPING..." else "DROP BALL",
                primaryColor = GoldAccent,
                onPrimaryClick = { dropBall() },
                onStakeChange = { stake = it }
            )
        }
    }
}

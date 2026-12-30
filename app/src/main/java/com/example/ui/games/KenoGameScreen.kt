package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun KenoGameScreen(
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
    val selectedNumbers = remember { mutableStateListOf(7, 14, 21, 35, 42) }
    val drawnNumbers = remember { mutableStateListOf<Int>() }
    var isDrawing by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("Pick 1–10 numbers & press DRAW") }
    var lastWon by remember { mutableStateOf(false) }
    var activeNonce by remember { mutableLongStateOf(1L) }

    fun multiplierFor(picks: Int, hits: Int): Double = when (hits) {
        0 -> 0.0
        1 -> if (picks <= 2) 1.8 else 0.0
        2 -> if (picks <= 3) 4.0 else 1.2
        3 -> if (picks <= 4) 10.0 else 2.5
        4 -> if (picks <= 5) 25.0 else 5.0
        5 -> if (picks <= 6) 60.0 else 15.0
        6 -> 45.0
        7 -> 120.0
        else -> 250.0
    }

    fun playDraw() {
        if (isDrawing || selectedNumbers.isEmpty()) return
        scope.launch {
            when (val res = placeBet(stake, game.title)) {
                is RepoResult.Success -> {
                    val (seed, nonce) = res.data
                    activeNonce = nonce
                    isDrawing = true
                    drawnNumbers.clear()
                    val fullDraw = ProvablyFairEngine.computeKenoDraw(seed, clientSeed, nonce)
                    for ((i, num) in fullDraw.withIndex()) {
                        drawnNumbers.add(num)
                        SoundEffectsManager.playBallPop(i)
                        delay(45L)
                    }
                    val hits = selectedNumbers.count { drawnNumbers.contains(it) }
                    val mult = multiplierFor(selectedNumbers.size, hits)
                    val payout = stake * mult
                    lastWon = payout > 0.0
                    if (lastWon) SoundEffectsManager.playWin() else SoundEffectsManager.playLoss()
                    resultText = if (payout > 0.0) {
                        "$hits/${selectedNumbers.size} HITS · WON +${formatEtb(payout)} ETB (${mult}x)"
                    } else {
                        "$hits/${selectedNumbers.size} HITS · Try another draw"
                    }
                    onSettle(stake, mult, payout, seed, nonce)
                    isDrawing = false
                }
                is RepoResult.Error -> Unit
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        AnimatedGameBackdrop(artworkRes = game.artworkRes)
        Column(modifier = Modifier.fillMaxSize()) {
        GameHeaderBar(
            title = game.title,
            subtitle = "20/80 INSTANT DRAW",
            balanceEtb = balanceEtb,
            accentColor = game.accentColor,
            onBack = onBack,
            onOpenProvablyFair = onOpenProvablyFair
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProvablyFairChip(clientSeed, activeNonce, onOpenProvablyFair)
                Text(
                    text = "Picked: ${selectedNumbers.size}/10",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = GoldBright
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (lastWon) EmeraldDark else CardSurface)
                    .border(1.dp, if (lastWon) EmeraldBright else BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(vertical = 8.dp, horizontal = 10.dp)
            ) {
                Text(
                    text = resultText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (lastWon) EmeraldBright else TextPrimary
                )
            }

            // 1..80 grid (10 columns)
            LazyVerticalGrid(
                columns = GridCells.Fixed(8),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items((1..80).toList()) { num ->
                    val isPicked = selectedNumbers.contains(num)
                    val isDrawn = drawnNumbers.contains(num)
                    val isHit = isPicked && isDrawn
                    val bg = when {
                        isHit -> GoldAccent
                        isDrawn -> EmeraldPrimary.copy(alpha = 0.7f)
                        isPicked -> EmeraldDark
                        else -> CardSurfaceAlt
                    }
                    val border = when {
                        isHit -> GoldBright
                        isPicked -> EmeraldBright
                        else -> BorderSubtle
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .aspectRatio(1.05f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(7.dp))
                            .clickable(enabled = !isDrawing) {
                                if (isPicked) selectedNumbers.remove(num)
                                else if (selectedNumbers.size < 10) selectedNumbers.add(num)
                            }
                    ) {
                        Text(
                            text = num.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isHit || isDrawn) ObsidianDeep else if (isPicked) EmeraldBright else TextPrimary
                        )
                    }
                }
            }

            StakeControlPanel(
                stakeEtb = stake,
                balanceEtb = balanceEtb,
                enabled = !isDrawing,
                primaryLabel = if (isDrawing) "DRAWING..." else "DRAW 20 BALLS",
                primaryColor = EmeraldPrimary,
                onPrimaryClick = { playDraw() },
                onStakeChange = { stake = it },
                secondaryContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickPillBtn("Auto Pick 5", Modifier.weight(1f)) {
                            if (!isDrawing) {
                                selectedNumbers.clear()
                                selectedNumbers.addAll((1..80).shuffled().take(5).sorted())
                                drawnNumbers.clear()
                            }
                        }
                        QuickPillBtn("Clear Board", Modifier.weight(1f)) {
                            if (!isDrawing) {
                                selectedNumbers.clear()
                                drawnNumbers.clear()
                                resultText = "Select 1–10 numbers"
                                lastWon = false
                            }
                        }
                    }
                }
            )
        }
        }
    }
}

@Composable
private fun QuickPillBtn(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(GoldSoft)
            .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldBright)
    }
}

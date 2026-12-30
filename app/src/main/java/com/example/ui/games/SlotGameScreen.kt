package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SlotSymbol(val label: String, val glyph: String, val color: Color, val tripleMult: Double)

private val slotSymbols = listOf(
    SlotSymbol("COFFEE", "☕", Color(0xFFB45309), 3.0),
    SlotSymbol("SUN", "☀", Color(0xFFF5B82E), 5.0),
    SlotSymbol("SHIELD", "🛡", Color(0xFF16C784), 8.0),
    SlotSymbol("STAR", "★", Color(0xFF38BDF8), 15.0),
    SlotSymbol("GEM", "◆", Color(0xFFA855F7), 25.0),
    SlotSymbol("CROWN", "♛", Color(0xFFFCD34D), 50.0)
)

@Composable
fun SlotGameScreen(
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
    var grid by remember { mutableStateOf(List(9) { it % 6 }) }
    var spinning by remember { mutableStateOf(false) }
    var winningRows by remember { mutableStateOf(emptySet<Int>()) }
    var resultText by remember { mutableStateOf("Match 3 across any horizontal line to win!") }
    var activeNonce by remember { mutableLongStateOf(1L) }

    fun spinReels() {
        if (spinning) return
        scope.launch {
            when (val res = placeBet(stake, game.title)) {
                is RepoResult.Success -> {
                    val (seed, nonce) = res.data
                    activeNonce = nonce
                    spinning = true
                    winningRows = emptySet()
                    val finalGrid = ProvablyFairEngine.computeSlotReels(seed, clientSeed, nonce)
                    repeat(7) { step ->
                        grid = List(9) { (0..5).random() }
                        SoundEffectsManager.playTick(0.85f + step * 0.08f)
                        delay(80L)
                    }
                    grid = finalGrid
                    var totalMult = 0.0
                    val hits = mutableSetOf<Int>()
                    for (row in 0..2) {
                        val a = finalGrid[row * 3]
                        val b = finalGrid[row * 3 + 1]
                        val c = finalGrid[row * 3 + 2]
                        if (a == b && b == c) {
                            totalMult += slotSymbols[a].tripleMult
                            hits.add(row)
                        } else if (a == b || b == c) {
                            totalMult += 0.6
                        }
                    }
                    winningRows = hits
                    val payout = stake * totalMult
                    if (payout > 0) SoundEffectsManager.playWin() else SoundEffectsManager.playLoss()
                    resultText = if (payout > 0) {
                        "WIN +${formatEtb(payout)} ETB (${String.format("%.1f", totalMult)}x)!"
                    } else {
                        "No payline hit · Spin again!"
                    }
                    onSettle(stake, totalMult, payout, seed, nonce)
                    spinning = false
                }
                is RepoResult.Error -> Unit
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        GameHeaderBar(
            title = game.title,
            subtitle = "3×3 LEGENDARY REELS",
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
                Text("MAX 50× LINE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = GoldBright)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (winningRows.isNotEmpty()) EmeraldDark else CardSurface)
                    .border(1.dp, if (winningRows.isNotEmpty()) GoldBright else BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text(resultText, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (winningRows.isNotEmpty()) GoldBright else TextPrimary)
            }

            // 3x3 Reels
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(game.secondaryColor, ObsidianDeep)))
                    .border(2.dp, GoldAccent.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                AnimatedGameBackdrop(artworkRes = game.artworkRes)
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                for (row in 0..2) {
                    val isWinRow = winningRows.contains(row)
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (col in 0..2) {
                            val symbol = slotSymbols[grid[row * 3 + col]]
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.95f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isWinRow) EmeraldDark else CardSurfaceAlt)
                                    .border(
                                        if (isWinRow) 2.dp else 1.dp,
                                        if (isWinRow) GoldBright else symbol.color.copy(alpha = 0.45f),
                                        RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Text(symbol.glyph, fontSize = 36.sp, color = symbol.color)
                                Text(
                                    text = symbol.label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isWinRow) GoldBright else EmeraldBright
                                )
                            }
                        }
                    }
                }
                }
            }

            StakeControlPanel(
                stakeEtb = stake,
                balanceEtb = balanceEtb,
                enabled = !spinning,
                primaryLabel = if (spinning) "SPINNING..." else "SPIN REELS",
                primaryColor = GoldAccent,
                onPrimaryClick = { spinReels() },
                onStakeChange = { stake = it }
            )
        }
    }
}

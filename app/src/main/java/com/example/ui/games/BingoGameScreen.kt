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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun generateBingoCard(): List<Int> {
    val cols = listOf(
        (1..15).shuffled().take(5),
        (16..30).shuffled().take(5),
        (31..45).shuffled().take(5),
        (46..60).shuffled().take(5),
        (61..75).shuffled().take(5)
    )
    return buildList {
        for (r in 0 until 5) {
            for (c in 0 until 5) {
                add(if (r == 2 && c == 2) 0 else cols[c][r])
            }
        }
    }
}

private fun hasBingoLine(marked: Set<Int>): Boolean {
    for (r in 0 until 5) {
        if ((0 until 5).all { c -> marked.contains(r * 5 + c) }) return true
    }
    for (c in 0 until 5) {
        if ((0 until 5).all { r -> marked.contains(r * 5 + c) }) return true
    }
    if ((0 until 5).all { i -> marked.contains(i * 5 + i) }) return true
    if ((0 until 5).all { i -> marked.contains(i * 5 + (4 - i)) }) return true
    return false
}

@Composable
fun BingoGameScreen(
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
    var stake by remember { mutableDoubleStateOf(15.0) }
    var card by remember { mutableStateOf(generateBingoCard()) }
    val calledBalls = remember { mutableStateListOf<Int>() }
    var isCalling by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Tap CALL 35 BALLS to play Live Bingo 1–75") }
    var wonRound by remember { mutableStateOf(false) }
    var activeNonce by remember { mutableLongStateOf(1L) }

    val markedIndices = remember(card, calledBalls.size) {
        buildSet {
            add(12) // FREE center
            card.forEachIndexed { idx, value ->
                if (value > 0 && calledBalls.contains(value)) add(idx)
            }
        }
    }

    fun startBingo() {
        if (isCalling) return
        scope.launch {
            when (val res = placeBet(stake, game.title)) {
                is RepoResult.Success -> {
                    val (seed, nonce) = res.data
                    activeNonce = nonce
                    card = generateBingoCard()
                    calledBalls.clear()
                    wonRound = false
                    isCalling = true
                    val order = ProvablyFairEngine.computeBingoDraw(seed, clientSeed, nonce).take(35)
                    var hitBingoAt = -1
                    for ((idx, ball) in order.withIndex()) {
                        calledBalls.add(ball)
                        SoundEffectsManager.playBallPop(idx)
                        val curMarked = buildSet {
                            add(12)
                            card.forEachIndexed { i, v -> if (v > 0 && calledBalls.contains(v)) add(i) }
                        }
                        if (hitBingoAt == -1 && hasBingoLine(curMarked)) {
                            hitBingoAt = idx + 1
                            break
                        }
                        delay(70L)
                    }
                    val mult = when {
                        hitBingoAt in 1..18 -> 12.0
                        hitBingoAt in 19..26 -> 5.0
                        hitBingoAt in 27..35 -> 2.6
                        else -> 0.0
                    }
                    val payout = stake * mult
                    wonRound = payout > 0.0
                    if (wonRound) SoundEffectsManager.playWin() else SoundEffectsManager.playLoss()
                    statusText = if (wonRound) {
                        "BINGO in $hitBingoAt balls! +${formatEtb(payout)} ETB (${mult}x)"
                    } else {
                        "No line in 35 balls · Try next card!"
                    }
                    onSettle(stake, mult, payout, seed, nonce)
                    isCalling = false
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
            subtitle = "LIVE BINGO 1–75",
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
                Text(
                    text = "Balls: ${calledBalls.size}/35",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = GoldBright
                )
            }

            // Called balls strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
            ) {
                items(calledBalls.reversed()) { ball ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(GoldAccent)
                    ) {
                        Text(ball.toString(), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ObsidianDeep)
                    }
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (wonRound) EmeraldDark else CardSurface)
                    .border(1.dp, if (wonRound) EmeraldBright else BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text(statusText, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (wonRound) EmeraldBright else TextPrimary)
            }

            // B I N G O header + 5x5 card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("B", "I", "N", "G", "O").zip(
                        listOf(CrimsonAlert, GoldBright, EmeraldBright, Color(0xFF38BDF8), Color(0xFFA78BFA))
                    ).forEach { (letter, col) ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(col.copy(alpha = 0.2f))
                                .padding(vertical = 6.dp)
                        ) {
                            Text(letter, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = col)
                        }
                    }
                }
                for (r in 0 until 5) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until 5) {
                            val idx = r * 5 + c
                            val num = card[idx]
                            val marked = markedIndices.contains(idx)
                            val isFree = num == 0
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (marked) EmeraldPrimary else CardSurfaceAlt)
                                    .border(1.dp, if (marked) GoldBright else BorderSubtle, RoundedCornerShape(10.dp))
                            ) {
                                Text(
                                    text = if (isFree) "FREE" else num.toString(),
                                    fontFamily = if (isFree) SpaceGroteskFontFamily else JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isFree) 10.sp else 16.sp,
                                    color = if (marked) ObsidianDeep else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            StakeControlPanel(
                stakeEtb = stake,
                balanceEtb = balanceEtb,
                enabled = !isCalling,
                primaryLabel = if (isCalling) "CALLING..." else "CALL 35 BALLS",
                primaryColor = EmeraldPrimary,
                onPrimaryClick = { startBingo() },
                onStakeChange = { stake = it }
            )
        }
        }
    }
}

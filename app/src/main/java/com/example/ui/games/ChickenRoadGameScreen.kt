package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ChickenRoadGameScreen(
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
    var riskMode by remember { mutableIntStateOf(0) } // 0=Easy, 1=Medium, 2=Hard
    var playing by remember { mutableStateOf(false) }
    var currentLane by remember { mutableIntStateOf(0) } // 0..7
    var safeLanes by remember { mutableIntStateOf(0) }
    var hitTrap by remember { mutableStateOf(false) }
    var activeServerSeed by remember { mutableStateOf("") }
    var activeNonce by remember { mutableLongStateOf(1L) }
    var message by remember { mutableStateOf("Cross safe lanes & cash out anytime!") }

    val laneMultipliers = remember(riskMode) {
        when (riskMode) {
            0 -> listOf(1.2, 1.5, 1.9, 2.5, 3.3, 4.4, 6.0)
            1 -> listOf(1.4, 1.95, 2.8, 4.1, 6.2, 9.5, 15.0)
            else -> listOf(1.65, 2.75, 4.7, 8.2, 14.5, 25.0, 42.0)
        }
    }

    fun startOrCashOut() {
        if (playing) {
            if (currentLane > 0) {
                val mult = laneMultipliers[currentLane - 1]
                val payout = stake * mult
                playing = false
                SoundEffectsManager.playWin()
                message = "Cashed out at lane $currentLane → +${formatEtb(payout)} ETB (${mult}x)"
                onSettle(stake, mult, payout, activeServerSeed, activeNonce)
            }
            return
        }
        scope.launch {
            when (val res = placeBet(stake, game.title)) {
                is RepoResult.Success -> {
                    activeServerSeed = res.data.first
                    activeNonce = res.data.second
                    safeLanes = ProvablyFairEngine.computeSafeLanes(activeServerSeed, clientSeed, activeNonce, riskMode)
                    currentLane = 0
                    hitTrap = false
                    playing = true
                    SoundEffectsManager.playTap()
                    message = "Tap STEP FORWARD to advance to Lane 1!"
                }
                is RepoResult.Error -> Unit
            }
        }
    }

    fun stepForward() {
        if (!playing || currentLane >= 7) return
        val next = currentLane + 1
        if (next <= safeLanes) {
            currentLane = next
            val mult = laneMultipliers[currentLane - 1]
            SoundEffectsManager.playStepSafe(currentLane)
            message = "Safe! Lane $currentLane reached (${mult}x)"
            if (currentLane == 7) {
                val payout = stake * mult
                playing = false
                SoundEffectsManager.playWin()
                message = "CLEARED ALL LANES! +${formatEtb(payout)} ETB (${mult}x)"
                onSettle(stake, mult, payout, activeServerSeed, activeNonce)
            }
        } else {
            currentLane = next
            hitTrap = true
            playing = false
            SoundEffectsManager.playCrashBoom()
            message = "Hit trap on Lane $next! Better luck next run."
            onSettle(stake, 0.0, 0.0, activeServerSeed, activeNonce)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        GameHeaderBar(
            title = game.title,
            subtitle = "STEP MULTIPLIER DASH",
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Easy", "Med", "Hard").forEachIndexed { idx, lbl ->
                        val active = riskMode == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) GoldAccent else CardSurfaceAlt)
                                .clickable(enabled = !playing) { riskMode = idx }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(lbl, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (active) ObsidianDeep else TextSecondary)
                        }
                    }
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hitTrap) CrimsonSoft else if (currentLane > 0 && !playing) EmeraldDark else CardSurface)
                    .border(1.dp, if (hitTrap) CrimsonAlert else BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text(message, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (hitTrap) CrimsonAlert else GoldBright)
            }

            // 7 Lanes stack over animated game backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            ) {
                AnimatedGameBackdrop(artworkRes = game.artworkRes)
                Column(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                laneMultipliers.forEachIndexed { idx, mult ->
                    val laneNum = idx + 1
                    val passed = laneNum < currentLane || (laneNum == currentLane && !hitTrap)
                    val exploded = laneNum == currentLane && hitTrap
                    val isNext = playing && laneNum == currentLane + 1
                    val bg = when {
                        exploded -> CrimsonSoft
                        passed -> EmeraldDark
                        isNext -> CardSurfaceAlt
                        else -> CardSurface
                    }
                    val border = when {
                        exploded -> CrimsonAlert
                        passed -> EmeraldBright
                        isNext -> GoldAccent
                        else -> BorderSubtle
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .border(if (isNext || exploded) 2.dp else 1.dp, border, RoundedCornerShape(12.dp))
                            .clickable(enabled = isNext) { stepForward() }
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LANE $laneNum ${if (isNext) "· TAP TO CROSS" else ""}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (exploded) CrimsonAlert else if (passed) EmeraldBright else if (isNext) GoldBright else TextMuted
                        )
                        Text(
                            text = "${mult}x",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (exploded) CrimsonAlert else if (passed) GoldBright else TextPrimary
                        )
                    }
                }
            }
            }

            if (playing) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldPrimary)
                            .clickable { stepForward() }
                    ) {
                        Text("STEP FORWARD", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = ObsidianDeep)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (currentLane > 0) GoldAccent else CardSurfaceAlt)
                            .clickable(enabled = currentLane > 0) { startOrCashOut() }
                    ) {
                        val cashLabel = if (currentLane > 0) {
                            "CASHOUT ${formatEtb(stake * laneMultipliers[currentLane - 1])}"
                        } else {
                            "CASHOUT"
                        }
                        Text(cashLabel, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = if (currentLane > 0) ObsidianDeep else TextMuted)
                    }
                }
            } else {
                StakeControlPanel(
                    stakeEtb = stake,
                    balanceEtb = balanceEtb,
                    enabled = true,
                    primaryLabel = "START RUN",
                    primaryColor = GoldAccent,
                    onPrimaryClick = { startOrCashOut() },
                    onStakeChange = { stake = it }
                )
            }
        }
    }
}

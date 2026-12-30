package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crypto.ChainAuditResult
import com.example.crypto.CryptoTransactionEngine
import com.example.data.BetRecordEntity
import com.example.data.LedgerEntryEntity
import com.example.i18n.LocalStrings
import com.example.ui.components.formatEtb
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LedgerAuditScreen(
    ledgerEntries: List<LedgerEntryEntity>,
    recentBets: List<BetRecordEntity>,
    auditResult: ChainAuditResult?,
    startOnBetHistory: Boolean,
    onVerifyChain: () -> Unit,
    onSelectReceipt: (LedgerEntryEntity) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    BackHandler { onBack() }
    var showBets by remember(startOnBetHistory) { mutableStateOf(startOnBetHistory) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tabs: Crypto Ledger vs Bet History
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                listOf(false to "${s.hashChainTab} (${ledgerEntries.size})", true to "${s.betHistoryTab} (${recentBets.size})").forEach { (tabBets, title) ->
                    val active = showBets == tabBets
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) EmeraldPrimary else Color.Transparent)
                            .clickable { showBets = tabBets }
                    ) {
                        Text(
                            text = title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (active) TextOnEmerald else TextSecondary
                        )
                    }
                }
            }
        }

        if (!showBets) {
            item {
                val valid = auditResult?.isValid != false
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (valid) EmeraldDark.copy(alpha = 0.75f) else CrimsonSoft)
                        .border(1.dp, if (valid) EmeraldPrimary else CrimsonAlert, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (valid) Icons.Filled.VerifiedUser else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (valid) EmeraldBright else CrimsonAlert,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (valid) s.chainIntegrityVerified else s.integrityViolation,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (valid) EmeraldBright else CrimsonAlert
                            )
                            Text(
                                text = "${auditResult?.verifiedBlocks ?: 0} / ${auditResult?.totalBlocks ?: 0} HMAC-SHA256 blocks valid",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianDeep)
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("KEY PROVIDER", fontFamily = JetBrainsMonoFontFamily, fontSize = 8.5.sp, color = TextMuted)
                            Text(auditResult?.keyProvider ?: "AndroidKeyStore", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = GoldBright)
                            Spacer(Modifier.height(6.dp))
                            Text("LATEST ROOT HASH", fontFamily = JetBrainsMonoFontFamily, fontSize = 8.5.sp, color = TextMuted)
                            Text(
                                text = CryptoTransactionEngine.shortHash(auditResult?.latestRootHash ?: CryptoTransactionEngine.GENESIS_HASH, 14, 12),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = EmeraldBright
                            )
                        }
                    }
                    Button(
                        onClick = onVerifyChain,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextOnEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("run_chain_audit_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.reauditAllBlocks, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(ledgerEntries) { entry ->
                LedgerCompactRow(entry = entry, onClick = { onSelectReceipt(entry) })
            }
        } else {
            if (recentBets.isEmpty()) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardSurface)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                            .padding(32.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Casino, contentDescription = null, tint = TextMuted, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(s.noRoundsYet, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                items(recentBets) { bet ->
                    val won = bet.payoutAmount > 0.0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardSurface)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bet.gameTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = "Stake ${formatEtb(bet.betAmount)} Br · ${"%.2f".format(bet.multiplier)}x · Nonce #${bet.nonce}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                            Text(formatTimestamp(bet.timestamp), fontSize = 9.5.sp, color = TextMuted)
                        }
                        Text(
                            text = if (won) "+${formatEtb(bet.payoutAmount)} Br" else "-${formatEtb(bet.betAmount)} Br",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (won) EmeraldBright else CrimsonAlert
                        )
                    }
                }
            }
        }
    }
}

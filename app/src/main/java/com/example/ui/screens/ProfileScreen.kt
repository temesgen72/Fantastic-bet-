package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crypto.ChainAuditResult
import com.example.data.WalletEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.GradientBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatEtb
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    wallet: WalletEntity?,
    auditResult: ChainAuditResult?,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onOpenBetHistory: () -> Unit,
    onOpenPromotions: () -> Unit,
    onOpenLuckySpin: () -> Unit,
    onOpenLedgerAudit: () -> Unit,
    onOpenProvablyFair: () -> Unit,
    onVerifyChain: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val s = LocalStrings.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            GradientBannerCard(
                colors = listOf(CardSurface, ObsidianDeep),
                borderColor = GoldAccent.copy(alpha = 0.45f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(GoldSoft)
                                .border(2.dp, GoldAccent, CircleShape)
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(wallet?.memberName ?: "TEMESGEN TEREFE", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                text = "ID: ${wallet?.memberId ?: "6445734834"}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                        StatusPill("VIP", GoldBright, GoldSoft)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianDeep)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(s.balanceUpper, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextMuted)
                            Text("${formatEtb(wallet?.balanceEtb ?: 0.0)} ETB", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GoldBright)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(s.cashoutReady, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextMuted)
                            Text("${formatEtb(wallet?.cashoutAvailableEtb ?: 0.0)} ETB", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmeraldBright)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDepositClick,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextOnEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_deposit_button")
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.depositTab, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onWithdrawClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("profile_withdraw_button")
                        ) {
                            Text(s.withdrawTab, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = GoldBright, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Bilingual Language Switcher Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(s.languageSettingTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(s.languageSettingSubtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val active = currentLanguage == lang
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) EmeraldPrimary else ObsidianDeep)
                                .border(1.dp, if (active) EmeraldBright else BorderSubtle, RoundedCornerShape(12.dp))
                                .clickable { onSelectLanguage(lang) }
                                .testTag("profile_lang_${lang.code}")
                        ) {
                            Text(
                                text = "${lang.displayName} (${lang.shortLabel})",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) TextOnEmerald else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Security card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(EmeraldDark.copy(alpha = 0.65f))
                    .border(1.dp, EmeraldPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable(onClick = onVerifyChain)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(s.ledgerSecurityVerified, style = MaterialTheme.typography.titleSmall, color = EmeraldBright)
                        Text(
                            text = "${auditResult?.verifiedBlocks ?: 0}/${auditResult?.totalBlocks ?: 0} blocks · ${auditResult?.keyProvider ?: "AndroidKeyStore"}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = TextSecondary
                        )
                    }
                }
                Text(s.reverifyBtn, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = GoldBright)
            }
        }

        // Menu items
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            ) {
                ProfileMenuRow(s.menuBetHistory, s.menuBetHistorySub, Icons.Filled.History, SkyInfo, onOpenBetHistory)
                ProfileMenuRow(s.menuLedgerAuditor, s.menuLedgerAuditorSub, Icons.Filled.Shield, EmeraldBright, onOpenLedgerAudit)
                ProfileMenuRow(s.menuProvablyFair, s.menuProvablyFairSub, Icons.Filled.VerifiedUser, EmeraldPrimary, onOpenProvablyFair)
                ProfileMenuRow(s.menuPromos, s.menuPromosSub, Icons.Filled.CardGiftcard, GoldBright, onOpenPromotions)
                ProfileMenuRow(s.menuLuckySpin, s.menuLuckySpinSub, Icons.Filled.AutoAwesome, Color(0xFFA78BFA), onOpenLuckySpin)
                ProfileMenuRow(s.menuSupport, s.menuSupportSub, Icons.Filled.SupportAgent, GoldAccent, onOpenSupport)
                ProfileMenuRow(s.menuTerms, s.menuTermsSub, Icons.Filled.Description, TextSecondary, onOpenTerms)
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f))
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}

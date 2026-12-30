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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.WalletEntity
import com.example.i18n.LocalStrings
import com.example.ui.components.GradientBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatEtb
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PromotionsScreen(
    wallet: WalletEntity?,
    onClaimCashback: () -> Unit,
    onDepositNow: () -> Unit,
    onOpenLuckySpin: () -> Unit,
    onRedeemPromo: (String, () -> Unit) -> Unit,
    onOpenInvite: () -> Unit
) {
    val s = LocalStrings.current
    var promoInput by remember { mutableStateOf("") }
    val dailyLoss = wallet?.dailyLossEtb ?: 0.0
    val cashbackReady = dailyLoss >= 100.0
    val cashbackProgress = (dailyLoss / 100.0).coerceIn(0.0, 1.0).toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(s.promosTitle, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text(s.promosSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // +50% First Deposit Bonus
        item {
            GradientBannerCard(
                colors = listOf(GoldSoft, CardSurface),
                borderColor = GoldAccent.copy(alpha = 0.55f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (wallet?.firstDepositCompleted == true) s.claimed else s.activeOffer,
                            color = if (wallet?.firstDepositCompleted == true) EmeraldBright else GoldBright,
                            bgColor = if (wallet?.firstDepositCompleted == true) EmeraldDark else GoldDark
                        )
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                    }
                    Text(s.firstDepositTitle, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                    Text(
                        text = s.firstDepositBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Button(
                        onClick = onDepositNow,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianDeep),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("promo_deposit_button")
                    ) {
                        Text(s.depositUnlock50, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Daily 10% Cashback
        item {
            GradientBannerCard(
                colors = listOf(EmeraldDark.copy(alpha = 0.85f), CardSurface),
                borderColor = EmeraldPrimary.copy(alpha = 0.45f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Savings, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.dailyCashbackTitle, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        StatusPill(
                            text = if (cashbackReady) s.ready else s.tracking,
                            color = EmeraldBright,
                            bgColor = EmeraldDark
                        )
                    }
                    Text(
                        text = "${s.netWagerLossPrefix} ${formatEtb(dailyLoss)} / 100.00",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    LinearProgressIndicator(
                        progress = { cashbackProgress },
                        color = EmeraldBright,
                        trackColor = ObsidianDeep,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Button(
                        onClick = onClaimCashback,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (cashbackReady) EmeraldPrimary else CardSurfaceAlt,
                            contentColor = if (cashbackReady) TextOnEmerald else TextSecondary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("claim_cashback_button")
                    ) {
                        Text(
                            text = if (cashbackReady) "${s.ready}: ${formatEtb(dailyLoss * 0.10)} Br" else s.claimCashbackCheck,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Interactive Lucky Spin Wheel card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF281948), CardSurface))
                    )
                    .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenLuckySpin)
                    .padding(16.dp)
                    .testTag("promo_lucky_spin_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.luckySpinTitle, style = MaterialTheme.typography.titleLarge, color = GoldBright)
                    Spacer(Modifier.height(2.dp))
                    Text(s.luckySpinSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldAccent)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ObsidianDeep, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.spinBtn, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, color = ObsidianDeep, fontSize = 12.sp)
                    }
                }
            }
        }

        // Promo Code Voucher redemption
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.redeemPromoTitle, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                OutlinedTextField(
                    value = promoInput,
                    onValueChange = { promoInput = it.uppercase() },
                    label = { Text(s.voucherCodeLabel) },
                    placeholder = { Text("FANTASTIC20") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("promo_code_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameCatalog.promoCodes.forEach { promo ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CardSurfaceAlt)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                                .clickable { promoInput = promo.code }
                                .testTag("promo_chip_${promo.code.lowercase()}")
                        ) {
                            Text(
                                text = promo.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = EmeraldBright,
                                maxLines = 1
                            )
                        }
                    }
                }
                Button(
                    onClick = { onRedeemPromo(promoInput) { promoInput = "" } },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextOnEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("redeem_promo_button")
                ) {
                    Text(s.redeemVoucherBtn, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Invite Friends Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SkySoft)
                    .border(1.dp, SkyInfo.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenInvite)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.GroupAdd, contentDescription = null, tint = SkyInfo, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(s.inviteEarnTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(s.inviteEarnSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                Text(s.openArrow, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = SkyInfo)
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

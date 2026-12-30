package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WalletEntity
import com.example.i18n.LocalStrings
import com.example.ui.components.GradientBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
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
fun InviteScreen(
    wallet: WalletEntity?,
    onShareRecorded: () -> Unit,
    onMessage: (String) -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val memberId = wallet?.memberId ?: "6445734834"
    val refCode = "FB-$memberId"
    val shareLink = "https://fantasticbet.app/join/$refCode"
    val invited = wallet?.invitedFriends ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GradientBannerCard(
                colors = listOf(EmeraldDark, CardSurface),
                borderColor = EmeraldPrimary.copy(alpha = 0.55f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(GoldSoft)
                        ) {
                            Icon(Icons.Filled.GroupAdd, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(s.inviteHeroTitle, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(s.inviteHeroSubtitle, style = MaterialTheme.typography.bodySmall, color = EmeraldBright)
                        }
                    }
                    Text(
                        text = s.inviteHeroBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        // Stats row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(s.invitedFriends, invited.toString(), SkyInfo, Modifier.weight(1f))
                StatCard(s.currentTier, if (invited >= 10) "GOLD" else if (invited >= 3) "SILVER" else "BRONZE", GoldBright, Modifier.weight(1f))
                StatCard(s.rateLabel, if (invited >= 10) "15%" else if (invited >= 3) "10%" else "5%", EmeraldBright, Modifier.weight(1f))
            }
        }

        // Copyable link card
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
                Text(s.yourReferralLink, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianDeep)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        .clickable {
                            copyToClipboard(context, "Referral Link", shareLink)
                            onMessage("Copied referral link!")
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("copy_referral_link_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(shareLink, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = EmeraldBright, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ContentCopy, contentDescription = s.copyBtn, tint = GoldBright, modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = {
                        onShareRecorded()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Join me on Fantastic Bet! Use code $refCode for a welcome bonus: $shareLink")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Fantastic Bet"))
                        onMessage("Share link logged!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextOnEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_referral_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.shareInviteBtn, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Commission ladder
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.vipCommissionTiers, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                TierRow("Bronze Partner", "0 – 2 invites", "5%", invited in 0..2)
                TierRow("Silver Partner", "3 – 9 invites", "10%", invited in 3..9)
                TierRow("Gold Ambassador", "10+ invites", "15%", invited >= 10)
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        Text(value, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
        Text(label, fontSize = 10.sp, color = TextMuted)
    }
}

@Composable
private fun TierRow(name: String, req: String, rate: String, active: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) GoldSoft else CardSurfaceAlt)
            .border(1.dp, if (active) GoldAccent else BorderSubtle, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(name, style = MaterialTheme.typography.titleSmall, color = if (active) GoldBright else TextPrimary)
            Text(req, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        StatusPill(rate, if (active) GoldBright else EmeraldBright, if (active) ObsidianDeep else EmeraldDark)
    }
}

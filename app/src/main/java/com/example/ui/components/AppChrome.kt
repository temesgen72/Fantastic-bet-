package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MainTab
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavBarBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun CrownShieldLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.92f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.68f)
            lineTo(w * 0.5f, h * 0.96f)
            lineTo(w * 0.16f, h * 0.68f)
            lineTo(w * 0.08f, h * 0.22f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                colors = listOf(EmeraldPrimary, Color(0xFF0A4732)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        val inner = Path().apply {
            moveTo(w * 0.5f, h * 0.13f)
            lineTo(w * 0.83f, h * 0.27f)
            lineTo(w * 0.77f, h * 0.64f)
            lineTo(w * 0.5f, h * 0.86f)
            lineTo(w * 0.23f, h * 0.64f)
            lineTo(w * 0.17f, h * 0.27f)
            close()
        }
        drawPath(path = inner, color = ObsidianDeep)
        val crown = Path().apply {
            moveTo(w * 0.27f, h * 0.61f)
            lineTo(w * 0.24f, h * 0.36f)
            lineTo(w * 0.39f, h * 0.48f)
            lineTo(w * 0.5f, h * 0.28f)
            lineTo(w * 0.61f, h * 0.48f)
            lineTo(w * 0.76f, h * 0.36f)
            lineTo(w * 0.73f, h * 0.61f)
            close()
        }
        drawPath(
            path = crown,
            brush = Brush.verticalGradient(listOf(GoldBright, GoldAccent))
        )
        drawCircle(
            color = GoldBright,
            radius = w * 0.045f,
            center = Offset(w * 0.5f, h * 0.24f)
        )
    }
}

@Composable
fun TopBrandBar(
    balanceEtb: Double,
    balanceHidden: Boolean,
    soundEnabled: Boolean,
    currentLanguage: AppLanguage,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onToggleBalance: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleLanguage: () -> Unit,
    onDepositClick: () -> Unit
) {
    val s = LocalStrings.current
    Surface(
        color = NavBarBg.copy(alpha = 0.96f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("top_bar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_close_screen),
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.width(4.dp))
                    }
                    CrownShieldLogo(modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.brand_wordmark),
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(GoldAccent, GoldBright))
                                    )
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.brand_badge),
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = ObsidianDeep
                                )
                            }
                        }
                        Text(
                            text = s.brandTagline,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 8.sp,
                            color = EmeraldBright,
                            letterSpacing = 0.4.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Language pill + Sound toggle + Balance pill + quick deposit button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CardSurface)
                            .border(1.dp, GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleLanguage)
                            .padding(horizontal = 7.dp)
                            .testTag("language_toggle_button")
                    ) {
                        Text(
                            text = currentLanguage.shortLabel,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = GoldBright,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (soundEnabled) "Mute sound effects" else "Enable sound effects",
                            tint = if (soundEnabled) EmeraldBright else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(CardSurface)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
                            .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                    ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .clickable(onClick = onToggleBalance)
                            .padding(vertical = 4.dp)
                            .testTag("balance_visibility_pill")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (balanceHidden) "••••••" else formatEtb(balanceEtb),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GoldBright
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (balanceHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = stringResource(R.string.cd_toggle_balance),
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = s.balanceLabel,
                            fontSize = 7.5.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(EmeraldBright, EmeraldPrimary))
                            )
                            .clickable(onClick = onDepositClick)
                            .testTag("header_deposit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.nav_deposit),
                            tint = TextOnEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle.copy(alpha = 0.65f))
        }
    }
}

private data class NavTabSpec(
    val tab: MainTab,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val isHero: Boolean = false
)

@Composable
fun FantasticBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val s = LocalStrings.current
    val items = listOf(
        NavTabSpec(MainTab.LOBBY, R.string.nav_lobby, Icons.Filled.Casino, Icons.Outlined.Casino),
        NavTabSpec(MainTab.PROMOTIONS, R.string.nav_promotions, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
        NavTabSpec(MainTab.DEPOSIT, R.string.nav_deposit, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, isHero = true),
        NavTabSpec(MainTab.INVITE, R.string.nav_invite, Icons.Filled.GroupAdd, Icons.Outlined.GroupAdd),
        NavTabSpec(MainTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
    )
    fun tabLabel(tab: MainTab): String = when (tab) {
        MainTab.LOBBY -> s.navLobby
        MainTab.PROMOTIONS -> s.navPromotions
        MainTab.DEPOSIT -> s.navDeposit
        MainTab.INVITE -> s.navInvite
        MainTab.PROFILE -> s.navProfile
    }

    Surface(
        color = NavBarBg,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(thickness = 1.dp, color = BorderSubtle.copy(alpha = 0.8f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { spec ->
                    val selected = currentTab == spec.tab
                    if (spec.isHero) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectTab(spec.tab) }
                                .padding(vertical = 2.dp)
                                .testTag("nav_tab_${spec.tab.name.lowercase(Locale.US)}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .shadow(if (selected) 10.dp else 4.dp, CircleShape, ambientColor = EmeraldPrimary, spotColor = EmeraldPrimary)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) Brush.linearGradient(listOf(GoldBright, GoldAccent))
                                        else Brush.linearGradient(listOf(EmeraldBright, EmeraldPrimary))
                                    )
                            ) {
                                Icon(
                                    imageVector = spec.activeIcon,
                                    contentDescription = stringResource(spec.labelRes),
                                    tint = if (selected) ObsidianDeep else TextOnEmerald,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tabLabel(spec.tab),
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) GoldBright else EmeraldBright,
                                maxLines = 1
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectTab(spec.tab) }
                                .padding(vertical = 6.dp)
                                .testTag("nav_tab_${spec.tab.name.lowercase(Locale.US)}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) EmeraldDark else Color.Transparent)
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (selected) spec.activeIcon else spec.inactiveIcon,
                                    contentDescription = tabLabel(spec.tab),
                                    tint = if (selected) EmeraldBright else TextSecondary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tabLabel(spec.tab),
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) TextPrimary else TextMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

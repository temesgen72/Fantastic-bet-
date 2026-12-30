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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundEffectsManager
import com.example.data.BigWinTickerItem
import com.example.data.DailyTopGame
import com.example.data.GameBadge
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameDefinition
import com.example.data.GameEngineType
import com.example.i18n.LocalStrings
import com.example.ui.components.AnimatedCinemaImage
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LobbyScreen(
    selectedCategory: GameCategory,
    searchQuery: String,
    favoriteIds: List<String>,
    onSelectCategory: (GameCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenGame: (GameDefinition) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenLuckySpin: () -> Unit,
    onOpenPromotions: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDeposit: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val s = LocalStrings.current
    val filteredGames = remember(selectedCategory, searchQuery, favoriteIds) {
        GameCatalog.allGames.filter { game ->
            val matchesCat = when (selectedCategory) {
                GameCategory.LOBBY -> true
                GameCategory.FAVORITES -> favoriteIds.contains(game.id)
                GameCategory.HOT -> game.isHot
                else -> game.category == selectedCategory
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                game.title.contains(q, ignoreCase = true) ||
                game.subtitle.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            HeroArenaBanner(
                onPlayNow = { onOpenGame(GameCatalog.findById("aviator")) },
                onDeposit = onOpenDeposit
            )
        }

        // Quick Actions strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(s.quickSpin, Icons.Filled.AutoAwesome, GoldBright, onOpenLuckySpin, Modifier.weight(1f), "quick_spin")
                QuickActionTile(s.quickPromos, Icons.Filled.CardGiftcard, EmeraldBright, onOpenPromotions, Modifier.weight(1f), "quick_promos")
                QuickActionTile(s.quickInvite, Icons.Filled.GroupAdd, SkyInfo, onOpenInvite, Modifier.weight(1f), "quick_invite")
                QuickActionTile(s.quickHistory, Icons.Filled.History, Color(0xFFA78BFA), onOpenHistory, Modifier.weight(1f), "quick_history")
                QuickActionTile(s.quickSupport, Icons.Filled.SupportAgent, GoldAccent, onOpenSupport, Modifier.weight(1f), "quick_support")
            }
        }

        // Recent Big Wins Ticker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmeraldBright)
                    )
                    Text(
                        text = s.recentBigWins,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = EmeraldBright,
                        letterSpacing = 0.8.sp
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.recentBigWins) { item ->
                        BigWinChip(item = item, onClick = { onOpenGame(GameCatalog.findById(item.gameId)) })
                    }
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(s.searchPlaceholder, color = TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lobby_search_input")
            )
        }

        // Category pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GameCategory.entries) { cat ->
                    val selected = selectedCategory == cat
                    val baseLabel = s.categoryLabel(cat)
                    val label = if (cat == GameCategory.FAVORITES && favoriteIds.isNotEmpty()) {
                        "$baseLabel (${favoriteIds.size})"
                    } else {
                        baseLabel
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(EmeraldBright, EmeraldPrimary))
                                else Brush.horizontalGradient(listOf(CardSurface, CardSurface))
                            )
                            .border(
                                1.dp,
                                if (selected) EmeraldBright else BorderSubtle,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 16.dp)
                            .testTag("category_chip_${cat.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selected) TextOnEmerald else TextSecondary
                        )
                    }
                }
            }
        }

        // Game Grid Header
        item {
            SectionHeader(
                title = "${s.categoryLabel(selectedCategory)} ${s.gamesSuffix}",
                subtitle = "${filteredGames.size} ${s.provablyFairCount}"
            )
        }

        // 2-column rich game cards
        if (filteredGames.isEmpty()) {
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
                        Icon(
                            imageVector = if (selectedCategory == GameCategory.FAVORITES) Icons.Filled.FavoriteBorder else Icons.Filled.Search,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (selectedCategory == GameCategory.FAVORITES) s.emptyFavorites else s.emptySearch,
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            val rows = filteredGames.chunked(2)
            items(rows.size) { rowIdx ->
                val rowGames = rows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowGames.forEachIndexed { colIdx, game ->
                        GamePosterCard(
                            game = game,
                            phaseOffset = ((rowIdx * 2 + colIdx) * 0.19f) % 1f,
                            isFavorite = favoriteIds.contains(game.id),
                            onPlay = {
                                SoundEffectsManager.playTap()
                                onOpenGame(game)
                            },
                            onToggleFav = {
                                SoundEffectsManager.playTap()
                                onToggleFavorite(game.id)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowGames.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Daily Top 3
        item {
            SectionHeader(
                title = s.todaysTopPayouts,
                subtitle = s.verifiedDemoActivity
            )
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameCatalog.dailyTopGames.forEach { top ->
                    DailyTopRow(top) { onOpenGame(GameCatalog.findById(top.gameId)) }
                }
            }
        }

        // Community Channels
        item {
            SectionHeader(title = s.communitySignals, subtitle = s.officialTelegramUpdates)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GameCatalog.communityChannels.forEach { channel ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardSurface)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSupport)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(channel.handle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = SkyInfo, modifier = Modifier.size(14.dp))
                            }
                            Text(channel.subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldDark)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = channel.membersText,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = EmeraldBright
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun HeroArenaBanner(
    onPlayNow: () -> Unit,
    onDeposit: () -> Unit
) {
    val s = LocalStrings.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
    ) {
        AnimatedCinemaImage(
            resId = R.drawable.img_hero_banner,
            contentDescription = stringResource(R.string.cd_hero_banner),
            enableShimmer = true,
            enableParticles = true,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianDeep.copy(alpha = 0.92f),
                            ObsidianDeep.copy(alpha = 0.58f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(GoldSoft.copy(alpha = 0.9f))
                    .border(1.dp, GoldAccent, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = GoldBright, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = s.heroBadge,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    color = GoldBright
                )
            }
            Column {
                Text(
                    text = s.heroTitle,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 27.sp,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = s.heroSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPlayNow,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextOnEmerald),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(40.dp).testTag("hero_play_button")
                    ) {
                        Text(s.heroPlayAviator, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onDeposit,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianDeep),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(40.dp).testTag("hero_deposit_button")
                    ) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.navDeposit, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f))
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 10.sp,
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun BigWinChip(item: BigWinTickerItem, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(item.badgeColor.copy(alpha = 0.22f))
                .border(1.dp, item.badgeColor, CircleShape)
        ) {
            Text(
                text = item.initialLetter,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = item.badgeColor
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(item.gameTitle, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.playerMasked, fontSize = 9.5.sp, fontFamily = JetBrainsMonoFontFamily, color = TextMuted)
                Spacer(Modifier.width(6.dp))
                Text(item.amountText, fontSize = 10.5.sp, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = GoldBright)
            }
        }
    }
}

@Composable
private fun GamePosterCard(
    game: GameDefinition,
    phaseOffset: Float,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (game.engineType) {
        GameEngineType.CRASH -> Icons.Filled.FlightTakeoff
        GameEngineType.KENO -> Icons.Filled.GridView
        GameEngineType.BINGO -> Icons.Filled.Casino
        GameEngineType.PLINKO -> Icons.Filled.TrendingUp
        GameEngineType.ROULETTE -> Icons.Filled.WbSunny
        GameEngineType.SLOTS -> Icons.Filled.AutoAwesome
        GameEngineType.CHICKEN_ROAD -> Icons.Filled.VideogameAsset
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CardSurface)
            .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            .clickable(onClick = onPlay)
            .testTag("game_card_${game.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .background(
                    Brush.linearGradient(
                        listOf(game.secondaryColor, game.accentColor.copy(alpha = 0.5f))
                    )
                )
        ) {
            if (game.artworkRes != null) {
                AnimatedCinemaImage(
                    resId = game.artworkRes,
                    contentDescription = game.title,
                    phaseOffset = phaseOffset,
                    enableShimmer = true,
                    enableParticles = game.badge == GameBadge.LIVE || game.badge == GameBadge.HOT,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianDeep.copy(alpha = 0.58f))
                            )
                        )
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = game.accentColor.copy(alpha = 0.9f),
                    modifier = Modifier
                        .size(46.dp)
                        .align(Alignment.Center)
                )
            }

            if (game.badge != GameBadge.NONE) {
                val badgeBg = when (game.badge) {
                    GameBadge.LIVE -> CrimsonAlert
                    GameBadge.HOT -> GoldAccent
                    GameBadge.NEW -> EmeraldPrimary
                    GameBadge.NONE -> Color.Transparent
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = game.badge.text,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = if (game.badge == GameBadge.LIVE) Color.White else ObsidianDeep
                    )
                }
            }

            IconButton(
                onClick = onToggleFav,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("fav_toggle_${game.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite_game),
                    tint = if (isFavorite) CrimsonAlert else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianDeep.copy(alpha = 0.82f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "MAX ${game.maxMultiplierText}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    color = GoldBright
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = game.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyTopRow(item: DailyTopGame, onClick: () -> Unit) {
    val rankColor = when (item.rank) {
        1 -> GoldBright
        2 -> Color(0xFFCBD5E1)
        else -> Color(0xFFCD7F32)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurfaceAlt)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.18f))
                    .border(1.dp, rankColor, CircleShape)
            ) {
                Text(
                    text = "#${item.rank}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = rankColor
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(item.roundsText, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        Text(
            text = item.payoutText,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = EmeraldBright
        )
    }
}

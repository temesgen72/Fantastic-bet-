package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

object GameCatalog {
    val allGames: List<GameDefinition> = listOf(
        GameDefinition(
            id = "aviator",
            title = "Aviator",
            subtitle = "Crash Game",
            category = GameCategory.CRASH,
            engineType = GameEngineType.CRASH,
            badge = GameBadge.LIVE,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFFF04452),
            secondaryColor = Color(0xFF3E1019),
            maxMultiplierText = "100x",
            artworkRes = R.drawable.img_game_crash
        ),
        GameDefinition(
            id = "chicken_road_2",
            title = "Chicken Road 2",
            subtitle = "Street Dash",
            category = GameCategory.CRASH,
            engineType = GameEngineType.CHICKEN_ROAD,
            badge = GameBadge.HOT,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFFF5B82E),
            secondaryColor = Color(0xFF1F381E),
            maxMultiplierText = "42x",
            artworkRes = R.drawable.img_game_chicken
        ),
        GameDefinition(
            id = "fast_keno",
            title = "Fast Keno",
            subtitle = "Instant Draw",
            category = GameCategory.KENO,
            engineType = GameEngineType.KENO,
            badge = GameBadge.LIVE,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFF16C784),
            secondaryColor = Color(0xFF0A2E22),
            maxMultiplierText = "500x",
            artworkRes = R.drawable.img_game_keno
        ),
        GameDefinition(
            id = "live_bingo",
            title = "Live Bingo",
            subtitle = "1-75 Board",
            category = GameCategory.BINGO,
            engineType = GameEngineType.BINGO,
            badge = GameBadge.LIVE,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFF22E59B),
            secondaryColor = Color(0xFF08291E),
            maxMultiplierText = "Pot",
            artworkRes = R.drawable.img_game_bingo
        ),
        GameDefinition(
            id = "buffalo_gold",
            title = "Buffalo Gold",
            subtitle = "Canyon Slot",
            category = GameCategory.SLOTS,
            engineType = GameEngineType.SLOTS,
            badge = GameBadge.NEW,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFFE07A2E),
            secondaryColor = Color(0xFF3A1E0C),
            maxMultiplierText = "50x",
            artworkRes = R.drawable.img_game_slots
        ),
        GameDefinition(
            id = "jet_x",
            title = "Jet-X",
            subtitle = "Supersonic Crash",
            category = GameCategory.CRASH,
            engineType = GameEngineType.CRASH,
            badge = GameBadge.LIVE,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFF1E1B08),
            maxMultiplierText = "100x",
            artworkRes = R.drawable.img_game_crash
        ),
        GameDefinition(
            id = "gates_of_abyssinia",
            title = "Gates of Abyssinia",
            subtitle = "Ethiopian Legend",
            category = GameCategory.SLOTS,
            engineType = GameEngineType.SLOTS,
            badge = GameBadge.NEW,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFFF5B82E),
            secondaryColor = Color(0xFF2D1E0A),
            maxMultiplierText = "100x",
            artworkRes = R.drawable.img_game_slots
        ),
        GameDefinition(
            id = "plinko",
            title = "Plinko",
            subtitle = "Peg Drop",
            category = GameCategory.HOT,
            engineType = GameEngineType.PLINKO,
            badge = GameBadge.NEW,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFF1D9BF0),
            secondaryColor = Color(0xFF0E2233),
            maxMultiplierText = "29x",
            artworkRes = R.drawable.img_game_plinko
        ),
        GameDefinition(
            id = "roulette",
            title = "Roulette",
            subtitle = "European Wheel",
            category = GameCategory.HOT,
            engineType = GameEngineType.ROULETTE,
            badge = GameBadge.LIVE,
            isHot = true,
            isPopular = true,
            accentColor = Color(0xFF16C784),
            secondaryColor = Color(0xFF0D281D),
            maxMultiplierText = "36x",
            artworkRes = R.drawable.img_game_roulette
        ),
        GameDefinition(
            id = "slot_777",
            title = "777 Slot",
            subtitle = "Multi Hot 777",
            category = GameCategory.SLOTS,
            engineType = GameEngineType.SLOTS,
            badge = GameBadge.LIVE,
            isHot = true,
            isPopular = false,
            accentColor = Color(0xFF22C55E),
            secondaryColor = Color(0xFF0B2E17),
            maxMultiplierText = "77x",
            artworkRes = R.drawable.img_game_slots
        ),
        GameDefinition(
            id = "enkutatash",
            title = "Enkutatash",
            subtitle = "Ethiopian Slot",
            category = GameCategory.SLOTS,
            engineType = GameEngineType.SLOTS,
            badge = GameBadge.NEW,
            isHot = false,
            isPopular = true,
            accentColor = Color(0xFFF5B82E),
            secondaryColor = Color(0xFF233010),
            maxMultiplierText = "50x",
            artworkRes = R.drawable.img_game_slots
        ),
        GameDefinition(
            id = "weyala",
            title = "Weyala",
            subtitle = "Ethiopian Arcade",
            category = GameCategory.CRASH,
            engineType = GameEngineType.CHICKEN_ROAD,
            badge = GameBadge.NEW,
            isHot = false,
            isPopular = true,
            accentColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF0F2B40),
            maxMultiplierText = "42x",
            artworkRes = R.drawable.img_game_chicken
        ),
        GameDefinition(
            id = "rocket",
            title = "Rocket",
            subtitle = "Crash Game",
            category = GameCategory.CRASH,
            engineType = GameEngineType.CRASH,
            badge = GameBadge.LIVE,
            isHot = true,
            isPopular = false,
            accentColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF24103B),
            maxMultiplierText = "100x",
            artworkRes = R.drawable.img_game_crash
        ),
        GameDefinition(
            id = "classic_keno",
            title = "Classic Keno",
            subtitle = "20/80 Draw",
            category = GameCategory.KENO,
            engineType = GameEngineType.KENO,
            badge = GameBadge.NEW,
            isHot = false,
            isPopular = false,
            accentColor = Color(0xFF14B8A6),
            secondaryColor = Color(0xFF0C2A29),
            maxMultiplierText = "500x",
            artworkRes = R.drawable.img_game_keno
        ),
        GameDefinition(
            id = "rabbit_road",
            title = "Rabbit Road",
            subtitle = "Step Crash",
            category = GameCategory.CRASH,
            engineType = GameEngineType.CHICKEN_ROAD,
            badge = GameBadge.HOT,
            isHot = true,
            isPopular = false,
            accentColor = Color(0xFFFB7185),
            secondaryColor = Color(0xFF3A1118),
            maxMultiplierText = "42x",
            artworkRes = R.drawable.img_game_chicken
        ),
        GameDefinition(
            id = "mega_block",
            title = "Mega Block",
            subtitle = "Tower Crash",
            category = GameCategory.CRASH,
            engineType = GameEngineType.PLINKO,
            badge = GameBadge.NEW,
            isHot = false,
            isPopular = false,
            accentColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF2C220B),
            maxMultiplierText = "29x",
            artworkRes = R.drawable.img_game_plinko
        ),
        GameDefinition(
            id = "instant_999x",
            title = "999x",
            subtitle = "Instant Crash",
            category = GameCategory.CRASH,
            engineType = GameEngineType.CRASH,
            badge = GameBadge.HOT,
            isHot = true,
            isPopular = false,
            accentColor = Color(0xFF3B82F6),
            secondaryColor = Color(0xFF102046),
            maxMultiplierText = "100x",
            artworkRes = R.drawable.img_game_crash
        ),
        GameDefinition(
            id = "habesha_fortune",
            title = "Habesha Fortune 5",
            subtitle = "5x Multiplier",
            category = GameCategory.SLOTS,
            engineType = GameEngineType.SLOTS,
            badge = GameBadge.NEW,
            isHot = false,
            isPopular = false,
            accentColor = Color(0xFF16C784),
            secondaryColor = Color(0xFF162C1A),
            maxMultiplierText = "55x",
            artworkRes = R.drawable.img_game_slots
        )
    )

    val recentBigWins: List<BigWinTickerItem> = listOf(
        BigWinTickerItem("aviator", "Aviator", "ab***", "A", Color(0xFFF5B82E), "Br 4.8k", GameEngineType.CRASH),
        BigWinTickerItem("fast_keno", "Fast Keno", "da***", "D", Color(0xFF16C784), "Br 3.6k", GameEngineType.KENO),
        BigWinTickerItem("chicken_road_2", "Chicken Road 2", "me***", "M", Color(0xFF1D9BF0), "Br 2.5k", GameEngineType.CHICKEN_ROAD),
        BigWinTickerItem("gates_of_abyssinia", "Gates of Abyssinia", "ye***", "Y", Color(0xFFF04452), "Br 2.0k", GameEngineType.SLOTS),
        BigWinTickerItem("live_bingo", "Live Bingo", "se***", "S", Color(0xFF8B5CF6), "Br 1.9k", GameEngineType.BINGO)
    )

    val dailyTopGames: List<DailyTopGame> = listOf(
        DailyTopGame(1, "fast_keno", "Fast Keno", "97.7k ETB", "25,279 rounds · Today", GameEngineType.KENO),
        DailyTopGame(2, "aviator", "Aviator", "16.2k ETB", "1,339 rounds · Today", GameEngineType.CRASH),
        DailyTopGame(3, "live_bingo", "Live Bingo", "14.8k ETB", "1,177 rounds · Today", GameEngineType.BINGO)
    )

    val promoCodes: List<PromoCodeReward> = listOf(
        PromoCodeReward("FANTASTIC20", 20.0, "Welcome boost +20.00 ETB"),
        PromoCodeReward("ABYSSINIA50", 50.0, "Royal gift +50.00 ETB"),
        PromoCodeReward("WELCOME100", 100.0, "VIP starter credit +100.00 ETB")
    )

    val communityChannels: List<CommunityChannel> = listOf(
        CommunityChannel("@FantasticBetOfficial", "Winners · Cashout Alerts · Promo Drops", "48.2K"),
        CommunityChannel("@FantasticBetBingo", "Live Bingo Calls · Fast Keno Rounds", "21.9K"),
        CommunityChannel("@FantasticBetSupport", "24/7 Cashier & Crypto Verification", "Online")
    )

    fun findById(id: String): GameDefinition = allGames.firstOrNull { it.id == id } ?: allGames.first()
}

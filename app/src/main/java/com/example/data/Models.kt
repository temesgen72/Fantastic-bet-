package com.example.data

import androidx.compose.ui.graphics.Color

enum class MainTab {
    LOBBY,
    PROMOTIONS,
    DEPOSIT,
    INVITE,
    PROFILE
}

enum class PaymentRail(
    val id: String,
    val displayName: String,
    val amharicLabel: String,
    val accountNumber: String,
    val accountHolder: String,
    val badgeColor: Color,
    val instructions: List<String>
) {
    CBE_BIRR(
        id = "CBE_BIRR",
        displayName = "CBE Birr",
        amharicLabel = "ሲቢኢ ብር",
        accountNumber = "0911725751",
        accountHolder = "TEMESGEN TEREFE",
        badgeColor = Color(0xFF8B5CF6),
        instructions = listOf(
            "Dial *847# or open your CBE Birr app.",
            "Choose Send Money → Enter 0911725751.",
            "Confirm receiver name: TEMESGEN TEREFE.",
            "Copy the SMS Transaction Reference below to sign & verify."
        )
    ),
    CBE_BANK(
        id = "CBE_BANK",
        displayName = "CBE Bank",
        amharicLabel = "የኢትዮጵያ ንግድ ባንክ",
        accountNumber = "1000328267113",
        accountHolder = "TEMESGEN TEREFE",
        badgeColor = Color(0xFFF5B82E),
        instructions = listOf(
            "Open CBE Mobile Banking or dial *889#.",
            "Select Transfer to CBE Account → 1000328267113.",
            "Confirm receiver name: TEMESGEN TEREFE.",
            "Enter the FT Reference number to sign the ledger receipt."
        )
    ),
    MPESA(
        id = "MPESA",
        displayName = "M-Pesa",
        amharicLabel = "ኤም-ፔሳ",
        accountNumber = "0717725751",
        accountHolder = "TEMESGEN TEREFE",
        badgeColor = Color(0xFF16C784),
        instructions = listOf(
            "Open the M-Pesa Safaricom app or dial *733#.",
            "Select Send Money → Enter 0717725751.",
            "Verify recipient: TEMESGEN TEREFE.",
            "Paste the M-Pesa receipt code to cryptographically log."
        )
    ),
    TELEBIRR(
        id = "TELEBIRR",
        displayName = "Telebirr",
        amharicLabel = "ቴሌብር",
        accountNumber = "0910845986",
        accountHolder = "SHIMELES DEMISE",
        badgeColor = Color(0xFF00A6E6),
        instructions = listOf(
            "Open the telebirr SuperApp or dial *127#.",
            "Select Send Money → Enter 0910845986.",
            "Confirm receiver name: SHIMELES DEMISE.",
            "Paste the telebirr SMS transaction reference below to sign & verify."
        )
    )
}

enum class TransactionType(val label: String) {
    DEPOSIT("DEPOSIT"),
    WITHDRAWAL("WITHDRAWAL"),
    BONUS("BONUS"),
    WAGER("WAGER"),
    WIN_PAYOUT("PAYOUT"),
    CASHBACK("CASHBACK"),
    REFERRAL("REFERRAL")
}

enum class TransactionStatus(val label: String) {
    VERIFIED("VERIFIED"),
    PENDING_REVIEW("PENDING REVIEW"),
    SETTLED_LOCAL("SIGNED DEMO"),
    REJECTED("REJECTED")
}

enum class GameCategory(val label: String) {
    LOBBY("Lobby"),
    FAVORITES("Favorites"),
    HOT("Hot"),
    KENO("Keno"),
    CRASH("Crash"),
    SLOTS("Slots"),
    BINGO("Bingo")
}

enum class GameEngineType {
    CRASH,
    KENO,
    BINGO,
    PLINKO,
    ROULETTE,
    SLOTS,
    CHICKEN_ROAD
}

enum class GameBadge(val text: String) {
    LIVE("LIVE"),
    HOT("HOT"),
    NEW("NEW"),
    NONE("")
}

data class GameDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GameCategory,
    val engineType: GameEngineType,
    val badge: GameBadge = GameBadge.NONE,
    val isHot: Boolean = false,
    val isPopular: Boolean = false,
    val accentColor: Color,
    val secondaryColor: Color,
    val maxMultiplierText: String = "100x",
    val artworkRes: Int? = null
)

data class BigWinTickerItem(
    val gameId: String,
    val gameTitle: String,
    val playerMasked: String,
    val initialLetter: String,
    val badgeColor: Color,
    val amountText: String,
    val engineType: GameEngineType
)

data class DailyTopGame(
    val rank: Int,
    val gameId: String,
    val title: String,
    val payoutText: String,
    val roundsText: String,
    val engineType: GameEngineType
)

data class PromoCodeReward(
    val code: String,
    val bonusEtb: Double,
    val description: String
)

data class CommunityChannel(
    val handle: String,
    val subtitle: String,
    val membersText: String
)

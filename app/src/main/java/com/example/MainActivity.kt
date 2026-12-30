package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SoundEffectsManager
import com.example.data.GameEngineType
import com.example.data.MainTab
import com.example.i18n.AppLanguage
import com.example.i18n.LanguageManager
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.ui.components.CryptoReceiptSheet
import com.example.ui.components.FantasticBottomNavBar
import com.example.ui.components.LuckySpinDialog
import com.example.ui.components.ProvablyFairDialog
import com.example.ui.components.TopBrandBar
import com.example.ui.games.BingoGameScreen
import com.example.ui.games.ChickenRoadGameScreen
import com.example.ui.games.CrashGameScreen
import com.example.ui.games.KenoGameScreen
import com.example.ui.games.PlinkoGameScreen
import com.example.ui.games.RouletteGameScreen
import com.example.ui.games.SlotGameScreen
import com.example.ui.screens.InviteScreen
import com.example.ui.screens.LedgerAuditScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PromotionsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FantasticBetTheme
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SoundEffectsManager.init(this)
        LanguageManager.init(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FantasticBetTheme {
                FantasticBetApp()
            }
        }
    }
}

@Composable
fun FantasticBetApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val wallet by vm.wallet.collectAsStateWithLifecycle()
    val ledgerEntries by vm.ledgerEntries.collectAsStateWithLifecycle()
    val recentBets by vm.recentBets.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val soundEnabled by SoundEffectsManager.soundEnabled.collectAsStateWithLifecycle()
    val currentLanguage by LanguageManager.language.collectAsStateWithLifecycle()
    val strings = remember(currentLanguage) { stringsFor(currentLanguage) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeGame = uiState.activeGame

    CompositionLocalProvider(LocalStrings provides strings) {
    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CardSurface,
                    contentColor = GoldAccent,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        topBar = {
            if (activeGame == null) {
                TopBrandBar(
                    balanceEtb = wallet?.balanceEtb ?: 15.0,
                    balanceHidden = uiState.balanceHidden,
                    soundEnabled = soundEnabled,
                    showBackButton = uiState.showLedgerAuditScreen || uiState.currentTab != MainTab.LOBBY,
                    onBackClick = {
                        SoundEffectsManager.playTap()
                        if (uiState.showLedgerAuditScreen) vm.closeLedgerAudit()
                        else vm.selectTab(MainTab.LOBBY)
                    },
                    onToggleBalance = {
                        SoundEffectsManager.playTap()
                        vm.toggleBalanceVisibility()
                    },
                    onToggleSound = {
                        val on = SoundEffectsManager.toggleSound(context)
                        vm.emitToast(if (on) strings.soundOnMsg else strings.soundMutedMsg)
                    },
                    currentLanguage = currentLanguage,
                    onToggleLanguage = {
                        SoundEffectsManager.playTap()
                        val next = LanguageManager.toggleLanguage(context)
                        vm.emitToast(stringsFor(next).langSwitchedMsg)
                    },
                    onDepositClick = {
                        SoundEffectsManager.playCoin()
                        vm.selectTab(MainTab.DEPOSIT, withdrawMode = false)
                    }
                )
            }
        },
        bottomBar = {
            if (activeGame == null && !uiState.showLedgerAuditScreen) {
                FantasticBottomNavBar(
                    currentTab = uiState.currentTab,
                    onSelectTab = {
                        SoundEffectsManager.playTap()
                        vm.selectTab(it)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .padding(innerPadding)
        ) {
            when {
                activeGame != null -> {
                    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                        val bal = wallet?.balanceEtb ?: 0.0
                        val cSeed = wallet?.clientSeed ?: "fantastic-bet-eth-01"
                        when (activeGame.engineType) {
                            GameEngineType.CRASH -> CrashGameScreen(
                                game = activeGame,
                                balanceEtb = bal,
                                clientSeed = cSeed,
                                placeBet = { amt, title -> vm.placeBet(amt, title) },
                                onSettle = { amt, mult, pay, sSeed, nonce ->
                                    vm.settleWin(activeGame.id, activeGame.title, amt, mult, pay, sSeed, nonce)
                                },
                                onOpenProvablyFair = { vm.showProvablyFair(true) },
                                onBack = { vm.closeGame() }
                            )
                            GameEngineType.KENO -> KenoGameScreen(
                                game = activeGame,
                                balanceEtb = bal,
                                clientSeed = cSeed,
                                placeBet = { amt, title -> vm.placeBet(amt, title) },
                                onSettle = { amt, mult, pay, sSeed, nonce ->
                                    vm.settleWin(activeGame.id, activeGame.title, amt, mult, pay, sSeed, nonce)
                                },
                                onOpenProvablyFair = { vm.showProvablyFair(true) },
                                onBack = { vm.closeGame() }
                            )
                            GameEngineType.BINGO -> BingoGameScreen(
                                game = activeGame,
                                balanceEtb = bal,
                                clientSeed = cSeed,
                                placeBet = { amt, title -> vm.placeBet(amt, title) },
                                onSettle = { amt, mult, pay, sSeed, nonce ->
                                    vm.settleWin(activeGame.id, activeGame.title, amt, mult, pay, sSeed, nonce)
                                },
                                onOpenProvablyFair = { vm.showProvablyFair(true) },
                                onBack = { vm.closeGame() }
                            )
                            GameEngineType.PLINKO -> PlinkoGameScreen(
                                game = activeGame,
                                balanceEtb = bal,
                                clientSeed = cSeed,
                                placeBet = { amt, title -> vm.placeBet(amt, title) },
                                onSettle = { amt, mult, pay, sSeed, nonce ->
                                    vm.settleWin(activeGame.id, activeGame.title, amt, mult, pay, sSeed, nonce)
                                },
                                onOpenProvablyFair = { vm.showProvablyFair(true) },
                                onBack = { vm.closeGame() }
                            )
                            GameEngineType.ROULETTE -> RouletteGameScreen(
                                game = activeGame,
                                balanceEtb = bal,
                                clientSeed = cSeed,
                                placeBet = { amt, title -> vm.placeBet(amt, title) },
                                onSettle = { amt, mult, pay, sSeed, nonce ->
                                    vm.settleWin(activeGame.id, activeGame.title, amt, mult, pay, sSeed, nonce)
                                },
                                onOpenProvablyFair = { vm.showProvablyFair(true) },
                                onBack = { vm.closeGame() }
                            )
                            GameEngineType.SLOTS -> SlotGameScreen(
                                game = activeGame,
                                balanceEtb = bal,
                                clientSeed = cSeed,
                                placeBet = { amt, title -> vm.placeBet(amt, title) },
                                onSettle = { amt, mult, pay, sSeed, nonce ->
                                    vm.settleWin(activeGame.id, activeGame.title, amt, mult, pay, sSeed, nonce)
                                },
                                onOpenProvablyFair = { vm.showProvablyFair(true) },
                                onBack = { vm.closeGame() }
                            )
                            GameEngineType.CHICKEN_ROAD -> ChickenRoadGameScreen(
                                game = activeGame,
                                balanceEtb = bal,
                                clientSeed = cSeed,
                                placeBet = { amt, title -> vm.placeBet(amt, title) },
                                onSettle = { amt, mult, pay, sSeed, nonce ->
                                    vm.settleWin(activeGame.id, activeGame.title, amt, mult, pay, sSeed, nonce)
                                },
                                onOpenProvablyFair = { vm.showProvablyFair(true) },
                                onBack = { vm.closeGame() }
                            )
                        }
                    }
                }
                uiState.showLedgerAuditScreen -> {
                    LedgerAuditScreen(
                        ledgerEntries = ledgerEntries,
                        recentBets = recentBets,
                        auditResult = uiState.lastAuditResult,
                        startOnBetHistory = uiState.showBetHistoryTabInAudit,
                        onVerifyChain = { vm.verifyChain() },
                        onSelectReceipt = { vm.selectReceipt(it) },
                        onBack = { vm.closeLedgerAudit() }
                    )
                }
                else -> {
                    when (uiState.currentTab) {
                        MainTab.LOBBY -> LobbyScreen(
                            selectedCategory = uiState.selectedCategory,
                            searchQuery = uiState.searchQuery,
                            favoriteIds = favoriteIds,
                            onSelectCategory = { vm.selectCategory(it) },
                            onSearchChange = { vm.updateSearchQuery(it) },
                            onOpenGame = { vm.openGame(it) },
                            onToggleFavorite = { vm.toggleFavorite(it) },
                            onOpenLuckySpin = { vm.showLuckySpin(true) },
                            onOpenPromotions = { vm.selectTab(MainTab.PROMOTIONS) },
                            onOpenInvite = { vm.selectTab(MainTab.INVITE) },
                            onOpenHistory = { vm.openLedgerAudit(betHistoryFirst = true) },
                            onOpenDeposit = { vm.selectTab(MainTab.DEPOSIT, withdrawMode = false) },
                            onOpenSupport = { vm.showSupport(true) }
                        )
                        MainTab.PROMOTIONS -> PromotionsScreen(
                            wallet = wallet,
                            onClaimCashback = { vm.claimCashback() },
                            onDepositNow = { vm.selectTab(MainTab.DEPOSIT, withdrawMode = false) },
                            onOpenLuckySpin = { vm.showLuckySpin(true) },
                            onRedeemPromo = { code, clear -> vm.redeemPromo(code, clear) },
                            onOpenInvite = { vm.selectTab(MainTab.INVITE) }
                        )
                        MainTab.DEPOSIT -> WalletScreen(
                            wallet = wallet,
                            withdrawMode = uiState.walletModeWithdraw,
                            ledgerEntries = ledgerEntries,
                            auditResult = uiState.lastAuditResult,
                            onToggleMode = { vm.setWalletWithdrawMode(it) },
                            onSubmitDeposit = { rail, amount, ref, demo ->
                                vm.submitDeposit(rail, amount, ref, demo)
                            },
                            onSubmitWithdrawal = { rail, holder, account, amount ->
                                vm.submitWithdrawal(rail, holder, account, amount)
                            },
                            onVerifyChain = { vm.verifyChain() },
                            onSelectReceipt = { vm.selectReceipt(it) },
                            onOpenFullLedger = { vm.openLedgerAudit(betHistoryFirst = false) },
                            onCopied = { vm.emitToast(it) }
                        )
                        MainTab.INVITE -> InviteScreen(
                            wallet = wallet,
                            onShareRecorded = { vm.recordReferralShare() },
                            onMessage = { vm.emitToast(it) }
                        )
                        MainTab.PROFILE -> ProfileScreen(
                            wallet = wallet,
                            auditResult = uiState.lastAuditResult,
                            currentLanguage = currentLanguage,
                            onSelectLanguage = { lang: AppLanguage ->
                                SoundEffectsManager.playTap()
                                LanguageManager.setLanguage(context, lang)
                                vm.emitToast(stringsFor(lang).langSwitchedMsg)
                            },
                            onDepositClick = { vm.selectTab(MainTab.DEPOSIT, withdrawMode = false) },
                            onWithdrawClick = { vm.selectTab(MainTab.DEPOSIT, withdrawMode = true) },
                            onOpenBetHistory = { vm.openLedgerAudit(betHistoryFirst = true) },
                            onOpenPromotions = { vm.selectTab(MainTab.PROMOTIONS) },
                            onOpenLuckySpin = { vm.showLuckySpin(true) },
                            onOpenLedgerAudit = { vm.openLedgerAudit(betHistoryFirst = false) },
                            onOpenProvablyFair = { vm.showProvablyFair(true) },
                            onVerifyChain = { vm.verifyChain() },
                            onOpenTerms = { vm.showTerms(true) },
                            onOpenSupport = { vm.showSupport(true) }
                        )
                    }
                }
            }
        }
    }

    // Modals & Sheets
    uiState.selectedReceipt?.let { entry ->
        CryptoReceiptSheet(
            entry = entry,
            onDismiss = { vm.selectReceipt(null) },
            onCopied = { vm.emitToast(it) }
        )
    }

    if (uiState.showLuckySpinDialog) {
        LuckySpinDialog(
            lastSpinMillis = wallet?.lastLuckySpinMillis ?: 0L,
            onClaimPrize = { vm.claimLuckySpin(it) },
            onDismiss = { vm.showLuckySpin(false) }
        )
    }

    if (uiState.showProvablyFairDialog) {
        ProvablyFairDialog(
            serverSeedHash = vm.currentServerSeedHash(),
            clientSeed = wallet?.clientSeed ?: "fantastic-bet-eth-01",
            nonce = wallet?.roundNonce ?: 1L,
            onUpdateClientSeed = { vm.updateClientSeed(it) },
            onRotateServerSeed = { vm.rotateServerSeed() },
            onDismiss = { vm.showProvablyFair(false) }
        )
    }

    if (uiState.showTermsDialog) {
        AlertDialog(
            onDismissRequest = { vm.showTerms(false) },
            containerColor = CardSurface,
            title = { Text(if (currentLanguage == AppLanguage.AM) "ደንቦች እና የደህንነት ፖሊሲ" else "Terms & Security Policy", color = TextPrimary) },
            text = {
                Text(
                    if (currentLanguage == AppLanguage.AM) {
                        "• 18+ የመዝናኛ እና የክሪፕቶ መዝገብ ማሳያ መተግበሪያ።\n" +
                            "• ሁሉም ግብይቶች በAndroidKeyStore HMAC-SHA256 ይፈረማሉ እና በSHA-256 ሰንሰለት ይያያዛሉ።\n" +
                            "• ኦፊሴላዊ የክፍያ ሂሳቦች: ሲቢኢ ብር (0911725751)፣ ሲቢኢ ባንክ (1000328267113)፣ ኤም-ፔሳ (0717725751) — ባለቤት: TEMESGEN TEREFE፤ ቴሌብር (0910845986) — ባለቤት: SHIMELES DEMISE።\n" +
                            "• ቀጥታ የባንክ ክፍያ የሰርቨር ጌትዌይ ይፈልጋል፤ የሙከራ ሁነታ የሙከራ ሂሳብ ብቻ ይጨምራል።"
                    } else {
                        "• 18+ entertainment & cryptographic ledger demonstration app.\n" +
                            "• All transactions are signed locally using AndroidKeyStore HMAC-SHA256 & linked via SHA-256 hash chaining to block replay/tampering.\n" +
                            "• Official payment rails listed: CBE Birr (0911725751), CBE Bank (1000328267113), M-Pesa (0717725751) — Holder: TEMESGEN TEREFE; Telebirr (0910845986) — Holder: SHIMELES DEMISE.\n" +
                            "• External bank settlement requires a verified server-side payment gateway integration; local simulation mode credits demo balance only."
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.showTerms(false) }) {
                    Text(strings.understoodBtn, color = EmeraldPrimary)
                }
            }
        )
    }

    if (uiState.showSupportDialog) {
        AlertDialog(
            onDismissRequest = { vm.showSupport(false) },
            containerColor = CardSurface,
            title = { Text(if (currentLanguage == AppLanguage.AM) "24/7 ድጋፍ እና ገንዘብ ቤት" else "24/7 Support & Cashier Desk", color = TextPrimary) },
            text = {
                Text(
                    if (currentLanguage == AppLanguage.AM) {
                        "ቴሌግራም: @FantasticBetSupport\n" +
                            "ሲቢኢ ብር: 0911725751 (TEMESGEN TEREFE)\n" +
                            "ሲቢኢ ባንክ: 1000328267113 (TEMESGEN TEREFE)\n" +
                            "ኤም-ፔሳ: 0717725751 (TEMESGEN TEREFE)\n" +
                            "ቴሌብር: 0910845986 (SHIMELES DEMISE)\n\n" +
                            "ድጋፍ ሲያነጋግሩ የተፈረመውን የSHA-256 ደረሰኝ መለያዎን ያቆዩ።"
                    } else {
                        "Telegram: @FantasticBetSupport\n" +
                            "CBE Birr: 0911725751 (TEMESGEN TEREFE)\n" +
                            "CBE Bank: 1000328267113 (TEMESGEN TEREFE)\n" +
                            "M-Pesa: 0717725751 (TEMESGEN TEREFE)\n" +
                            "Telebirr: 0910845986 (SHIMELES DEMISE)\n\n" +
                            "Always keep your signed SHA-256 Transaction Receipt ID when contacting verification support."
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.showSupport(false) }) {
                    Text(strings.closeBtn, color = GoldAccent)
                }
            }
        )
    }
    }
}

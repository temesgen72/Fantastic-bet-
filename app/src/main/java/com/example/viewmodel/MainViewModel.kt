package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.crypto.ChainAuditResult
import com.example.crypto.ProvablyFairEngine
import com.example.data.AppDatabase
import com.example.data.BetRecordEntity
import com.example.data.FantasticBetRepository
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameDefinition
import com.example.data.LedgerEntryEntity
import com.example.data.MainTab
import com.example.data.PaymentRail
import com.example.data.RepoResult
import com.example.data.WalletEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val currentTab: MainTab = MainTab.LOBBY,
    val balanceHidden: Boolean = false,
    val selectedCategory: GameCategory = GameCategory.LOBBY,
    val searchQuery: String = "",
    val activeGame: GameDefinition? = null,
    val showLedgerAuditScreen: Boolean = false,
    val showBetHistoryTabInAudit: Boolean = false,
    val showLuckySpinDialog: Boolean = false,
    val showProvablyFairDialog: Boolean = false,
    val showTermsDialog: Boolean = false,
    val showSupportDialog: Boolean = false,
    val selectedReceipt: LedgerEntryEntity? = null,
    val walletModeWithdraw: Boolean = false,
    val lastAuditResult: ChainAuditResult? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FantasticBetRepository(AppDatabase.getInstance(application))

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val wallet: StateFlow<WalletEntity?> = repository.walletFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val ledgerEntries: StateFlow<List<LedgerEntryEntity>> = repository.ledgerFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentBets: StateFlow<List<BetRecordEntity>> = repository.recentBetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<List<String>> = repository.favoriteIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val usedPromoCodes: StateFlow<List<String>> = repository.usedPromoCodesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            verifyChain(silent = true)
        }
    }

    fun selectTab(tab: MainTab, withdrawMode: Boolean = false) {
        _uiState.value = _uiState.value.copy(
            currentTab = tab,
            walletModeWithdraw = if (tab == MainTab.DEPOSIT) withdrawMode else _uiState.value.walletModeWithdraw,
            activeGame = null,
            showLedgerAuditScreen = false
        )
    }

    fun toggleBalanceVisibility() {
        _uiState.value = _uiState.value.copy(balanceHidden = !_uiState.value.balanceHidden)
    }

    fun selectCategory(category: GameCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun openGame(game: GameDefinition) {
        _uiState.value = _uiState.value.copy(activeGame = game)
    }

    fun openGameById(gameId: String) {
        openGame(GameCatalog.findById(gameId))
    }

    fun closeGame() {
        _uiState.value = _uiState.value.copy(activeGame = null)
    }

    fun setWalletWithdrawMode(withdraw: Boolean) {
        _uiState.value = _uiState.value.copy(walletModeWithdraw = withdraw)
    }

    fun openLedgerAudit(betHistoryFirst: Boolean = false) {
        _uiState.value = _uiState.value.copy(
            showLedgerAuditScreen = true,
            showBetHistoryTabInAudit = betHistoryFirst
        )
        verifyChain(silent = true)
    }

    fun closeLedgerAudit() {
        _uiState.value = _uiState.value.copy(showLedgerAuditScreen = false)
    }

    fun showLuckySpin(show: Boolean) {
        _uiState.value = _uiState.value.copy(showLuckySpinDialog = show)
    }

    fun showProvablyFair(show: Boolean) {
        _uiState.value = _uiState.value.copy(showProvablyFairDialog = show)
    }

    fun showTerms(show: Boolean) {
        _uiState.value = _uiState.value.copy(showTermsDialog = show)
    }

    fun showSupport(show: Boolean) {
        _uiState.value = _uiState.value.copy(showSupportDialog = show)
    }

    fun selectReceipt(entry: LedgerEntryEntity?) {
        _uiState.value = _uiState.value.copy(selectedReceipt = entry)
    }

    fun toggleFavorite(gameId: String) {
        viewModelScope.launch {
            val isFav = favoriteIds.value.contains(gameId)
            repository.toggleFavorite(gameId, isFav)
        }
    }

    fun submitDeposit(
        rail: PaymentRail,
        amountEtb: Double,
        referenceCode: String,
        instantDemoCredit: Boolean,
        onSuccess: (LedgerEntryEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            when (val res = repository.submitDeposit(rail, amountEtb, referenceCode, instantDemoCredit)) {
                is RepoResult.Success -> {
                    SoundEffectsManager.playCoin()
                    _toastEvents.tryEmit(res.message)
                    _uiState.value = _uiState.value.copy(selectedReceipt = res.data)
                    verifyChain(silent = true)
                    onSuccess(res.data)
                }
                is RepoResult.Error -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    fun submitWithdrawal(
        rail: PaymentRail,
        holderName: String,
        accountNumber: String,
        amountEtb: Double,
        onSuccess: (LedgerEntryEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            when (val res = repository.submitWithdrawal(rail, holderName, accountNumber, amountEtb)) {
                is RepoResult.Success -> {
                    SoundEffectsManager.playCoin()
                    _toastEvents.tryEmit(res.message)
                    _uiState.value = _uiState.value.copy(selectedReceipt = res.data)
                    verifyChain(silent = true)
                    onSuccess(res.data)
                }
                is RepoResult.Error -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    fun verifyChain(silent: Boolean = false) {
        viewModelScope.launch {
            val result = repository.verifyLedgerChain()
            _uiState.value = _uiState.value.copy(lastAuditResult = result)
            if (!silent) {
                val msg = if (result.isValid) {
                    "Chain verified: ${result.verifiedBlocks}/${result.totalBlocks} HMAC-SHA256 blocks intact."
                } else {
                    "Tamper alert: ${result.tamperedTxIds.size} invalid block(s) detected."
                }
                _toastEvents.tryEmit(msg)
            }
        }
    }

    fun claimCashback() {
        viewModelScope.launch {
            when (val res = repository.claimDailyCashback()) {
                is RepoResult.Success -> {
                    SoundEffectsManager.playWin()
                    _toastEvents.tryEmit(res.message)
                    verifyChain(silent = true)
                }
                is RepoResult.Error -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    fun redeemPromo(code: String, onCleared: () -> Unit = {}) {
        viewModelScope.launch {
            when (val res = repository.redeemPromoCode(code)) {
                is RepoResult.Success -> {
                    SoundEffectsManager.playWin()
                    _toastEvents.tryEmit(res.message)
                    verifyChain(silent = true)
                    onCleared()
                }
                is RepoResult.Error -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    fun claimLuckySpin(prizeEtb: Double) {
        viewModelScope.launch {
            when (val res = repository.claimLuckySpinReward(prizeEtb)) {
                is RepoResult.Success -> {
                    _toastEvents.tryEmit(res.message)
                    verifyChain(silent = true)
                }
                is RepoResult.Error -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    suspend fun placeBet(amountEtb: Double, gameTitle: String): RepoResult<Pair<String, Long>> {
        val result = repository.placeBet(amountEtb, gameTitle)
        if (result is RepoResult.Error) {
            _toastEvents.tryEmit(result.message)
        }
        return result
    }

    fun settleWin(
        gameId: String,
        gameTitle: String,
        betAmount: Double,
        multiplier: Double,
        payoutEtb: Double,
        serverSeed: String,
        nonce: Long
    ) {
        val clientSeed = wallet.value?.clientSeed ?: ProvablyFairEngine.generateClientSeed()
        viewModelScope.launch {
            repository.settleWin(
                gameId = gameId,
                gameTitle = gameTitle,
                betAmount = betAmount,
                multiplier = multiplier,
                payoutEtb = payoutEtb,
                serverSeed = serverSeed,
                clientSeed = clientSeed,
                nonce = nonce
            )
            verifyChain(silent = true)
        }
    }

    fun updateClientSeed(newSeed: String) {
        viewModelScope.launch {
            repository.updateClientSeed(newSeed)
            _toastEvents.tryEmit("Client seed updated.")
        }
    }

    fun rotateServerSeed() {
        viewModelScope.launch {
            when (val res = repository.rotateServerSeed()) {
                is RepoResult.Success -> _toastEvents.tryEmit(res.message)
                is RepoResult.Error -> _toastEvents.tryEmit(res.message)
            }
        }
    }

    fun recordReferralShare() {
        viewModelScope.launch {
            repository.incrementInviteCount()
        }
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun currentServerSeedHash(): String {
        val seed = wallet.value?.serverSeed.orEmpty()
        return if (seed.isEmpty()) "Initializing..." else ProvablyFairEngine.hashSeed(seed)
    }
}

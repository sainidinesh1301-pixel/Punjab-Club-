package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BhedYudhCatalog
import com.example.data.GameItem
import com.example.data.LudoRoute
import com.example.data.LudoSkinItem
import com.example.data.LudoSkinsCatalog
import com.example.data.PunjabPreferencesRepository
import com.example.data.SkinCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class LoginProvider(val label: String) {
    MOBILE("Mobile Number"),
    GMAIL("Gmail"),
    INSTAGRAM("Instagram"),
    SNAPCHAT("Snapchat"),
    FACEBOOK("Facebook")
}

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val isSelf: Boolean
)

data class ClubUiState(
    val isHindi: Boolean = true,
    val isSignedIn: Boolean = false,
    val playerName: String = "",
    val loginMethod: String = "",
    val coins: Int = 1600,
    val diamonds: Int = 207,
    val level: Int = 1,
    val stars: Int = 0,
    val ownedSkinIds: Set<String> = LudoSkinsCatalog.defaultOwnedIds,
    val appliedPawnSkinId: String = "pawn_royal",
    val appliedDiceSkinId: String = "dice_gold",
    val appliedPetSkinId: String = "pet_lion",
    val appliedFrameSkinId: String = "frame_royal",
    val bonusClaimedToday: Boolean = false,
    val activeDialogProvider: LoginProvider? = null,
    val selectedLobbyTab: Int = 0,
    val selectedGameCategory: String = "All",
    val gameSearchQuery: String = "",
    val activeGame: GameItem? = null,
    val lastDiceRoll: Int = 6,
    val rollCount: Int = 0,
    val messages: List<ChatMessage> = emptyList(),
    val ludoRoute: LudoRoute = LudoRoute.CHANNEL,
    val showLudoLord: Boolean = false,
    val selectedSkinCategory: SkinCategory = SkinCategory.PAWNS,
    val showBonusDialog: Boolean = false,
    val showDailyAutoRewardDialog: Boolean = false,
    val feedbackMessage: String? = null,
    val bhedUnlockedIds: Set<String> = BhedYudhCatalog.defaultUnlockedIds,
    val bhedEquippedId: String = "bhed"
)

class PunjabClubViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PunjabPreferencesRepository(application.applicationContext)

    private val activeDialogProvider = MutableStateFlow<LoginProvider?>(null)
    private val selectedLobbyTab = MutableStateFlow(0)
    private val selectedGameCategory = MutableStateFlow("All")
    private val gameSearchQuery = MutableStateFlow("")
    private val activeGame = MutableStateFlow<GameItem?>(null)
    private val diceState = MutableStateFlow(6 to 0)
    private val messages = MutableStateFlow<List<ChatMessage>>(emptyList())

    private val ludoRoute = MutableStateFlow(LudoRoute.CHANNEL)
    private val showLudoLord = MutableStateFlow(false)
    private val selectedSkinCategory = MutableStateFlow(SkinCategory.PAWNS)
    private val showBonusDialog = MutableStateFlow(false)
    private val showDailyAutoRewardDialog = MutableStateFlow(false)
    private val feedbackMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            val granted = repository.claimDailyFreeCoinsOnce(1000)
            if (granted) {
                showDailyAutoRewardDialog.value = true
                feedbackMessage.value = "Aaj ke 1000 Coins mile!"
            }
        }
    }

    private data class LudoNavState(
        val route: LudoRoute,
        val showLudoLord: Boolean,
        val skinCategory: SkinCategory,
        val bonusOpen: Boolean,
        val feedback: String?
    )

    private val ludoNavFlow = combine(
        combine(ludoRoute, showLudoLord) { r, show -> r to show },
        combine(selectedSkinCategory, showBonusDialog, feedbackMessage) { s, b, f -> Triple(s, b, f) }
    ) { first, second ->
        LudoNavState(
            route = first.first,
            showLudoLord = first.second,
            skinCategory = second.first,
            bonusOpen = second.second,
            feedback = second.third
        )
    }

    val uiState: StateFlow<ClubUiState> = combine(
        repository.sessionFlow,
        combine(activeDialogProvider, selectedLobbyTab, activeGame) { d, t, g -> Triple(d, t, g) },
        combine(selectedGameCategory, gameSearchQuery) { c, q -> c to q },
        combine(diceState, messages) { d, m -> d to m },
        ludoNavFlow
    ) { session, nav, filter, social, ludo ->
        ClubUiState(
            isHindi = session.isHindi,
            isSignedIn = session.isSignedIn,
            playerName = session.playerName,
            loginMethod = session.loginMethod,
            coins = session.coins,
            diamonds = session.diamonds,
            level = session.level,
            stars = session.stars,
            ownedSkinIds = session.ownedSkinIds,
            appliedPawnSkinId = session.appliedPawnSkinId,
            appliedDiceSkinId = session.appliedDiceSkinId,
            appliedPetSkinId = session.appliedPetSkinId,
            appliedFrameSkinId = session.appliedFrameSkinId,
            bonusClaimedToday = session.bonusClaimedToday,
            bhedUnlockedIds = session.bhedUnlockedIds,
            bhedEquippedId = session.bhedEquippedId,
            activeDialogProvider = nav.first,
            selectedLobbyTab = nav.second,
            activeGame = nav.third,
            selectedGameCategory = filter.first,
            gameSearchQuery = filter.second,
            lastDiceRoll = social.first.first,
            rollCount = social.first.second,
            messages = social.second,
            ludoRoute = ludo.route,
            showLudoLord = ludo.showLudoLord,
            selectedSkinCategory = ludo.skinCategory,
            showBonusDialog = ludo.bonusOpen,
            feedbackMessage = ludo.feedback
        )
    }.combine(showDailyAutoRewardDialog) { base, showAutoDialog ->
        base.copy(showDailyAutoRewardDialog = showAutoDialog)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ClubUiState()
    )

    fun setLanguage(isHindi: Boolean) {
        viewModelScope.launch { repository.setLanguage(isHindi) }
    }

    fun openLoginDialog(provider: LoginProvider) {
        activeDialogProvider.value = provider
    }

    fun directSignIn(provider: LoginProvider) {
        val isHi = uiState.value.isHindi
        val defaultName = when (provider) {
            LoginProvider.MOBILE -> if (isHi) "मोबाइल दोस्त" else "Mobile Player"
            LoginProvider.GMAIL -> if (isHi) "जीमेल दोस्त" else "Gmail Player"
            LoginProvider.INSTAGRAM -> if (isHi) "इंस्टा स्टार" else "Insta Star"
            LoginProvider.SNAPCHAT -> if (isHi) "स्नैप स्टार" else "Snap Star"
            LoginProvider.FACEBOOK -> "P R Saini"
        }
        val providerLabelHi = when (provider) {
            LoginProvider.MOBILE -> "Mobile Number"
            LoginProvider.GMAIL -> "Gmail"
            LoginProvider.INSTAGRAM -> "Instagram"
            LoginProvider.SNAPCHAT -> "Snapchat"
            LoginProvider.FACEBOOK -> "Facebook"
        }
        activeDialogProvider.value = null
        ludoRoute.value = LudoRoute.CHANNEL
        feedbackMessage.value = if (isHi) {
            "$providerLabelHi से लॉगिन सफल!"
        } else {
            "Signed in with ${provider.label}!"
        }
        viewModelScope.launch { repository.signIn(defaultName, provider.label) }
    }

    fun dismissLoginDialog() {
        activeDialogProvider.value = null
    }

    fun completeSignIn(name: String, provider: LoginProvider) {
        val fallback = if (uiState.value.isHindi) "दोस्त" else "Player"
        val cleanName = name.trim().ifEmpty { fallback }
        activeDialogProvider.value = null
        ludoRoute.value = LudoRoute.CHANNEL
        viewModelScope.launch { repository.signIn(cleanName, provider.label) }
    }

    fun signOut() {
        selectedLobbyTab.value = 0
        activeGame.value = null
        ludoRoute.value = LudoRoute.CHANNEL
        showBonusDialog.value = false
        viewModelScope.launch { repository.signOut() }
    }

    fun selectLobbyTab(index: Int) {
        selectedLobbyTab.value = index
    }

    fun selectGameCategory(category: String) {
        selectedGameCategory.value = category
    }

    fun updateGameSearch(query: String) {
        gameSearchQuery.value = query
    }

    fun openGame(game: GameItem) {
        when {
            game.name.contains("ludo", ignoreCase = true) || game.hindiName.contains("लूडो") -> {
                activeGame.value = null
                showLudoLord.value = true
            }
            game.name.contains("sheep", ignoreCase = true) ||
                game.name.contains("bhed", ignoreCase = true) ||
                game.hindiName.contains("भेड़") -> {
                activeGame.value = null
                ludoRoute.value = LudoRoute.BHED_YUDH_GAME
            }
            else -> activeGame.value = game
        }
    }

    fun openLudoLord() {
        activeGame.value = null
        showLudoLord.value = true
    }

    fun closeLudoLord() {
        showLudoLord.value = false
    }

    fun openBhedYudhShop() {
        activeGame.value = null
        ludoRoute.value = LudoRoute.BHED_YUDH_SHOP
    }

    fun openBhedYudhGame() {
        activeGame.value = null
        ludoRoute.value = LudoRoute.BHED_YUDH_GAME
    }

    fun equipBhedSkin(id: String) {
        val unlocked = uiState.value.bhedUnlockedIds
        if (id !in unlocked) return
        val animal = BhedYudhCatalog.findById(id)
        viewModelScope.launch { repository.equipBhedSkin(id) }
        feedbackMessage.value = "${animal.name} skin laga di!"
    }

    fun drawRandomBhedSkin() {
        val locked = BhedYudhCatalog.allAnimals.filter { it.id !in uiState.value.bhedUnlockedIds }
        if (locked.isEmpty()) {
            feedbackMessage.value = "Sabhi 9 skins khul chuki hain!"
            return
        }
        if (uiState.value.coins < BhedYudhCatalog.DRAW_COST_COINS) {
            feedbackMessage.value = "40 coins chahiye! BONUS se coins lein."
            return
        }
        viewModelScope.launch {
            val unlocked = repository.drawRandomBhedSkin(BhedYudhCatalog.DRAW_COST_COINS)
            if (unlocked != null) {
                feedbackMessage.value = "Unlocked! ${unlocked.name} mil gaya!"
            }
        }
    }

    fun recordBhedYudhWin() {
        viewModelScope.launch {
            repository.recordMatchWin(rewardCoins = BhedYudhCatalog.WIN_REWARD_COINS, addStar = true)
        }
    }

    fun closeGame() {
        activeGame.value = null
    }

    fun rollDice() {
        val nextRoll = Random.nextInt(1, 7)
        val count = diceState.value.second + 1
        diceState.value = nextRoll to count
    }

    fun sendMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val sender = uiState.value.playerName.ifBlank {
            if (uiState.value.isHindi) "आप" else "You"
        }
        val newMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}_${messages.value.size}",
            sender = sender,
            text = clean,
            isSelf = true
        )
        messages.value = messages.value + newMsg
    }

    fun navigateLudo(route: LudoRoute) {
        ludoRoute.value = route
    }

    fun selectSkinCategory(category: SkinCategory) {
        selectedSkinCategory.value = category
    }

    fun handleSkinClick(skin: LudoSkinItem) {
        val owned = uiState.value.ownedSkinIds
        val isHi = uiState.value.isHindi
        viewModelScope.launch {
            if (skin.id in owned) {
                repository.applySkin(skin)
                feedbackMessage.value = if (isHi) "${skin.hindiName} लागू किया गया!" else "${skin.name} applied!"
            } else {
                val ok = repository.purchaseAndApplySkin(skin)
                feedbackMessage.value = if (ok) {
                    if (isHi) "${skin.hindiName} खरीदा और लागू किया!" else "${skin.name} unlocked & applied!"
                } else {
                    if (isHi) "कम कॉइन हैं! ${skin.priceCoins} कॉइन चाहिए।" else "Need ${skin.priceCoins} coins!"
                }
            }
        }
    }

    fun openBonusDialog() {
        showBonusDialog.value = true
    }

    fun dismissBonusDialog() {
        showBonusDialog.value = false
    }

    fun dismissDailyAutoRewardDialog() {
        showDailyAutoRewardDialog.value = false
    }

    fun claimBonusCoins(amount: Int = 1000) {
        viewModelScope.launch {
            val granted = repository.claimDailyFreeCoinsOnce(amount)
            feedbackMessage.value = if (granted) {
                "Aaj ke $amount Coins mile!"
            } else {
                "Aaj ke 1000 Coins pehle hi mil chuke hain! Kal phir milenge."
            }
        }
        showBonusDialog.value = false
    }

    fun buyCoinsWithDiamonds(diamondCost: Int, coinReward: Int) {
        viewModelScope.launch {
            val ok = repository.buyCoinsWithDiamonds(diamondCost, coinReward)
            feedbackMessage.value = if (ok) {
                "Badli safal! -$diamondCost 💎 → +$coinReward Coins"
            } else {
                "Balance kam hai"
            }
        }
    }

    fun buyDiamondsWithCoins(coinCost: Int, diamondReward: Int) {
        viewModelScope.launch {
            val ok = repository.buyDiamondsWithCoins(coinCost, diamondReward)
            feedbackMessage.value = if (ok) {
                "Badli safal! -$coinCost Coins → +$diamondReward 💎"
            } else {
                "Balance kam hai"
            }
        }
    }

    fun syncWalletFromRoom(coins: Int, diamonds: Int) {
        viewModelScope.launch {
            repository.setWalletBalances(coins = coins, diamonds = diamonds)
        }
    }



    fun openChannelHome() {
        selectedLobbyTab.value = 0
        ludoRoute.value = LudoRoute.CHANNEL
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }
}

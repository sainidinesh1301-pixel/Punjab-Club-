package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

private val Context.punjabPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "punjab_club_session"
)

data class ClubSessionState(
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
    val bhedUnlockedIds: Set<String> = BhedYudhCatalog.defaultUnlockedIds,
    val bhedEquippedId: String = "bhed"
)

class PunjabPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_HINDI = booleanPreferencesKey("is_hindi")
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val LOGIN_METHOD = stringPreferencesKey("login_method")
        val COINS = intPreferencesKey("coins")
        val DIAMONDS = intPreferencesKey("diamonds")
        val LEVEL = intPreferencesKey("level")
        val STARS = intPreferencesKey("stars")
        val OWNED_SKINS = stringSetPreferencesKey("owned_skins")
        val APPLIED_PAWN = stringPreferencesKey("applied_pawn_skin")
        val APPLIED_DICE = stringPreferencesKey("applied_dice_skin")
        val APPLIED_PET = stringPreferencesKey("applied_pet_skin")
        val APPLIED_FRAME = stringPreferencesKey("applied_frame_skin")
        val BONUS_CLAIMED = booleanPreferencesKey("bonus_claimed_today")
        val BONUS_CLAIMED_DATE = stringPreferencesKey("bonus_claimed_date")
        val BHED_UNLOCKED = stringSetPreferencesKey("bhed_unlocked_skins")
        val BHED_EQUIPPED = stringPreferencesKey("bhed_equipped_skin")
    }

    private fun todayDateKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    val sessionFlow: Flow<ClubSessionState> = context.punjabPrefsDataStore.data.map { prefs ->
        val claimedToday = prefs[Keys.BONUS_CLAIMED_DATE] == todayDateKey()
        ClubSessionState(
            isHindi = prefs[Keys.IS_HINDI] ?: true,
            isSignedIn = prefs[Keys.IS_SIGNED_IN] ?: false,
            playerName = prefs[Keys.PLAYER_NAME] ?: "",
            loginMethod = prefs[Keys.LOGIN_METHOD] ?: "",
            coins = prefs[Keys.COINS] ?: 1600,
            diamonds = prefs[Keys.DIAMONDS] ?: 207,
            level = prefs[Keys.LEVEL] ?: 1,
            stars = prefs[Keys.STARS] ?: 0,
            ownedSkinIds = prefs[Keys.OWNED_SKINS] ?: LudoSkinsCatalog.defaultOwnedIds,
            appliedPawnSkinId = prefs[Keys.APPLIED_PAWN] ?: "pawn_royal",
            appliedDiceSkinId = prefs[Keys.APPLIED_DICE] ?: "dice_gold",
            appliedPetSkinId = prefs[Keys.APPLIED_PET] ?: "pet_lion",
            appliedFrameSkinId = prefs[Keys.APPLIED_FRAME] ?: "frame_royal",
            bonusClaimedToday = claimedToday,
            bhedUnlockedIds = prefs[Keys.BHED_UNLOCKED] ?: BhedYudhCatalog.defaultUnlockedIds,
            bhedEquippedId = prefs[Keys.BHED_EQUIPPED] ?: "bhed"
        )
    }

    suspend fun setLanguage(isHindi: Boolean) {
        context.punjabPrefsDataStore.edit { prefs ->
            prefs[Keys.IS_HINDI] = isHindi
        }
    }

    suspend fun signIn(playerName: String, method: String) {
        context.punjabPrefsDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = true
            prefs[Keys.PLAYER_NAME] = playerName.trim()
            prefs[Keys.LOGIN_METHOD] = method
            if (prefs[Keys.COINS] == null) prefs[Keys.COINS] = 1600
            if (prefs[Keys.DIAMONDS] == null) prefs[Keys.DIAMONDS] = 207
            if (prefs[Keys.LEVEL] == null) prefs[Keys.LEVEL] = 1
            if (prefs[Keys.STARS] == null) prefs[Keys.STARS] = 0
            if (prefs[Keys.OWNED_SKINS] == null) prefs[Keys.OWNED_SKINS] = LudoSkinsCatalog.defaultOwnedIds
        }
    }

    suspend fun signOut() {
        context.punjabPrefsDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = false
            prefs[Keys.PLAYER_NAME] = ""
            prefs[Keys.LOGIN_METHOD] = ""
        }
    }

    suspend fun addCoins(delta: Int) {
        context.punjabPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 1600
            prefs[Keys.COINS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun setWalletBalances(coins: Int, diamonds: Int) {
        context.punjabPrefsDataStore.edit { prefs ->
            prefs[Keys.COINS] = coins.coerceAtLeast(0)
            prefs[Keys.DIAMONDS] = diamonds.coerceAtLeast(0)
        }
    }

    suspend fun recordMatchWin(rewardCoins: Int, addStar: Boolean = true) {
        context.punjabPrefsDataStore.edit { prefs ->
            val coins = prefs[Keys.COINS] ?: 1600
            val stars = prefs[Keys.STARS] ?: 0
            val level = prefs[Keys.LEVEL] ?: 1
            val nextStars = if (addStar) stars + 1 else stars
            prefs[Keys.COINS] = coins + rewardCoins
            prefs[Keys.STARS] = nextStars
            if (nextStars > 0 && nextStars % 3 == 0) {
                prefs[Keys.LEVEL] = level + 1
            }
        }
    }

    /**
     * Awards daily free coins strictly once per calendar day.
     * Returns true when awarded now, false if already claimed today.
     */
    suspend fun claimDailyFreeCoinsOnce(amount: Int = 1000): Boolean {
        val today = todayDateKey()
        var granted = false
        context.punjabPrefsDataStore.edit { prefs ->
            if (prefs[Keys.BONUS_CLAIMED_DATE] != today) {
                val current = prefs[Keys.COINS] ?: 1600
                prefs[Keys.COINS] = current + amount
                prefs[Keys.BONUS_CLAIMED_DATE] = today
                prefs[Keys.BONUS_CLAIMED] = true
                granted = true
            }
        }
        return granted
    }

    suspend fun buyCoinsWithDiamonds(diamondCost: Int, coinReward: Int): Boolean {
        var success = false
        context.punjabPrefsDataStore.edit { prefs ->
            val currentDiamonds = prefs[Keys.DIAMONDS] ?: 207
            val currentCoins = prefs[Keys.COINS] ?: 1600
            if (diamondCost > 0 && coinReward > 0 && currentDiamonds >= diamondCost) {
                prefs[Keys.DIAMONDS] = currentDiamonds - diamondCost
                prefs[Keys.COINS] = currentCoins + coinReward
                success = true
            }
        }
        return success
    }

    suspend fun buyDiamondsWithCoins(coinCost: Int, diamondReward: Int): Boolean {
        var success = false
        context.punjabPrefsDataStore.edit { prefs ->
            val currentDiamonds = prefs[Keys.DIAMONDS] ?: 207
            val currentCoins = prefs[Keys.COINS] ?: 1600
            if (coinCost > 0 && diamondReward > 0 && currentCoins >= coinCost) {
                prefs[Keys.COINS] = currentCoins - coinCost
                prefs[Keys.DIAMONDS] = currentDiamonds + diamondReward
                success = true
            }
        }
        return success
    }

    suspend fun claimBonus(amount: Int) {
        claimDailyFreeCoinsOnce(amount)
    }

    suspend fun purchaseAndApplySkin(skin: LudoSkinItem): Boolean {
        var success = false
        context.punjabPrefsDataStore.edit { prefs ->
            val owned = (prefs[Keys.OWNED_SKINS] ?: LudoSkinsCatalog.defaultOwnedIds).toMutableSet()
            val coins = prefs[Keys.COINS] ?: 1600
            if (skin.id in owned) {
                applyKey(prefs, skin)
                success = true
            } else if (coins >= skin.priceCoins) {
                prefs[Keys.COINS] = coins - skin.priceCoins
                owned.add(skin.id)
                prefs[Keys.OWNED_SKINS] = owned
                applyKey(prefs, skin)
                success = true
            }
        }
        return success
    }

    suspend fun applySkin(skin: LudoSkinItem) {
        context.punjabPrefsDataStore.edit { prefs ->
            applyKey(prefs, skin)
        }
    }

    private fun applyKey(prefs: androidx.datastore.preferences.core.MutablePreferences, skin: LudoSkinItem) {
        when (skin.category) {
            SkinCategory.PAWNS -> prefs[Keys.APPLIED_PAWN] = skin.id
            SkinCategory.DICES -> prefs[Keys.APPLIED_DICE] = skin.id
            SkinCategory.PET -> prefs[Keys.APPLIED_PET] = skin.id
            SkinCategory.FRAMES -> prefs[Keys.APPLIED_FRAME] = skin.id
        }
    }

    suspend fun equipBhedSkin(id: String) {
        context.punjabPrefsDataStore.edit { prefs ->
            prefs[Keys.BHED_EQUIPPED] = id
        }
    }

    suspend fun drawRandomBhedSkin(costCoins: Int): BhedSkinAnimal? {
        var unlockedAnimal: BhedSkinAnimal? = null
        context.punjabPrefsDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 1600
            val unlocked = (prefs[Keys.BHED_UNLOCKED] ?: BhedYudhCatalog.defaultUnlockedIds).toMutableSet()
            val lockedList = BhedYudhCatalog.allAnimals.filter { it.id !in unlocked }
            if (lockedList.isNotEmpty() && currentCoins >= costCoins) {
                val picked = lockedList.random()
                unlocked.add(picked.id)
                prefs[Keys.COINS] = currentCoins - costCoins
                prefs[Keys.BHED_UNLOCKED] = unlocked
                prefs[Keys.BHED_EQUIPPED] = picked.id
                unlockedAnimal = picked
            }
        }
        return unlockedAnimal
    }
}

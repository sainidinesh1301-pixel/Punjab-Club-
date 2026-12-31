package com.example.ui.screens

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val MAX_SELLERS = 50
const val OWNER_USER_ID = "820590"
private const val DEFAULT_OWNER_VAULT_DIAMONDS = 50000
private const val DEFAULT_SELLER_INITIAL_DIAMONDS = 10000

data class SellerAccount(
    val slot: Int,
    val userId: String,
    val name: String,
    val diamonds: Int,
    val totalSent: Int = 0,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class SellerTransferRecord(
    val id: Long,
    val sellerId: String,
    val recipientId: String,
    val recipientName: String,
    val amount: Int,
    val timestampMs: Long
)

data class OwnerToSellerRecord(
    val id: Long,
    val sellerSlot: Int,
    val sellerId: String,
    val sellerName: String,
    val amount: Int,
    val timestampMs: Long
)

data class SellerStoreState(
    val ownerVaultDiamonds: Int = DEFAULT_OWNER_VAULT_DIAMONDS,
    val totalGivenToSellers: Int = 0,
    val sellers: List<SellerAccount> = emptyList(),
    val ownerToSellerTransfers: List<OwnerToSellerRecord> = emptyList(),
    val transfers: List<SellerTransferRecord> = emptyList(),
    val userDiamondBalances: Map<String, Int> = emptyMap()
)

sealed interface SellerActionResult {
    data class Success(val message: String) : SellerActionResult
    data class Error(val message: String) : SellerActionResult
}

/**
 * Persisted Secret Owner Diamond Vault, Seller Management (1..50), and Transfer Ledger Store.
 * - Only Owner ID can silently create (mint) Diamonds in the private Owner Vault.
 * - Only Owner ID can add/remove Sellers (max 50) and give Diamonds from Vault to Sellers.
 * - Owner has a full private ledger (hisab): which Seller received how many Diamonds and when.
 * - Sellers CANNOT create Diamonds; they can only sell Diamonds from their stock to User IDs.
 */
object SellerStore {
    private const val PREFS_NAME = "punjab_club_seller_store_prefs"
    private const val KEY_SEEDED = "seller_store_seeded_v1"
    private const val KEY_OWNER_VAULT_SEEDED = "owner_vault_seeded_v1"
    private const val KEY_OWNER_VAULT_DIAMONDS = "owner_vault_diamonds"
    private const val KEY_TOTAL_GIVEN_TO_SELLERS = "total_given_to_sellers"
    private const val KEY_SELLERS_JSON = "sellers_json"
    private const val KEY_OWNER_TO_SELLER_JSON = "owner_to_seller_json"
    private const val KEY_TRANSFERS_JSON = "transfers_json"
    private const val KEY_USER_BALANCES_JSON = "user_diamond_balances_json"

    private val _state = MutableStateFlow(SellerStoreState())
    @Volatile
    private var loaded = false

    private fun appContext(context: Context): Context = context.applicationContext ?: context
    private fun prefs(context: Context) = appContext(context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun observe(context: Context): StateFlow<SellerStoreState> {
        ensureLoaded(context)
        return _state.asStateFlow()
    }

    fun isOwnerAccount(context: Context, userId: String, displayName: String): Boolean {
        val cleanId = userId.trim()
        return cleanId == OWNER_USER_ID || EmojiAdminStore.isOwner(context, displayName, cleanId)
    }

    fun isSeller(context: Context, userId: String): Boolean {
        ensureLoaded(context)
        val cleanId = userId.trim()
        return cleanId.isNotEmpty() && _state.value.sellers.any { it.userId == cleanId }
    }

    fun getSeller(context: Context, userId: String): SellerAccount? {
        ensureLoaded(context)
        val cleanId = userId.trim()
        return _state.value.sellers.firstOrNull { it.userId == cleanId }
    }

    fun getUserDiamondBalance(userId: String): Int {
        val cleanId = userId.trim()
        return _state.value.userDiamondBalances[cleanId] ?: 0
    }

    private fun resolveDisplayName(userId: String, customName: String? = null): String {
        val clean = customName?.trim().orEmpty()
        if (clean.isNotEmpty()) return clean
        if (userId == OWNER_USER_ID) return "P R Saini"
        DEFAULT_CLUB_DIRECTORY.firstOrNull { it.userId == userId }?.let { return it.name }
        return "User $userId"
    }

    @Synchronized
    private fun ensureLoaded(context: Context) {
        if (loaded) return
        val p = prefs(context)
        val seeded = p.getBoolean(KEY_SEEDED, false)
        val vaultSeeded = p.getBoolean(KEY_OWNER_VAULT_SEEDED, false)
        val sellersList = mutableListOf<SellerAccount>()
        val ownerTxList = mutableListOf<OwnerToSellerRecord>()
        val transfersList = mutableListOf<SellerTransferRecord>()
        val balancesMap = mutableMapOf<String, Int>()
        var vaultDiamonds = if (vaultSeeded) p.getInt(KEY_OWNER_VAULT_DIAMONDS, 0).coerceAtLeast(0) else DEFAULT_OWNER_VAULT_DIAMONDS
        var totalGiven = p.getInt(KEY_TOTAL_GIVEN_TO_SELLERS, 0).coerceAtLeast(0)

        if (!seeded) {
            sellersList.add(
                SellerAccount(
                    slot = 1,
                    userId = OWNER_USER_ID,
                    name = "P R Saini",
                    diamonds = DEFAULT_SELLER_INITIAL_DIAMONDS,
                    totalSent = 0,
                    createdAtMs = System.currentTimeMillis()
                )
            )
            p.edit()
                .putBoolean(KEY_SEEDED, true)
                .putBoolean(KEY_OWNER_VAULT_SEEDED, true)
                .apply()
            saveInternal(context, vaultDiamonds, totalGiven, sellersList, ownerTxList, transfersList, balancesMap)
        } else {
            runCatching {
                val arr = JSONArray(p.getString(KEY_SELLERS_JSON, "[]") ?: "[]")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    sellersList.add(
                        SellerAccount(
                            slot = o.optInt("slot", i + 1).coerceIn(1, MAX_SELLERS),
                            userId = o.optString("userId"),
                            name = o.optString("name"),
                            diamonds = o.optInt("diamonds", 0).coerceAtLeast(0),
                            totalSent = o.optInt("totalSent", 0).coerceAtLeast(0),
                            createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                        )
                    )
                }
            }
            runCatching {
                val arr = JSONArray(p.getString(KEY_OWNER_TO_SELLER_JSON, "[]") ?: "[]")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    ownerTxList.add(
                        OwnerToSellerRecord(
                            id = o.optLong("id", i.toLong()),
                            sellerSlot = o.optInt("sellerSlot", 0),
                            sellerId = o.optString("sellerId"),
                            sellerName = o.optString("sellerName"),
                            amount = o.optInt("amount", 0),
                            timestampMs = o.optLong("timestampMs", System.currentTimeMillis())
                        )
                    )
                }
            }
            runCatching {
                val arr = JSONArray(p.getString(KEY_TRANSFERS_JSON, "[]") ?: "[]")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    transfersList.add(
                        SellerTransferRecord(
                            id = o.optLong("id", i.toLong()),
                            sellerId = o.optString("sellerId"),
                            recipientId = o.optString("recipientId"),
                            recipientName = o.optString("recipientName"),
                            amount = o.optInt("amount", 0),
                            timestampMs = o.optLong("timestampMs", System.currentTimeMillis())
                        )
                    )
                }
            }
            runCatching {
                val obj = JSONObject(p.getString(KEY_USER_BALANCES_JSON, "{}") ?: "{}")
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    balancesMap[key] = obj.optInt(key, 0).coerceAtLeast(0)
                }
            }
            if (!vaultSeeded) {
                p.edit()
                    .putBoolean(KEY_OWNER_VAULT_SEEDED, true)
                    .putInt(KEY_OWNER_VAULT_DIAMONDS, vaultDiamonds)
                    .apply()
            }
        }

        _state.value = SellerStoreState(
            ownerVaultDiamonds = vaultDiamonds,
            totalGivenToSellers = totalGiven,
            sellers = sellersList.sortedBy { it.slot },
            ownerToSellerTransfers = ownerTxList.sortedByDescending { it.timestampMs },
            transfers = transfersList.sortedByDescending { it.timestampMs },
            userDiamondBalances = balancesMap.toMap()
        )
        loaded = true
    }

    private fun saveInternal(
        context: Context,
        ownerVaultDiamonds: Int,
        totalGivenToSellers: Int,
        sellers: List<SellerAccount>,
        ownerToSellerTransfers: List<OwnerToSellerRecord>,
        transfers: List<SellerTransferRecord>,
        balances: Map<String, Int>
    ) {
        val sellersArr = JSONArray()
        sellers.sortedBy { it.slot }.forEach { s ->
            sellersArr.put(
                JSONObject()
                    .put("slot", s.slot)
                    .put("userId", s.userId)
                    .put("name", s.name)
                    .put("diamonds", s.diamonds)
                    .put("totalSent", s.totalSent)
                    .put("createdAtMs", s.createdAtMs)
            )
        }
        val ownerTxArr = JSONArray()
        ownerToSellerTransfers.take(250).forEach { tx ->
            ownerTxArr.put(
                JSONObject()
                    .put("id", tx.id)
                    .put("sellerSlot", tx.sellerSlot)
                    .put("sellerId", tx.sellerId)
                    .put("sellerName", tx.sellerName)
                    .put("amount", tx.amount)
                    .put("timestampMs", tx.timestampMs)
            )
        }
        val transfersArr = JSONArray()
        transfers.take(250).forEach { t ->
            transfersArr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("sellerId", t.sellerId)
                    .put("recipientId", t.recipientId)
                    .put("recipientName", t.recipientName)
                    .put("amount", t.amount)
                    .put("timestampMs", t.timestampMs)
            )
        }
        val balancesObj = JSONObject()
        balances.forEach { (k, v) ->
            balancesObj.put(k, v)
        }

        prefs(context).edit()
            .putInt(KEY_OWNER_VAULT_DIAMONDS, ownerVaultDiamonds.coerceAtLeast(0))
            .putInt(KEY_TOTAL_GIVEN_TO_SELLERS, totalGivenToSellers.coerceAtLeast(0))
            .putString(KEY_SELLERS_JSON, sellersArr.toString())
            .putString(KEY_OWNER_TO_SELLER_JSON, ownerTxArr.toString())
            .putString(KEY_TRANSFERS_JSON, transfersArr.toString())
            .putString(KEY_USER_BALANCES_JSON, balancesObj.toString())
            .apply()
    }

    /**
     * Secret Owner-only action: silently creates new Diamonds inside the private Owner Vault.
     * No public notification, chat message, or broadcast is ever emitted.
     */
    @Synchronized
    fun mintOwnerDiamonds(
        context: Context,
        isOwner: Boolean,
        amount: Int
    ): SellerActionResult {
        ensureLoaded(context)
        if (!isOwner) return SellerActionResult.Error("Access denied")
        if (amount <= 0) return SellerActionResult.Error("Kam se kam 1 Diamond likhein!")

        val current = _state.value
        val nextVault = (current.ownerVaultDiamonds.toLong() + amount.toLong())
            .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        saveInternal(
            context,
            nextVault,
            current.totalGivenToSellers,
            current.sellers,
            current.ownerToSellerTransfers,
            current.transfers,
            current.userDiamondBalances
        )
        _state.value = current.copy(ownerVaultDiamonds = nextVault)
        return SellerActionResult.Success("+$amount 💎 Vault me jud gaye (Total: $nextVault 💎)")
    }

    @Synchronized
    fun addSellerByOwner(
        context: Context,
        isOwner: Boolean,
        userId: String,
        name: String,
        initialDiamonds: Int,
        preferredSlot: Int? = null
    ): SellerActionResult {
        ensureLoaded(context)
        if (!isOwner) return SellerActionResult.Error("Sirf Owner ID Seller bana sakti hai!")

        val cleanId = userId.filter { it.isDigit() }
        if (cleanId.isEmpty()) return SellerActionResult.Error("Sahi User ID number likhein!")

        val current = _state.value
        if (current.sellers.any { it.userId == cleanId }) {
            return SellerActionResult.Error("ID $cleanId pehle se Seller hai!")
        }
        if (current.sellers.size >= MAX_SELLERS) {
            return SellerActionResult.Error("Zyada se zyada $MAX_SELLERS Seller hi ban sakte hain!")
        }

        val stock = initialDiamonds.coerceAtLeast(0)
        if (stock > current.ownerVaultDiamonds) {
            return SellerActionResult.Error(
                "Owner Vault me Diamond kam hain (${current.ownerVaultDiamonds} 💎) — pehle upar se banayein!"
            )
        }

        val usedSlots = current.sellers.map { it.slot }.toSet()
        val chosenSlot = if (preferredSlot != null && preferredSlot in 1..MAX_SELLERS && preferredSlot !in usedSlots) {
            preferredSlot
        } else {
            (1..MAX_SELLERS).firstOrNull { it !in usedSlots }
                ?: return SellerActionResult.Error("Sabhi $MAX_SELLERS slot bhare hain!")
        }

        val displayName = resolveDisplayName(cleanId, name)
        val now = System.currentTimeMillis()
        val updatedSellers = (current.sellers + SellerAccount(
            slot = chosenSlot,
            userId = cleanId,
            name = displayName,
            diamonds = stock,
            totalSent = 0,
            createdAtMs = now
        )).sortedBy { it.slot }

        val updatedOwnerTx = if (stock > 0) {
            listOf(
                OwnerToSellerRecord(
                    id = now,
                    sellerSlot = chosenSlot,
                    sellerId = cleanId,
                    sellerName = displayName,
                    amount = stock,
                    timestampMs = now
                )
            ) + current.ownerToSellerTransfers
        } else {
            current.ownerToSellerTransfers
        }

        val nextVault = current.ownerVaultDiamonds - stock
        val nextTotalGiven = current.totalGivenToSellers + stock

        saveInternal(
            context,
            nextVault,
            nextTotalGiven,
            updatedSellers,
            updatedOwnerTx,
            current.transfers,
            current.userDiamondBalances
        )
        _state.value = current.copy(
            ownerVaultDiamonds = nextVault,
            totalGivenToSellers = nextTotalGiven,
            sellers = updatedSellers,
            ownerToSellerTransfers = updatedOwnerTx
        )
        return SellerActionResult.Success(
            "Slot #$chosenSlot: $displayName (ID: $cleanId) Seller bane • $stock 💎 diye!"
        )
    }

    @Synchronized
    fun removeSellerByOwner(
        context: Context,
        isOwner: Boolean,
        sellerId: String
    ): SellerActionResult {
        ensureLoaded(context)
        if (!isOwner) return SellerActionResult.Error("Sirf Owner ID Seller hata sakti hai!")

        val current = _state.value
        val target = current.sellers.firstOrNull { it.userId == sellerId }
            ?: return SellerActionResult.Error("Seller nahi mila!")

        val updatedSellers = current.sellers.filterNot { it.userId == sellerId }
        saveInternal(
            context,
            current.ownerVaultDiamonds,
            current.totalGivenToSellers,
            updatedSellers,
            current.ownerToSellerTransfers,
            current.transfers,
            current.userDiamondBalances
        )
        _state.value = current.copy(sellers = updatedSellers)
        return SellerActionResult.Success("Slot #${target.slot} (${target.name}) ko Seller list se hata diya!")
    }

    /**
     * Owner gives Diamonds from the private Owner Vault to a specific Seller and records it in Owner Hisab.
     */
    @Synchronized
    fun giveDiamondsToSellerByOwner(
        context: Context,
        isOwner: Boolean,
        sellerId: String,
        amount: Int
    ): SellerActionResult {
        ensureLoaded(context)
        if (!isOwner) return SellerActionResult.Error("Sirf Owner ID Seller ko Diamond de sakti hai!")
        if (amount <= 0) return SellerActionResult.Error("Kam se kam 1 Diamond likhein!")

        val current = _state.value
        val target = current.sellers.firstOrNull { it.userId == sellerId.trim() }
            ?: return SellerActionResult.Error("Ye ID Seller list me nahi hai!")

        if (current.ownerVaultDiamonds < amount) {
            return SellerActionResult.Error(
                "Vault me Diamond kam hain (${current.ownerVaultDiamonds} 💎) — pehle upar se banayein!"
            )
        }

        val now = System.currentTimeMillis()
        val updatedSellers = current.sellers.map { s ->
            if (s.userId == target.userId) s.copy(diamonds = s.diamonds + amount) else s
        }
        val newRecord = OwnerToSellerRecord(
            id = now,
            sellerSlot = target.slot,
            sellerId = target.userId,
            sellerName = target.name,
            amount = amount,
            timestampMs = now
        )
        val updatedOwnerTx = listOf(newRecord) + current.ownerToSellerTransfers
        val nextVault = current.ownerVaultDiamonds - amount
        val nextTotalGiven = current.totalGivenToSellers + amount

        saveInternal(
            context,
            nextVault,
            nextTotalGiven,
            updatedSellers,
            updatedOwnerTx,
            current.transfers,
            current.userDiamondBalances
        )
        _state.value = current.copy(
            ownerVaultDiamonds = nextVault,
            totalGivenToSellers = nextTotalGiven,
            sellers = updatedSellers,
            ownerToSellerTransfers = updatedOwnerTx
        )
        return SellerActionResult.Success(
            "$amount 💎 → Seller #${target.slot} ${target.name} ko diye! Seller stock: ${target.diamonds + amount} 💎"
        )
    }

    /**
     * Backward-compatible alias calling giveDiamondsToSellerByOwner.
     */
    fun topUpSellerDiamondsByOwner(
        context: Context,
        isOwner: Boolean,
        sellerId: String,
        addDiamonds: Int
    ): SellerActionResult = giveDiamondsToSellerByOwner(context, isOwner, sellerId, addDiamonds)

    @Synchronized
    fun sendDiamondsFromSeller(
        context: Context,
        sellerId: String,
        recipientId: String,
        amount: Int,
        currentActiveUserId: String
    ): SellerActionResult {
        ensureLoaded(context)
        val cleanSellerId = sellerId.trim()
        val cleanRecipientId = recipientId.filter { it.isDigit() }
        if (cleanRecipientId.isEmpty()) {
            return SellerActionResult.Error("Sahi User ID number likhein!")
        }
        if (amount <= 0) {
            return SellerActionResult.Error("Kam se kam 1 Diamond likhein!")
        }

        val current = _state.value
        val seller = current.sellers.firstOrNull { it.userId == cleanSellerId }
            ?: return SellerActionResult.Error("Ye option sirf Seller ID ke liye hai!")

        if (seller.diamonds < amount) {
            return SellerActionResult.Error("Balance kam hai! Seller stock: ${seller.diamonds} 💎")
        }

        val updatedSellers = current.sellers.map { s ->
            if (s.userId == cleanSellerId) {
                s.copy(
                    diamonds = s.diamonds - amount,
                    totalSent = s.totalSent + amount
                )
            } else {
                s
            }
        }

        val updatedBalances = current.userDiamondBalances.toMutableMap()
        val newRecipientBalance = (updatedBalances[cleanRecipientId] ?: 0) + amount
        updatedBalances[cleanRecipientId] = newRecipientBalance

        if (cleanRecipientId == currentActiveUserId.trim()) {
            ClubRoomDemoWallet.diamonds += amount
            ClubRoomDemoWallet.persist()
        }

        val recipientName = resolveDisplayName(cleanRecipientId)
        val now = System.currentTimeMillis()
        val record = SellerTransferRecord(
            id = now,
            sellerId = cleanSellerId,
            recipientId = cleanRecipientId,
            recipientName = recipientName,
            amount = amount,
            timestampMs = now
        )
        val updatedTransfers = listOf(record) + current.transfers

        saveInternal(
            context,
            current.ownerVaultDiamonds,
            current.totalGivenToSellers,
            updatedSellers,
            current.ownerToSellerTransfers,
            updatedTransfers,
            updatedBalances
        )
        _state.value = SellerStoreState(
            ownerVaultDiamonds = current.ownerVaultDiamonds,
            totalGivenToSellers = current.totalGivenToSellers,
            sellers = updatedSellers,
            ownerToSellerTransfers = current.ownerToSellerTransfers,
            transfers = updatedTransfers,
            userDiamondBalances = updatedBalances.toMap()
        )
        val remaining = seller.diamonds - amount
        return SellerActionResult.Success(
            "$amount 💎 → ID:$cleanRecipientId ($recipientName) ko bheje! Seller bache: $remaining 💎 • User total: $newRecipientBalance 💎"
        )
    }

    fun formatTransferTime(timestampMs: Long): String {
        return runCatching {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(timestampMs))
        }.getOrDefault("Just now")
    }
}

package com.example.ui.screens

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.PawnStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

enum class LudoLordPlayMode(val title: String, val subtitle: String) {
    ONLINE("ONLINE", "4P / 2v2 Live Match"),
    LOCAL("LOCAL", "Pass & Play"),
    COMPUTER("COMPUTER", "Vs Smart AI")
}

enum class LudoLordTeamFormat(val label: String) {
    CLASSIC_4P("4P Classic"),
    TEAM_UP_2V2("Team Up 2v2"),
    DUEL_2P("2P Duel")
}

enum class LudoLordThrowable(
    val id: String,
    val label: String,
    val emoji: String,
    val firstTimeCoins: Int
) {
    THUMBS_UP("thumbs_up", "Like", "👍", 0),
    CHAI("chai", "Chai", "☕", 0),
    ROSE("rose", "Gulab", "🌹", 0),
    TAMATAR("tamatar", "Tamatar", "🍅", 0),
    BELL("bell", "Bell", "🔔", 0),
    CHAPPAL("chappal", "Chappal", "🩴", 25)
}

data class LudoLordPawnOption(
    val id: String,
    val name: String,
    val style: PawnStyle,
    val priceCoins: Int,
    val accent: Color
)

data class LudoLordDiceOption(
    val id: String,
    val name: String,
    val priceCoins: Int,
    val topColor: Color,
    val bottomColor: Color,
    val borderColor: Color,
    val pipColor: Color
)

data class LudoLordBoardOption(
    val id: String,
    val name: String,
    val priceCoins: Int,
    val frameColor: Color,
    val trackBg: Color,
    val trackLine: Color,
    val redColor: Color,
    val greenColor: Color,
    val yellowColor: Color,
    val blueColor: Color
)

data class LudoLordTaskDefinition(
    val id: String,
    val title: String,
    val targetCount: Int,
    val rewardCoins: Int
)

data class LudoLordWheelSlice(
    val id: String,
    val label: String,
    val rewardCoins: Int,
    val color: Color
)

data class LudoLordSeatGuest(
    val seatIndex: Int, // 0 = You (Bottom-Left Blue), 1 = Top-Left Red, 2 = Top-Right Green, 3 = Bottom-Right Yellow
    val userId: String,
    val name: String,
    @DrawableRes val avatarRes: Int,
    val isBot: Boolean,
    val isInvitedFriend: Boolean = false
)

data class LudoLordState(
    val ownedPawnIds: Set<String> = setOf("pawn_royal", "pawn_neon"),
    val equippedPawnId: String = "pawn_royal",
    val ownedDiceIds: Set<String> = setOf("dice_ivory"),
    val equippedDiceId: String = "dice_ivory",
    val ownedBoardIds: Set<String> = setOf("board_classic"),
    val equippedBoardId: String = "board_classic",
    val chappalPaidTargetIds: Set<String> = emptySet(),
    val freeWheelSpinsLeft: Int = 3,
    val taskProgress: Map<String, Int> = emptyMap(),
    val claimedTaskIds: Set<String> = emptySet(),
    val teamSeats: List<LudoLordSeatGuest> = LudoLordCatalog.defaultSeats("You", R.drawable.img_player_avatar_1797738287552),
    val teamFormat: LudoLordTeamFormat = LudoLordTeamFormat.CLASSIC_4P
)

data class ChappalThrowOutcome(
    val success: Boolean,
    val coinsDeducted: Int,
    val message: String
)

object LudoLordCatalog {

    val pawns: List<LudoLordPawnOption> = listOf(
        LudoLordPawnOption("pawn_royal", "Royal Crown", PawnStyle.ROYAL, 0, Color(0xFFFFD600)),
        LudoLordPawnOption("pawn_neon", "Neon Spark", PawnStyle.NEON, 0, Color(0xFF00E5FF)),
        LudoLordPawnOption("pawn_candy", "Candy Jewel", PawnStyle.CANDY, 350, Color(0xFFFF4081)),
        LudoLordPawnOption("pawn_knight", "Maharaja Knight", PawnStyle.KNIGHT, 550, Color(0xFF4ADE80))
    )

    val dices: List<LudoLordDiceOption> = listOf(
        LudoLordDiceOption(
            id = "dice_ivory",
            name = "Ivory Classic",
            priceCoins = 0,
            topColor = Color(0xFFFFFFFF),
            bottomColor = Color(0xFFE2E8F0),
            borderColor = Color(0xFF94A3B8),
            pipColor = Color(0xFF1E293B)
        ),
        LudoLordDiceOption(
            id = "dice_gold",
            name = "Golden Lord",
            priceCoins = 300,
            topColor = Color(0xFFFFF59D),
            bottomColor = Color(0xFFF59E0B),
            borderColor = Color(0xFFB45309),
            pipColor = Color(0xFF451A03)
        ),
        LudoLordDiceOption(
            id = "dice_ruby",
            name = "Ruby Fire",
            priceCoins = 450,
            topColor = Color(0xFFFB7185),
            bottomColor = Color(0xFFE11D48),
            borderColor = Color(0xFF881337),
            pipColor = Color(0xFFFFFFFF)
        ),
        LudoLordDiceOption(
            id = "dice_cyber",
            name = "Cyber Neon",
            priceCoins = 600,
            topColor = Color(0xFF38BDF8),
            bottomColor = Color(0xFF1D4ED8),
            borderColor = Color(0xFF1E3A8A),
            pipColor = Color(0xFFFEF08A)
        )
    )

    val boards: List<LudoLordBoardOption> = listOf(
        LudoLordBoardOption(
            id = "board_classic",
            name = "Classic Royal",
            priceCoins = 0,
            frameColor = Color(0xFF1E293B),
            trackBg = Color(0xFFFFFBEB),
            trackLine = Color(0xFFCBD5E1),
            redColor = Color(0xFFEF4444),
            greenColor = Color(0xFF22C55E),
            yellowColor = Color(0xFFFACC15),
            blueColor = Color(0xFF3B82F6)
        ),
        LudoLordBoardOption(
            id = "board_emerald",
            name = "Maharaja Gold",
            priceCoins = 400,
            frameColor = Color(0xFF78350F),
            trackBg = Color(0xFFFEF3C7),
            trackLine = Color(0xFFD97706),
            redColor = Color(0xFFDC2626),
            greenColor = Color(0xFF15803D),
            yellowColor = Color(0xFFEAB308),
            blueColor = Color(0xFF1D4ED8)
        ),
        LudoLordBoardOption(
            id = "board_midnight",
            name = "Midnight Neon",
            priceCoins = 550,
            frameColor = Color(0xFF312E81),
            trackBg = Color(0xFF0F172A),
            trackLine = Color(0xFF475569),
            redColor = Color(0xFFFF2E63),
            greenColor = Color(0xFF00E676),
            yellowColor = Color(0xFFFFEA00),
            blueColor = Color(0xFF00E5FF)
        ),
        LudoLordBoardOption(
            id = "board_wood",
            name = "Punjab Heritage",
            priceCoins = 700,
            frameColor = Color(0xFF451A03),
            trackBg = Color(0xFFFDE68A),
            trackLine = Color(0xFFB45309),
            redColor = Color(0xFFB91C1C),
            greenColor = Color(0xFF166534),
            yellowColor = Color(0xFFD97706),
            blueColor = Color(0xFF0369A1)
        )
    )

    val tasks: List<LudoLordTaskDefinition> = listOf(
        LudoLordTaskDefinition("play_match", "Play 1 Ludo Lord Match", 1, 150),
        LudoLordTaskDefinition("roll_six", "Roll a 6 on Dice", 1, 100),
        LudoLordTaskDefinition("capture_pawn", "Cut an Opponent Pawn", 1, 250),
        LudoLordTaskDefinition("team_invite", "Invite / Team Up a Player", 1, 200),
        LudoLordTaskDefinition("send_reaction", "Send Chappal / Rose / Chai", 1, 120),
        LudoLordTaskDefinition("win_match", "Win a Ludo Lord Match", 1, 500)
    )

    val wheelSlices: List<LudoLordWheelSlice> = listOf(
        LudoLordWheelSlice("s1", "+100", 100, Color(0xFFEF4444)),
        LudoLordWheelSlice("s2", "+250", 250, Color(0xFF3B82F6)),
        LudoLordWheelSlice("s3", "+50", 50, Color(0xFF10B981)),
        LudoLordWheelSlice("s4", "+500", 500, Color(0xFFF59E0B)),
        LudoLordWheelSlice("s5", "+150", 150, Color(0xFF8B5CF6)),
        LudoLordWheelSlice("s6", "+1000", 1000, Color(0xFFEC4899)),
        LudoLordWheelSlice("s7", "+75", 75, Color(0xFF06B6D4)),
        LudoLordWheelSlice("s8", "+300", 300, Color(0xFFF97316))
    )

    fun defaultSeats(myName: String, @DrawableRes myAvatarRes: Int): List<LudoLordSeatGuest> = listOf(
        LudoLordSeatGuest(0, OWNER_USER_ID, myName.ifBlank { "You" }, myAvatarRes, isBot = false),
        LudoLordSeatGuest(1, "712041", "Simran Kaur", R.drawable.img_khwaish_avatar_1797768513415, isBot = true),
        LudoLordSeatGuest(2, "648219", "Kabir Gill", R.drawable.img_opponent_tiger_1797738288025, isBot = true),
        LudoLordSeatGuest(3, "509834", "Noor Sandhu", R.drawable.img_opponent_fox_1797738286452, isBot = true)
    )

    fun findPawn(id: String): LudoLordPawnOption = pawns.find { it.id == id } ?: pawns.first()
    fun findDice(id: String): LudoLordDiceOption = dices.find { it.id == id } ?: dices.first()
    fun findBoard(id: String): LudoLordBoardOption = boards.find { it.id == id } ?: boards.first()
}

object LudoLordStore {
    private const val PREFS_NAME = "punjab_club_ludo_lord_v1"
    private const val KEY_OWNED_PAWNS = "owned_pawns"
    private const val KEY_EQUIPPED_PAWN = "equipped_pawn"
    private const val KEY_OWNED_DICES = "owned_dices"
    private const val KEY_EQUIPPED_DICE = "equipped_dice"
    private const val KEY_OWNED_BOARDS = "owned_boards"
    private const val KEY_EQUIPPED_BOARD = "equipped_board"
    private const val KEY_CHAPPAL_PAID_IDS = "chappal_paid_target_ids"
    private const val KEY_WHEEL_DATE = "wheel_date"
    private const val KEY_WHEEL_SPINS = "wheel_spins"
    private const val KEY_CLAIMED_TASKS = "claimed_tasks"
    private const val KEY_TASK_PREFIX = "task_prog_"

    @Volatile
    private var loaded = false

    private val _state = MutableStateFlow(LudoLordState())
    val stateFlow: StateFlow<LudoLordState> = _state.asStateFlow()

    private fun todayKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    fun ensureLoaded(context: Context, myName: String, myUserId: String, @DrawableRes myAvatarRes: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!loaded) {
            loaded = true
            val today = todayKey()
            val storedDate = prefs.getString(KEY_WHEEL_DATE, null)
            val spinsLeft = if (storedDate == today) prefs.getInt(KEY_WHEEL_SPINS, 3) else 3
            if (storedDate != today) {
                prefs.edit().putString(KEY_WHEEL_DATE, today).putInt(KEY_WHEEL_SPINS, 3).apply()
            }
            val progressMap = LudoLordCatalog.tasks.associate { task ->
                task.id to prefs.getInt("$KEY_TASK_PREFIX${task.id}", 0)
            }
            val seats = LudoLordCatalog.defaultSeats(myName, myAvatarRes).mapIndexed { index, seat ->
                if (index == 0) seat.copy(userId = myUserId.ifBlank { OWNER_USER_ID }, name = myName.ifBlank { "You" }, avatarRes = myAvatarRes)
                else seat
            }
            _state.value = LudoLordState(
                ownedPawnIds = prefs.getStringSet(KEY_OWNED_PAWNS, setOf("pawn_royal", "pawn_neon"))?.toSet()
                    ?: setOf("pawn_royal", "pawn_neon"),
                equippedPawnId = prefs.getString(KEY_EQUIPPED_PAWN, "pawn_royal") ?: "pawn_royal",
                ownedDiceIds = prefs.getStringSet(KEY_OWNED_DICES, setOf("dice_ivory"))?.toSet()
                    ?: setOf("dice_ivory"),
                equippedDiceId = prefs.getString(KEY_EQUIPPED_DICE, "dice_ivory") ?: "dice_ivory",
                ownedBoardIds = prefs.getStringSet(KEY_OWNED_BOARDS, setOf("board_classic"))?.toSet()
                    ?: setOf("board_classic"),
                equippedBoardId = prefs.getString(KEY_EQUIPPED_BOARD, "board_classic") ?: "board_classic",
                chappalPaidTargetIds = prefs.getStringSet(KEY_CHAPPAL_PAID_IDS, emptySet())?.toSet() ?: emptySet(),
                freeWheelSpinsLeft = spinsLeft,
                taskProgress = progressMap,
                claimedTaskIds = prefs.getStringSet(KEY_CLAIMED_TASKS, emptySet())?.toSet() ?: emptySet(),
                teamSeats = seats
            )
        } else {
            val currentSeats = _state.value.teamSeats
            val seat0 = currentSeats.firstOrNull()
            if (seat0 != null && (seat0.name != myName || seat0.userId != myUserId || seat0.avatarRes != myAvatarRes)) {
                val updated = currentSeats.toMutableList()
                updated[0] = seat0.copy(
                    userId = myUserId.ifBlank { OWNER_USER_ID },
                    name = myName.ifBlank { "You" },
                    avatarRes = myAvatarRes
                )
                _state.value = _state.value.copy(teamSeats = updated)
            }
        }
    }

    fun isChappalFreeForTarget(targetId: String): Boolean {
        val cleanId = targetId.trim()
        return cleanId.isNotEmpty() && cleanId in _state.value.chappalPaidTargetIds
    }

    fun chappalCostForTarget(targetId: String): Int =
        if (isChappalFreeForTarget(targetId)) 0 else LudoLordThrowable.CHAPPAL.firstTimeCoins

    fun throwReaction(
        context: Context,
        targetId: String,
        targetName: String,
        throwable: LudoLordThrowable
    ): ChappalThrowOutcome {
        val cleanTargetId = targetId.trim().ifBlank { targetName }
        if (throwable == LudoLordThrowable.CHAPPAL) {
            val alreadyPaid = cleanTargetId in _state.value.chappalPaidTargetIds
            if (!alreadyPaid) {
                val cost = LudoLordThrowable.CHAPPAL.firstTimeCoins
                if (ClubRoomDemoWallet.coins < cost) {
                    return ChappalThrowOutcome(
                        success = false,
                        coinsDeducted = 0,
                        message = "Chappal ke liye $cost Coins chahiye!"
                    )
                }
                ClubRoomDemoWallet.coins -= cost
                ClubRoomDemoWallet.persist()
                val updatedPaid = _state.value.chappalPaidTargetIds + cleanTargetId
                _state.value = _state.value.copy(chappalPaidTargetIds = updatedPaid)
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putStringSet(KEY_CHAPPAL_PAID_IDS, updatedPaid)
                    .apply()
                incrementTaskProgress(context, "send_reaction")
                return ChappalThrowOutcome(
                    success = true,
                    coinsDeducted = cost,
                    message = "Chappal mari $targetName (ID: $cleanTargetId) ko! -$cost Coins (Ab is ID par FREE!)"
                )
            } else {
                incrementTaskProgress(context, "send_reaction")
                return ChappalThrowOutcome(
                    success = true,
                    coinsDeducted = 0,
                    message = "Chappal mari $targetName (ID: $cleanTargetId) ko! FREE"
                )
            }
        }
        incrementTaskProgress(context, "send_reaction")
        return ChappalThrowOutcome(
            success = true,
            coinsDeducted = 0,
            message = "${throwable.emoji} ${throwable.label} bheja $targetName ko! FREE"
        )
    }

    fun selectOrBuyPawn(context: Context, option: LudoLordPawnOption): String {
        val current = _state.value
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (option.id in current.ownedPawnIds || option.priceCoins <= 0) {
            val owned = current.ownedPawnIds + option.id
            _state.value = current.copy(ownedPawnIds = owned, equippedPawnId = option.id)
            prefs.edit().putStringSet(KEY_OWNED_PAWNS, owned).putString(KEY_EQUIPPED_PAWN, option.id).apply()
            "${option.name} Pawn lagaya gaya!"
        } else if (ClubRoomDemoWallet.coins >= option.priceCoins) {
            ClubRoomDemoWallet.coins -= option.priceCoins
            ClubRoomDemoWallet.persist()
            val owned = current.ownedPawnIds + option.id
            _state.value = current.copy(ownedPawnIds = owned, equippedPawnId = option.id)
            prefs.edit().putStringSet(KEY_OWNED_PAWNS, owned).putString(KEY_EQUIPPED_PAWN, option.id).apply()
            "${option.name} kharida & lagaya gaya!"
        } else {
            "Kam Coins! ${option.priceCoins} Coins chahiye."
        }
    }

    fun selectOrBuyDice(context: Context, option: LudoLordDiceOption): String {
        val current = _state.value
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (option.id in current.ownedDiceIds || option.priceCoins <= 0) {
            val owned = current.ownedDiceIds + option.id
            _state.value = current.copy(ownedDiceIds = owned, equippedDiceId = option.id)
            prefs.edit().putStringSet(KEY_OWNED_DICES, owned).putString(KEY_EQUIPPED_DICE, option.id).apply()
            "${option.name} Dice lagaya gaya!"
        } else if (ClubRoomDemoWallet.coins >= option.priceCoins) {
            ClubRoomDemoWallet.coins -= option.priceCoins
            ClubRoomDemoWallet.persist()
            val owned = current.ownedDiceIds + option.id
            _state.value = current.copy(ownedDiceIds = owned, equippedDiceId = option.id)
            prefs.edit().putStringSet(KEY_OWNED_DICES, owned).putString(KEY_EQUIPPED_DICE, option.id).apply()
            "${option.name} kharida & lagaya gaya!"
        } else {
            "Kam Coins! ${option.priceCoins} Coins chahiye."
        }
    }

    fun selectOrBuyBoard(context: Context, option: LudoLordBoardOption): String {
        val current = _state.value
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (option.id in current.ownedBoardIds || option.priceCoins <= 0) {
            val owned = current.ownedBoardIds + option.id
            _state.value = current.copy(ownedBoardIds = owned, equippedBoardId = option.id)
            prefs.edit().putStringSet(KEY_OWNED_BOARDS, owned).putString(KEY_EQUIPPED_BOARD, option.id).apply()
            "${option.name} Board lagaya gaya!"
        } else if (ClubRoomDemoWallet.coins >= option.priceCoins) {
            ClubRoomDemoWallet.coins -= option.priceCoins
            ClubRoomDemoWallet.persist()
            val owned = current.ownedBoardIds + option.id
            _state.value = current.copy(ownedBoardIds = owned, equippedBoardId = option.id)
            prefs.edit().putStringSet(KEY_OWNED_BOARDS, owned).putString(KEY_EQUIPPED_BOARD, option.id).apply()
            "${option.name} kharida & lagaya gaya!"
        } else {
            "Kam Coins! ${option.priceCoins} Coins chahiye."
        }
    }

    fun consumeWheelSpin(context: Context, paidSpinCoins: Int): Boolean {
        val current = _state.value
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (current.freeWheelSpinsLeft > 0) {
            val next = current.freeWheelSpinsLeft - 1
            _state.value = current.copy(freeWheelSpinsLeft = next)
            prefs.edit().putString(KEY_WHEEL_DATE, todayKey()).putInt(KEY_WHEEL_SPINS, next).apply()
            true
        } else if (ClubRoomDemoWallet.coins >= paidSpinCoins) {
            ClubRoomDemoWallet.coins -= paidSpinCoins
            ClubRoomDemoWallet.persist()
            true
        } else {
            false
        }
    }

    fun awardWheelCoins(amount: Int) {
        ClubRoomDemoWallet.coins += amount
        ClubRoomDemoWallet.persist()
    }

    fun incrementTaskProgress(context: Context, taskId: String, amount: Int = 1) {
        val task = LudoLordCatalog.tasks.find { it.id == taskId } ?: return
        val currentMap = _state.value.taskProgress.toMutableMap()
        val prev = currentMap[taskId] ?: 0
        val next = (prev + amount).coerceAtMost(task.targetCount)
        if (next == prev) return
        currentMap[taskId] = next
        _state.value = _state.value.copy(taskProgress = currentMap)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("$KEY_TASK_PREFIX$taskId", next)
            .apply()
    }

    fun claimTaskReward(context: Context, task: LudoLordTaskDefinition): Boolean {
        val current = _state.value
        val prog = current.taskProgress[task.id] ?: 0
        if (prog < task.targetCount || task.id in current.claimedTaskIds) return false
        ClubRoomDemoWallet.coins += task.rewardCoins
        ClubRoomDemoWallet.persist()
        val updatedClaimed = current.claimedTaskIds + task.id
        _state.value = current.copy(claimedTaskIds = updatedClaimed)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_CLAIMED_TASKS, updatedClaimed)
            .apply()
        return true
    }

    fun setTeamFormat(format: LudoLordTeamFormat) {
        _state.value = _state.value.copy(teamFormat = format)
    }

    fun assignFriendToSeat(context: Context, seatIndex: Int, friend: SavedFriendEntry) {
        if (seatIndex !in 1..3) return
        val current = _state.value.teamSeats.toMutableList()
        current[seatIndex] = LudoLordSeatGuest(
            seatIndex = seatIndex,
            userId = friend.userId,
            name = friend.name,
            avatarRes = friend.avatarRes,
            isBot = true,
            isInvitedFriend = true
        )
        _state.value = _state.value.copy(teamSeats = current)
        incrementTaskProgress(context, "team_invite")
    }

    fun assignUserByIdToSeat(context: Context, seatIndex: Int, targetUser: ClubIdDirectoryUser) {
        if (seatIndex !in 1..3) return
        val current = _state.value.teamSeats.toMutableList()
        current[seatIndex] = LudoLordSeatGuest(
            seatIndex = seatIndex,
            userId = targetUser.userId,
            name = targetUser.name,
            avatarRes = targetUser.avatarRes,
            isBot = true,
            isInvitedFriend = true
        )
        _state.value = _state.value.copy(teamSeats = current)
        incrementTaskProgress(context, "team_invite")
    }

    fun claimableTasksCount(state: LudoLordState): Int =
        LudoLordCatalog.tasks.count { t ->
            (state.taskProgress[t.id] ?: 0) >= t.targetCount && t.id !in state.claimedTaskIds
        }
}

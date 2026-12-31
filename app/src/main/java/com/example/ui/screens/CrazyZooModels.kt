package com.example.ui.screens

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import kotlin.random.Random

/**
 * Pure entertainment, free virtual-diamonds-only Crazy Zoo 8-animal wheel game model.
 * No real money, no cash-out, no external payment integration.
 */
enum class ZooAnimal(
    val id: String,
    val label: String,
    val emoji: String,
    @DrawableRes val imageRes: Int,
    val multiplier: Int,
    val multiplierText: String,
    val hotBadge: String?,
    val cardTopColor: Color,
    val barColor: Color,
    val weight: Int
) {
    RABBIT(
        id = "rabbit",
        label = "Rabbit",
        emoji = "",
        imageRes = R.drawable.zoo_rabbit_1798113971502,
        multiplier = 5,
        multiplierText = "1:5",
        hotBadge = "Hot3",
        cardTopColor = Color(0xFFF3E8FF),
        barColor = Color(0xFFE0A86E),
        weight = 20
    ),
    CAT(
        id = "cat",
        label = "Cat",
        emoji = "",
        imageRes = R.drawable.zoo_cat_1798113971195,
        multiplier = 5,
        multiplierText = "1:5",
        hotBadge = "Hot2",
        cardTopColor = Color(0xFFEDE9FE),
        barColor = Color(0xFFD69E60),
        weight = 20
    ),
    DOG(
        id = "dog",
        label = "Dog",
        emoji = "",
        imageRes = R.drawable.zoo_dog_1798113971207,
        multiplier = 5,
        multiplierText = "1:5",
        hotBadge = null,
        cardTopColor = Color(0xFFF5F3FF),
        barColor = Color(0xFFE0A86E),
        weight = 20
    ),
    MONKEY(
        id = "monkey",
        label = "Monkey",
        emoji = "",
        imageRes = R.drawable.zoo_monkey_1798113970950,
        multiplier = 5,
        multiplierText = "1:5",
        hotBadge = "Hot1",
        cardTopColor = Color(0xFFFEF3C7),
        barColor = Color(0xFFD99852),
        weight = 20
    ),
    DOLPHIN(
        id = "dolphin",
        label = "Dolphin",
        emoji = "",
        imageRes = R.drawable.zoo_dolphin_1798113991543,
        multiplier = 10,
        multiplierText = "1:10",
        hotBadge = null,
        cardTopColor = Color(0xFFE0F2FE),
        barColor = Color(0xFFD4A060),
        weight = 11
    ),
    PANDA(
        id = "panda",
        label = "Panda",
        emoji = "",
        imageRes = R.drawable.zoo_panda_1798113991866,
        multiplier = 15,
        multiplierText = "1:15",
        hotBadge = null,
        cardTopColor = Color(0xFFECFDF5),
        barColor = Color(0xFFC89250),
        weight = 7
    ),
    EAGLE(
        id = "eagle",
        label = "Eagle",
        emoji = "",
        imageRes = R.drawable.zoo_eagle_1798113991212,
        multiplier = 25,
        multiplierText = "1:25",
        hotBadge = "Hot4",
        cardTopColor = Color(0xFFFFEDD5),
        barColor = Color(0xFFD97706),
        weight = 4
    ),
    LION(
        id = "lion",
        label = "Lion",
        emoji = "",
        imageRes = R.drawable.zoo_lion_1798113989463,
        multiplier = 45,
        multiplierText = "1:45",
        hotBadge = null,
        cardTopColor = Color(0xFFFEF9C3),
        barColor = Color(0xFFB45309),
        weight = 2
    )
}

enum class ZooPhase { BETTING, SPINNING, RESULT }

data class ZooRoundWinner(
    val name: String,
    val emoji: String,
    val score: Long,
    val isCurrentUser: Boolean = false
)

object CrazyZooEngine {
    private const val PREFS_NAME = "crazy_zoo_prefs"
    private const val KEY_DIAMONDS = "virtual_diamonds"
    private const val KEY_TODAY_WON = "today_won_diamonds"
    private const val KEY_HISTORY = "recent_winner_ids"

    const val DEFAULT_START_DIAMONDS = 50_000L
    const val FREE_REFILL_AMOUNT = 25_000L
    const val BETTING_SECONDS = 18
    const val SPIN_SECONDS = 4
    const val RESULT_SECONDS = 4

    val quickAmounts = listOf(10L, 500L, 5_000L)

    private val weightedPool: List<ZooAnimal> = ZooAnimal.entries.flatMap { animal ->
        List(animal.weight) { animal }
    }

    fun pickWinner(): ZooAnimal = weightedPool[Random.nextInt(weightedPool.size)]

    fun loadDiamonds(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_DIAMONDS)) {
            prefs.edit().putLong(KEY_DIAMONDS, DEFAULT_START_DIAMONDS).apply()
            return DEFAULT_START_DIAMONDS
        }
        return prefs.getLong(KEY_DIAMONDS, DEFAULT_START_DIAMONDS).coerceAtLeast(0L)
    }

    fun saveDiamonds(context: Context, value: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_DIAMONDS, value.coerceAtLeast(0L))
            .apply()
    }

    fun loadTodayWon(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_TODAY_WON, 0L)

    fun saveTodayWon(context: Context, value: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_TODAY_WON, value.coerceAtLeast(0L))
            .apply()
    }

    fun loadHistory(context: Context): List<ZooAnimal> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, "") ?: ""
        if (raw.isBlank()) return listOf(ZooAnimal.MONKEY, ZooAnimal.CAT, ZooAnimal.RABBIT, ZooAnimal.PANDA, ZooAnimal.DOLPHIN)
        return raw.split(",").mapNotNull { id -> ZooAnimal.entries.find { it.id == id } }.ifEmpty {
            listOf(ZooAnimal.MONKEY, ZooAnimal.CAT, ZooAnimal.RABBIT)
        }
    }

    fun saveHistory(context: Context, history: List<ZooAnimal>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HISTORY, history.take(10).joinToString(",") { it.id })
            .apply()
    }

    fun buildPodiumWinners(playerName: String, playerWon: Long, winner: ZooAnimal): List<ZooRoundWinner> {
        val bots = listOf(
            "Vikram" to "V",
            "Simran" to "S",
            "Gurpreet" to "G",
            "Aman" to "A",
            "Neha" to "N"
        ).shuffled().take(3)
        val topScore = maxOf(playerWon, (winner.multiplier * 1_500L) + Random.nextInt(500, 9000))
        return if (playerWon > 0L) {
            listOf(
                ZooRoundWinner(bots[0].first, bots[0].second, (playerWon * 0.72).toLong().coerceAtLeast(100L)),
                ZooRoundWinner(playerName.ifBlank { "You" }, playerName.ifBlank { "You" }.take(1).uppercase(), playerWon, isCurrentUser = true),
                ZooRoundWinner(bots[1].first, bots[1].second, (playerWon * 0.55).toLong().coerceAtLeast(50L))
            )
        } else {
            listOf(
                ZooRoundWinner(bots[0].first, bots[0].second, (topScore * 0.80).toLong()),
                ZooRoundWinner(bots[1].first, bots[1].second, topScore),
                ZooRoundWinner(bots[2].first, bots[2].second, (topScore * 0.65).toLong())
            )
        }
    }
}

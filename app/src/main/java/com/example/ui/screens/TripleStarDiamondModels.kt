package com.example.ui.screens

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

/**
 * Pure entertainment, free virtual-coins-only 3-reel Triple Star Diamond game model.
 * No real money, no cash-out, no external payment integration.
 */
enum class DiamondSlotTheme(
    val label: String,
    val primaryGem: Color,
    val secondaryGem: Color,
    val glowColor: Color,
    val cabinetBorder: Color,
    val multiplierBadgeText: String,
    val multiplierValue: Int
) {
    RUBY(
        label = "MEGA RUBY",
        primaryGem = Color(0xFFFF1744),
        secondaryGem = Color(0xFF880E4F),
        glowColor = Color(0xFFFF5252),
        cabinetBorder = Color(0xFFFFD54F),
        multiplierBadgeText = "25X",
        multiplierValue = 25
    ),
    AMETHYST(
        label = "TRIPLE STAR",
        primaryGem = Color(0xFFD500F9),
        secondaryGem = Color(0xFF4A148C),
        glowColor = Color(0xFFEA80FC),
        cabinetBorder = Color(0xFFE040FB),
        multiplierBadgeText = "35X",
        multiplierValue = 35
    ),
    CRIMSON_50X(
        label = "DIAMOND RICHES",
        primaryGem = Color(0xFFE53935),
        secondaryGem = Color(0xFF4E0707),
        glowColor = Color(0xFFFF6E40),
        cabinetBorder = Color(0xFFFFAB00),
        multiplierBadgeText = "50X",
        multiplierValue = 50
    ),
    GOLD_100X(
        label = "TEN TIMES PAY",
        primaryGem = Color(0xFFFFD600),
        secondaryGem = Color(0xFFFF6F00),
        glowColor = Color(0xFFFFFF00),
        cabinetBorder = Color(0xFFFFEA00),
        multiplierBadgeText = "100X",
        multiplierValue = 100
    )
}

enum class DiamondSlotSymbol(
    val shortTitle: String,
    val triplePayoutMultiplier: Int,
    val accentColor: Color,
    val secondaryColor: Color,
    val weight: Int
) {
    BAR_SINGLE("BAR", 3, Color(0xFF1F2937), Color(0xFF9CA3AF), 24),
    BAR_DOUBLE("BAR BAR", 6, Color(0xFF4A148C), Color(0xFFE1BEE7), 18),
    BAR_TRIPLE("3X BAR", 10, Color(0xFFB71C1C), Color(0xFFFFCDD2), 14),
    RED_SEVEN("7", 15, Color(0xFFDC2626), Color(0xFFFEF08A), 12),
    GEM_MEDALLION("3X", 25, Color(0xFFEC4899), Color(0xFFFDE68A), 10),
    DIAMOND_WILD("5X", 50, Color(0xFF22D3EE), Color(0xFFE0F2FE), 7),
    GOLD_JACKPOT("100X", 100, Color(0xFFFACC15), Color(0xFFFF6F00), 4)
}

data class DiamondSpinResult(
    val reels: List<List<DiamondSlotSymbol>>, // 3 reels x 3 visible rows (top, center, bottom)
    val theme: DiamondSlotTheme,
    val winAmount: Long,
    val winMultiplier: Int,
    val isMegaJackpot: Boolean,
    val headline: String
)

object TripleStarDiamondEngine {
    const val PREFS_NAME = "triple_star_diamond_prefs"
    private const val KEY_CREDITS = "virtual_credits"
    private const val KEY_BEST_WIN = "best_virtual_win"
    const val DEFAULT_STARTING_CREDITS = 100_000L
    const val FREE_REFILL_AMOUNT = 50_000L

    val betSteps = listOf(100L, 250L, 500L, 1_000L, 2_500L, 5_000L, 10_000L)

    private val weightedPool: List<DiamondSlotSymbol> = DiamondSlotSymbol.entries.flatMap { symbol ->
        List(symbol.weight) { symbol }
    }

    fun loadCredits(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_CREDITS)) {
            prefs.edit().putLong(KEY_CREDITS, DEFAULT_STARTING_CREDITS).apply()
            return DEFAULT_STARTING_CREDITS
        }
        return prefs.getLong(KEY_CREDITS, DEFAULT_STARTING_CREDITS).coerceAtLeast(0L)
    }

    fun saveCredits(context: Context, credits: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_CREDITS, credits.coerceAtLeast(0L))
            .apply()
    }

    fun loadBestWin(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_BEST_WIN, 0L)

    fun saveBestWin(context: Context, best: Long) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (best > prefs.getLong(KEY_BEST_WIN, 0L)) {
            prefs.edit().putLong(KEY_BEST_WIN, best).apply()
        }
    }

    fun randomSymbol(): DiamondSlotSymbol = weightedPool[Random.nextInt(weightedPool.size)]

    /**
     * Generates a lively, fun virtual spin outcome (purely for entertainment, no real money).
     * Roughly ~38% spins award a win, with occasional exciting 25X / 35X / 50X / 100X bursts.
     */
    fun generateSpin(bet: Long, currentSpinCount: Int): DiamondSpinResult {
        val themes = DiamondSlotTheme.entries
        val nextTheme = themes[currentSpinCount % themes.size]
        val roll = Random.nextInt(100)

        val centerRow: List<DiamondSlotSymbol>
        val chosenTheme: DiamondSlotTheme
        var winMult = 0
        var isMega = false
        var headline = ""

        when {
            // 3% Mega Jackpot (100X!)
            roll < 3 -> {
                chosenTheme = DiamondSlotTheme.GOLD_100X
                centerRow = listOf(
                    DiamondSlotSymbol.GOLD_JACKPOT,
                    DiamondSlotSymbol.GOLD_JACKPOT,
                    DiamondSlotSymbol.GOLD_JACKPOT
                )
                winMult = 100
                isMega = true
                headline = "MEGA JACKPOT 100X!"
            }
            // 6% High Diamond Riches 50X
            roll < 9 -> {
                chosenTheme = DiamondSlotTheme.CRIMSON_50X
                centerRow = listOf(
                    DiamondSlotSymbol.DIAMOND_WILD,
                    DiamondSlotSymbol.DIAMOND_WILD,
                    DiamondSlotSymbol.DIAMOND_WILD
                )
                winMult = 50
                isMega = true
                headline = "DIAMOND RICHES 50X!"
            }
            // 8% Amethyst / Ruby 25X-35X
            roll < 17 -> {
                chosenTheme = if (Random.nextBoolean()) DiamondSlotTheme.AMETHYST else DiamondSlotTheme.RUBY
                centerRow = listOf(
                    DiamondSlotSymbol.GEM_MEDALLION,
                    DiamondSlotSymbol.GEM_MEDALLION,
                    DiamondSlotSymbol.GEM_MEDALLION
                )
                winMult = chosenTheme.multiplierValue
                isMega = true
                headline = "${chosenTheme.label} ${winMult}X!"
            }
            // 10% Red Seven or Triple Bar
            roll < 27 -> {
                chosenTheme = nextTheme
                val sym = if (Random.nextBoolean()) DiamondSlotSymbol.RED_SEVEN else DiamondSlotSymbol.BAR_TRIPLE
                centerRow = listOf(sym, sym, sym)
                winMult = sym.triplePayoutMultiplier
                headline = "TRIPLE ${sym.shortTitle} • ${winMult}X!"
            }
            // 14% Standard BAR / Double match
            roll < 41 -> {
                chosenTheme = nextTheme
                if (Random.nextBoolean()) {
                    val sym = if (Random.nextBoolean()) DiamondSlotSymbol.BAR_DOUBLE else DiamondSlotSymbol.BAR_SINGLE
                    centerRow = listOf(sym, sym, sym)
                    winMult = sym.triplePayoutMultiplier
                    headline = "${sym.shortTitle} WIN • ${winMult}X!"
                } else {
                    val sym = DiamondSlotSymbol.RED_SEVEN
                    val other = listOf(DiamondSlotSymbol.BAR_SINGLE, DiamondSlotSymbol.BAR_DOUBLE).random()
                    centerRow = listOf(sym, sym, other)
                    winMult = 2
                    headline = "LUCKY PAIR • 2X!"
                }
            }
            // Non-winning spin
            else -> {
                chosenTheme = nextTheme
                var a = randomSymbol()
                var b = randomSymbol()
                var c = randomSymbol()
                if (a == b && b == c) {
                    c = DiamondSlotSymbol.entries[(c.ordinal + 1) % DiamondSlotSymbol.entries.size]
                }
                centerRow = listOf(a, b, c)
                winMult = 0
                headline = ""
            }
        }

        val reels = centerRow.map { mid ->
            listOf(randomSymbol(), mid, randomSymbol())
        }

        return DiamondSpinResult(
            reels = reels,
            theme = chosenTheme,
            winAmount = bet * winMult.toLong(),
            winMultiplier = winMult,
            isMegaJackpot = isMega,
            headline = headline
        )
    }

    fun formatCoins(value: Long): String = when {
        value >= 1_000_000_000L -> String.format("%.2fB", value / 1_000_000_000.0)
        value >= 1_000_000L -> String.format("%.2fM", value / 1_000_000.0)
        else -> String.format("%,d", value)
    }

    fun formatCompact(value: Long): String = when {
        value >= 1_000_000L -> "${value / 1_000_000L}M"
        value >= 1_000L -> {
            val k = value / 1_000.0
            if (k % 1.0 == 0.0) "${k.toInt()}K" else String.format("%.1fK", k)
        }
        else -> value.toString()
    }
}

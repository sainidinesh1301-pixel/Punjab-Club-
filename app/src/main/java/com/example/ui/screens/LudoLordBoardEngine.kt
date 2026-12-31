package com.example.ui.screens

import androidx.compose.ui.geometry.Offset
import kotlin.random.Random

/**
 * Coordinates in 15x15 Ludo board grid space (col 0..14, row 0..14).
 * Seat indices:
 * 0 = Blue (Bottom-Left - Player 1 / You)
 * 1 = Red (Top-Left)
 * 2 = Green (Top-Right)
 * 3 = Yellow (Bottom-Right)
 */
object LudoLordBoardGeometry {

    val outerTrack: List<Pair<Int, Int>> = listOf(
        // 0..5: Left arm top row
        0 to 6, 1 to 6, 2 to 6, 3 to 6, 4 to 6, 5 to 6,
        // 6..11: Top arm left col
        6 to 5, 6 to 4, 6 to 3, 6 to 2, 6 to 1, 6 to 0,
        // 12: Top middle
        7 to 0,
        // 13..18: Top arm right col
        8 to 0, 8 to 1, 8 to 2, 8 to 3, 8 to 4, 8 to 5,
        // 19..24: Right arm top row
        9 to 6, 10 to 6, 11 to 6, 12 to 6, 13 to 6, 14 to 6,
        // 25: Right middle
        14 to 7,
        // 26..31: Right arm bottom row
        14 to 8, 13 to 8, 12 to 8, 11 to 8, 10 to 8, 9 to 8,
        // 32..37: Bottom arm right col
        8 to 9, 8 to 10, 8 to 11, 8 to 12, 8 to 13, 8 to 14,
        // 38: Bottom middle
        7 to 14,
        // 39..44: Bottom arm left col
        6 to 14, 6 to 13, 6 to 12, 6 to 11, 6 to 10, 6 to 9,
        // 45..50: Left arm bottom row
        5 to 8, 4 to 8, 3 to 8, 2 to 8, 1 to 8, 0 to 8,
        // 51: Left middle
        0 to 7
    )

    val startTrackIndexBySeat = intArrayOf(
        40, // Seat 0 Blue: (6,13)
        1,  // Seat 1 Red: (1,6)
        14, // Seat 2 Green: (8,1)
        27  // Seat 3 Yellow: (13,8)
    )

    val starTrackIndices = setOf(9, 22, 35, 48)
    val safeTrackIndices = setOf(1, 9, 14, 22, 27, 35, 40, 48)

    private val homeColumnBySeat: Array<List<Pair<Int, Int>>> = arrayOf(
        // Seat 0 Blue: up into center
        listOf(7 to 13, 7 to 12, 7 to 11, 7 to 10, 7 to 9),
        // Seat 1 Red: right into center
        listOf(1 to 7, 2 to 7, 3 to 7, 4 to 7, 5 to 7),
        // Seat 2 Green: down into center
        listOf(7 to 1, 7 to 2, 7 to 3, 7 to 4, 7 to 5),
        // Seat 3 Yellow: left into center
        listOf(13 to 7, 12 to 7, 11 to 7, 10 to 7, 9 to 7)
    )

    private val yardSlotsBySeat: Array<List<Offset>> = arrayOf(
        // Seat 0 Blue (cols 0..5, rows 9..14) -> center slots around (1.8,10.8), (4.2,10.8), (1.8,13.2), (4.2,13.2)
        listOf(Offset(1.8f, 10.8f), Offset(4.2f, 10.8f), Offset(1.8f, 13.2f), Offset(4.2f, 13.2f)),
        // Seat 1 Red (cols 0..5, rows 0..5)
        listOf(Offset(1.8f, 1.8f), Offset(4.2f, 1.8f), Offset(1.8f, 4.2f), Offset(4.2f, 4.2f)),
        // Seat 2 Green (cols 9..14, rows 0..5)
        listOf(Offset(10.8f, 1.8f), Offset(13.2f, 1.8f), Offset(10.8f, 4.2f), Offset(13.2f, 4.2f)),
        // Seat 3 Yellow (cols 9..14, rows 9..14)
        listOf(Offset(10.8f, 10.8f), Offset(13.2f, 10.8f), Offset(10.8f, 13.2f), Offset(13.2f, 13.2f))
    )

    private val finishSpotBySeat = arrayOf(
        Offset(7.5f, 8.3f), // Blue
        Offset(6.7f, 7.5f), // Red
        Offset(7.5f, 6.7f), // Green
        Offset(8.3f, 7.5f)  // Yellow
    )

    fun outerIndexFor(seat: Int, progress: Int): Int? {
        if (progress !in 0..50) return null
        return (startTrackIndexBySeat[seat] + progress) % 52
    }

    /**
     * Returns board cell center coordinates in 0f..15f grid units.
     */
    fun tokenGridPosition(seat: Int, tokenIndex: Int, progress: Int): Offset {
        return when {
            progress < 0 -> yardSlotsBySeat[seat][tokenIndex]
            progress <= 50 -> {
                val trackCell = outerTrack[(startTrackIndexBySeat[seat] + progress) % 52]
                Offset(trackCell.first + 0.5f, trackCell.second + 0.5f)
            }
            progress in 51..55 -> {
                val homeCell = homeColumnBySeat[seat][progress - 51]
                Offset(homeCell.first + 0.5f, homeCell.second + 0.5f)
            }
            else -> finishSpotBySeat[seat]
        }
    }
}

data class LudoLordMatchState(
    val playMode: LudoLordPlayMode = LudoLordPlayMode.ONLINE,
    val teamFormat: LudoLordTeamFormat = LudoLordTeamFormat.CLASSIC_4P,
    val activeSeats: List<Int> = listOf(0, 1, 2, 3),
    val humanSeats: Set<Int> = setOf(0),
    val tokenProgress: List<List<Int>> = List(4) { List(4) { -1 } }, // -1 = yard, 0..55 = board, 56 = home
    val currentTurnSeat: Int = 0,
    val diceValue: Int = 6,
    val awaitingRoll: Boolean = true,
    val awaitingMoveSelection: Boolean = false,
    val movableTokenIndices: List<Int> = emptyList(),
    val statusText: String = "Roll dice!",
    val winnerLabel: String? = null,
    val matchRewardCoins: Int = 350,
    val rollCount: Int = 0
)

object LudoLordRules {

    fun createMatch(
        playMode: LudoLordPlayMode,
        teamFormat: LudoLordTeamFormat,
        localPlayerCount: Int = 4
    ): LudoLordMatchState {
        val activeSeats = when {
            playMode == LudoLordPlayMode.LOCAL && localPlayerCount == 2 -> listOf(0, 2)
            playMode == LudoLordPlayMode.LOCAL && localPlayerCount == 3 -> listOf(0, 1, 2)
            teamFormat == LudoLordTeamFormat.DUEL_2P -> listOf(0, 2)
            else -> listOf(0, 1, 2, 3)
        }
        val humanSeats = when (playMode) {
            LudoLordPlayMode.LOCAL -> activeSeats.toSet()
            LudoLordPlayMode.ONLINE, LudoLordPlayMode.COMPUTER -> setOf(0)
        }
        // Start with 1 token already at start square (0) for fast fun action, 3 in yard (-1)
        val initialTokens = List(4) { seat ->
            if (seat in activeSeats) listOf(0, -1, -1, -1) else listOf(-1, -1, -1, -1)
        }
        val reward = when (playMode) {
            LudoLordPlayMode.ONLINE -> 500
            LudoLordPlayMode.COMPUTER -> 300
            LudoLordPlayMode.LOCAL -> 200
        }
        return LudoLordMatchState(
            playMode = playMode,
            teamFormat = teamFormat,
            activeSeats = activeSeats,
            humanSeats = humanSeats,
            tokenProgress = initialTokens,
            currentTurnSeat = activeSeats.first(),
            diceValue = 6,
            awaitingRoll = true,
            awaitingMoveSelection = false,
            movableTokenIndices = emptyList(),
            statusText = "Tap Dice to Roll!",
            winnerLabel = null,
            matchRewardCoins = reward
        )
    }

    fun movableTokensFor(progressList: List<Int>, dice: Int): List<Int> {
        return progressList.mapIndexedNotNull { idx, prog ->
            when {
                prog == -1 && dice == 6 -> idx
                prog in 0..55 && prog + dice <= 56 -> idx
                else -> null
            }
        }
    }

    fun areTeammates(seatA: Int, seatB: Int, teamFormat: LudoLordTeamFormat): Boolean {
        if (seatA == seatB) return true
        if (teamFormat != LudoLordTeamFormat.TEAM_UP_2V2) return false
        return (seatA % 2) == (seatB % 2) // 0 & 2 (Blue + Green) vs 1 & 3 (Red + Yellow)
    }

    fun chooseAiToken(state: LudoLordMatchState): Int {
        val seat = state.currentTurnSeat
        val dice = state.diceValue
        val movable = state.movableTokenIndices
        if (movable.isEmpty()) return -1
        if (movable.size == 1) return movable.first()

        // Priority 1: Finish home (progress + dice == 56)
        movable.firstOrNull { idx -> state.tokenProgress[seat][idx] + dice == 56 }?.let { return it }

        // Priority 2: Capture an opponent pawn
        movable.forEach { idx ->
            val curr = state.tokenProgress[seat][idx]
            if (curr >= 0) {
                val nextOuter = LudoLordBoardGeometry.outerIndexFor(seat, curr + dice)
                if (nextOuter != null && nextOuter !in LudoLordBoardGeometry.safeTrackIndices) {
                    val hitsEnemy = state.activeSeats.any { otherSeat ->
                        !areTeammates(seat, otherSeat, state.teamFormat) &&
                            state.tokenProgress[otherSeat].any { op ->
                                LudoLordBoardGeometry.outerIndexFor(otherSeat, op) == nextOuter
                            }
                    }
                    if (hitsEnemy) return idx
                }
            }
        }

        // Priority 3: Exit yard on 6
        if (dice == 6) {
            movable.firstOrNull { idx -> state.tokenProgress[seat][idx] == -1 }?.let { return it }
        }

        // Priority 4: Move the farthest-along safe pawn
        return movable.maxByOrNull { idx -> state.tokenProgress[seat][idx] } ?: movable.first()
    }

    fun nextSeat(activeSeats: List<Int>, currentSeat: Int): Int {
        val idx = activeSeats.indexOf(currentSeat)
        return if (idx == -1) activeSeats.first() else activeSeats[(idx + 1) % activeSeats.size]
    }

    fun rollDiceForTurn(
        state: LudoLordMatchState,
        seats: List<LudoLordSeatGuest>,
        forcedRoll: Int? = null
    ): Pair<LudoLordMatchState, Boolean> {
        val seat = state.currentTurnSeat
        val rolled = forcedRoll ?: Random.nextInt(1, 7)
        val movable = movableTokensFor(state.tokenProgress[seat], rolled)
        val playerName = seats.getOrNull(seat)?.name ?: "Player ${seat + 1}"

        if (movable.isEmpty()) {
            val next = nextSeat(state.activeSeats, seat)
            val nextName = seats.getOrNull(next)?.name ?: "Next"
            return state.copy(
                diceValue = rolled,
                awaitingRoll = true,
                awaitingMoveSelection = false,
                movableTokenIndices = emptyList(),
                currentTurnSeat = next,
                rollCount = state.rollCount + 1,
                statusText = "$playerName rolled $rolled (No move) • $nextName's turn"
            ) to (rolled == 6)
        }

        return state.copy(
            diceValue = rolled,
            awaitingRoll = false,
            awaitingMoveSelection = true,
            movableTokenIndices = movable,
            rollCount = state.rollCount + 1,
            statusText = "$playerName rolled $rolled! Tap glowing pawn"
        ) to (rolled == 6)
    }

    data class MoveOutcome(
        val nextState: LudoLordMatchState,
        val capturedEnemy: Boolean,
        val reachedHome: Boolean,
        val wonMatch: Boolean
    )

    fun applyTokenMove(
        state: LudoLordMatchState,
        tokenIndex: Int,
        seats: List<LudoLordSeatGuest>
    ): MoveOutcome {
        val seat = state.currentTurnSeat
        val currentProg = state.tokenProgress[seat][tokenIndex]
        val newProg = if (currentProg == -1) 0 else (currentProg + state.diceValue).coerceAtMost(56)

        val updatedAll = state.tokenProgress.map { it.toMutableList() }
        updatedAll[seat][tokenIndex] = newProg

        var captured = false
        val newOuter = LudoLordBoardGeometry.outerIndexFor(seat, newProg)
        if (newOuter != null && newOuter !in LudoLordBoardGeometry.safeTrackIndices) {
            state.activeSeats.forEach { otherSeat ->
                if (!areTeammates(seat, otherSeat, state.teamFormat)) {
                    for (opIdx in 0 until 4) {
                        val opOuter = LudoLordBoardGeometry.outerIndexFor(otherSeat, updatedAll[otherSeat][opIdx])
                        if (opOuter == newOuter) {
                            updatedAll[otherSeat][opIdx] = -1
                            captured = true
                        }
                    }
                }
            }
        }

        val reachedHome = newProg == 56
        val seatFinished = updatedAll[seat].all { it == 56 }
        val teamWon = if (state.teamFormat == LudoLordTeamFormat.TEAM_UP_2V2) {
            val teamSeats = state.activeSeats.filter { (it % 2) == (seat % 2) }
            teamSeats.all { ts -> updatedAll[ts].all { it == 56 } }
        } else {
            seatFinished
        }

        val playerName = seats.getOrNull(seat)?.name ?: "Player ${seat + 1}"
        if (teamWon) {
            val winTitle = if (state.teamFormat == LudoLordTeamFormat.TEAM_UP_2V2) {
                if (seat % 2 == 0) "Your Team (Blue + Green) Won!" else "Red + Yellow Team Won!"
            } else {
                "$playerName Won Ludo Lord!"
            }
            return MoveOutcome(
                nextState = state.copy(
                    tokenProgress = updatedAll,
                    awaitingRoll = false,
                    awaitingMoveSelection = false,
                    movableTokenIndices = emptyList(),
                    winnerLabel = winTitle,
                    statusText = winTitle
                ),
                capturedEnemy = captured,
                reachedHome = reachedHome,
                wonMatch = true
            )
        }

        val bonusRoll = state.diceValue == 6 || captured || reachedHome
        val nextTurn = if (bonusRoll) seat else nextSeat(state.activeSeats, seat)
        val nextName = seats.getOrNull(nextTurn)?.name ?: "Player"
        val status = when {
            captured -> "CUT! $playerName ko Bonus Roll mila!"
            reachedHome -> "HOME! $playerName ko Bonus Roll mila!"
            state.diceValue == 6 -> "SIX! $playerName ko Bonus Roll mila!"
            else -> "$nextName's turn — Roll Dice!"
        }

        return MoveOutcome(
            nextState = state.copy(
                tokenProgress = updatedAll,
                currentTurnSeat = nextTurn,
                awaitingRoll = true,
                awaitingMoveSelection = false,
                movableTokenIndices = emptyList(),
                statusText = status
            ),
            capturedEnemy = captured,
            reachedHome = reachedHome,
            wonMatch = false
        )
    }
}

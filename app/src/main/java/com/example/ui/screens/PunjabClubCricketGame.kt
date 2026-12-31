package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import kotlin.random.Random

private val CricketCountries = listOf(
    "India", "Pakistan", "Australia", "England",
    "New Zealand", "South Africa", "West Indies",
    "Sri Lanka", "Bangladesh", "Afghanistan",
    "Nepal", "UAE", "USA", "Canada", "Ireland",
    "Zimbabwe", "Netherlands", "Scotland",
    "Namibia", "Oman"
)

private val CricketBgDark = Color(0xFF071B46)
private val CricketAppBarBlue = Color(0xFF102D66)
private val CricketAmber = Color(0xFFFFC107)
private val CricketPitchGreen = Color(0xFF2E7D32)
private val CricketPitchGreenDark = Color(0xFF1B5E20)

/**
 * Full-screen interactive Punjab Club Cricket game matching the user's Flutter CricketApp spec:
 * - 20 international teams with Home / Opponent dropdown pickers (excluding duplicate selection)
 * - Home Playing XI roster (`Player 1`..`Player 11`)
 * - 2-innings 1-over chase:
 *   - Innings 1: Bowl (`🎯 Bowl — गेंद डालें`) while opponent bats (15% wicket chance or 0/1/2/3/4/6 runs)
 *   - Innings 2: Bat with 5 shot buttons (`🏏 1`, `🏏 2`, `🏏 3`, `🏏 4`, `🏏 6`) chasing Target
 * - Match summary, Play Again reset, edge-to-edge safe insets & BackHandler
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PunjabClubCricketOverlay(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var home by remember { mutableStateOf("India") }
    var away by remember { mutableStateOf("Australia") }
    var playing by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var runs by remember { mutableIntStateOf(0) }
    var wickets by remember { mutableIntStateOf(0) }
    var balls by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(0) }
    var opponentRuns by remember { mutableIntStateOf(0) }
    var innings by remember { mutableIntStateOf(1) }
    var message by remember { mutableStateOf("Start Match") }

    fun playerLabel(country: String, number: Int): String = "$country Player $number"

    fun startMatch() {
        playing = true
        finished = false
        innings = 1
        runs = 0
        wickets = 0
        balls = 0
        target = 0
        opponentRuns = 0
        message = "पहली पारी — गेंद डालें!"
    }

    fun computerBat() {
        if (!playing || finished || innings != 1) return
        balls += 1
        if (Random.nextInt(100) < 15) {
            wickets += 1
            message = "Bowled! विकेट!"
        } else {
            val scoreChoices = intArrayOf(0, 1, 1, 2, 3, 4, 6)
            val scored = scoreChoices[Random.nextInt(scoreChoices.size)]
            runs += scored
            message = "$away ने $scored रन बनाए"
        }
        if (balls >= 6 || wickets >= 10) {
            opponentRuns = runs
            target = runs + 1
            innings = 2
            runs = 0
            wickets = 0
            balls = 0
            message = "$home को $target रन चाहिए!"
        }
    }

    fun hit(shot: Int) {
        if (!playing || finished || innings != 2) return
        balls += 1
        val chance = Random.nextInt(100)
        if (chance < 12) {
            wickets += 1
            message = "OUT! विकेट गिर गया!"
        } else {
            val scored = if (chance < 30) 0 else shot
            runs += scored
            message = when (scored) {
                6 -> "SIX! छक्का!"
                4 -> "FOUR! चौका!"
                else -> "$scored रन!"
            }
        }
        if (innings == 2 && runs >= target) {
            finished = true
            message = "$home जीत गया!"
        } else if (balls >= 6 || wickets >= 10) {
            finished = true
            message = if (runs == opponentRuns) {
                "Match Draw!"
            } else {
                "$away जीत गया!"
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CricketBgDark)
            .testTag("punjab_club_cricket_screen")
    ) {
        // AppBar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CricketAppBarBlue)
                .padding(top = topInset + 6.dp, bottom = 8.dp, start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("cricket_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = CricketAmber
                )
            }
            Text(
                text = "Punjab Club Cricket",
                color = CricketAmber,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 19.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.SportsCricket,
                contentDescription = null,
                tint = CricketAmber,
                modifier = Modifier.size(22.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 18.dp,
                bottom = bottomInset + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "cricket_title") {
                Text(
                    text = "🏏 INTERNATIONAL CRICKET",
                    color = CricketAmber,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!playing) {
                item(key = "cricket_pickers") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CricketTeamPicker(
                            label = "आपकी टीम",
                            selected = home,
                            options = CricketCountries,
                            testTag = "cricket_home_picker",
                            onSelect = { v ->
                                home = v
                                if (away == home) {
                                    away = CricketCountries.first { it != home }
                                }
                            }
                        )
                        CricketTeamPicker(
                            label = "Opponent Team",
                            selected = away,
                            options = CricketCountries.filter { it != home },
                            testTag = "cricket_away_picker",
                            onSelect = { v -> away = v }
                        )
                    }
                }

                item(key = "cricket_playing_xi") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0E265B))
                            .border(1.dp, CricketAmber.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "$home की Playing XI",
                            color = CricketAmber,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        for (i in 1..11) {
                            Text(
                                text = "$i. ${playerLabel(home, i)}",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }

                item(key = "cricket_start_btn") {
                    Button(
                        onClick = ::startMatch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CricketAmber,
                            contentColor = CricketBgDark
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("cricket_start_match_btn")
                    ) {
                        Text(
                            text = "Start Match",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                item(key = "cricket_scoreboard") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(listOf(CricketPitchGreen, CricketPitchGreenDark))
                            )
                            .border(1.5.dp, CricketAmber.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$home  VS  $away",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "$runs / $wickets",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 42.sp,
                            modifier = Modifier.testTag("cricket_score_text")
                        )
                        Text(
                            text = "Overs: ${balls / 6}.${balls % 6}",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Innings: $innings",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontSize = 14.sp
                        )
                        if (innings == 2) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Target: $target",
                                color = CricketAmber,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                item(key = "cricket_message") {
                    Text(
                        text = message,
                        color = CricketAmber,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cricket_status_message")
                    )
                }

                if (!finished && innings == 1) {
                    item(key = "cricket_bowl_btn") {
                        Button(
                            onClick = ::computerBat,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CricketAmber,
                                contentColor = CricketBgDark
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("cricket_bowl_btn")
                        ) {
                            Text(
                                text = "🎯 Bowl — गेंद डालें",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.5.sp
                            )
                        }
                    }
                }

                if (!finished && innings == 2) {
                    item(key = "cricket_bat_shots") {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(1, 2, 3, 4, 6).forEach { shot ->
                                Button(
                                    onClick = { hit(shot) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CricketAmber,
                                        contentColor = CricketBgDark
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("cricket_hit_$shot")
                                ) {
                                    Text(
                                        text = "🏏 $shot",
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (finished) {
                    item(key = "cricket_play_again") {
                        Button(
                            onClick = { playing = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CricketAmber,
                                contentColor = CricketBgDark
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("cricket_play_again_btn")
                        ) {
                            Text(
                                text = "Play Again",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CricketTeamPicker(
    label: String,
    selected: String,
    options: List<String>,
    testTag: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = CricketAmber,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PureWhite)
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp)
                    .testTag(testTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selected,
                    color = CricketBgDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = "Select $label",
                    tint = CricketBgDark
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(PureWhite)
            ) {
                options.forEach { country ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = country,
                                color = CricketBgDark,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = if (country == selected) FontWeight.Black else FontWeight.Bold
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(country)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Custom Canvas stadium banner artwork for Punjab Club Cricket featured card.
 */
@Composable
fun PunjabClubCricketBannerArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF071B46), Color(0xFF102D66), Color(0xFF1B5E20))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Stadium pitch strip
            drawRoundRect(
                color = Color(0xFF2E7D32).copy(alpha = 0.55f),
                topLeft = Offset(w * 0.08f, h * 0.14f),
                size = Size(w * 0.84f, h * 0.72f),
                cornerRadius = CornerRadius(48f, 48f)
            )
            // White boundary ring
            drawRoundRect(
                color = Color.White.copy(alpha = 0.25f),
                topLeft = Offset(w * 0.12f, h * 0.20f),
                size = Size(w * 0.76f, h * 0.60f),
                cornerRadius = CornerRadius(40f, 40f),
                style = Stroke(width = 3f)
            )
            // Brown cricket pitch rectangle
            drawRoundRect(
                color = Color(0xFFD7A86E),
                topLeft = Offset(w * 0.36f, h * 0.30f),
                size = Size(w * 0.28f, h * 0.40f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // Crease lines
            drawLine(
                color = Color.White,
                start = Offset(w * 0.38f, h * 0.37f),
                end = Offset(w * 0.62f, h * 0.37f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color.White,
                start = Offset(w * 0.38f, h * 0.63f),
                end = Offset(w * 0.62f, h * 0.63f),
                strokeWidth = 3f
            )
            // Gold cricket stumps
            for (s in -1..1) {
                val sx = w * 0.50f + s * 10f
                drawLine(
                    color = Color(0xFFFFC107),
                    start = Offset(sx, h * 0.18f),
                    end = Offset(sx, h * 0.33f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
            // Red leather ball with seam
            drawCircle(
                color = Color(0xFFD32F2F),
                radius = 18f,
                center = Offset(w * 0.77f, h * 0.44f)
            )
            drawCircle(
                color = Color(0xFFFFCDD2),
                radius = 18f,
                center = Offset(w * 0.77f, h * 0.44f),
                style = Stroke(width = 2f)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(CricketAmber)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "20 TEAMS • 1 OVER",
                    color = CricketBgDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "🏏 INTERNATIONAL CRICKET",
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
    }
}

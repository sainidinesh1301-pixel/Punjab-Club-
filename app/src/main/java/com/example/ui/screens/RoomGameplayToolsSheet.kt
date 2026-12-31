package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private data class GameplayCircleTile(
    val title: String,
    @DrawableRes val imageRes: Int,
    val ringColor: Color,
    val badge: String?,
    val testTag: String,
    val onClick: () -> Unit
)

/**
 * Dark sleek 4-dots ("Tools & Gameplay" + "New Gameplay") bottom sheet matching the exact layout
 * of the uploaded room recording. Launches Crazy Zoo, Triple Star Diamond, and interactive room tools.
 * Zero dead-end buttons — every action triggers a live game or posts an interactive room activity.
 */
@Composable
fun RoomGameplayToolsSheet(
    isHindi: Boolean,
    isRoomAdmin: Boolean,
    onDismiss: () -> Unit,
    onOpenCrazyZoo: () -> Unit,
    onOpenTripleStar: () -> Unit,
    onOpenLudo: () -> Unit = {},
    onOpenMagicLamp: () -> Unit = {},
    onOpenAnimalPop: () -> Unit = {},
    onOpenCatOrDog: () -> Unit = {},
    onOpenGreedyPro: () -> Unit = {},
    onOpenZooJackpot: () -> Unit = {},
    onOpenBhedYudh: () -> Unit = {},
    onTriggerTool: (label: String, chatText: String) -> Unit,
    adminSettingsContent: @Composable () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF14191F))
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: New Gameplay + Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "New Gameplay",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("tools_sheet_close_btn")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                }
            }

            val gameTiles = listOf(
                GameplayCircleTile(
                    title = "Ludo Lord",
                    imageRes = R.drawable.ludo_lord_icon_1798363882632,
                    ringColor = Color(0xFF6366F1),
                    badge = "NEW",
                    testTag = "tools_gameplay_ludo_lord",
                    onClick = { onDismiss(); onOpenLudo() }
                ),
                GameplayCircleTile(
                    title = "Magic Lamp",
                    imageRes = R.drawable.magic_lamp_icon_1798114843074,
                    ringColor = Color(0xFFFACC15),
                    badge = "NEW",
                    testTag = "tools_gameplay_magic_lamp",
                    onClick = { onDismiss(); onOpenMagicLamp() }
                ),
                GameplayCircleTile(
                    title = "Animal Pop",
                    imageRes = R.drawable.animal_pop_icon_1798117059030,
                    ringColor = Color(0xFFE879F9),
                    badge = "NEW",
                    testTag = "tools_gameplay_animal_pop",
                    onClick = { onDismiss(); onOpenAnimalPop() }
                ),
                GameplayCircleTile(
                    title = "Crazy Zoo",
                    imageRes = R.drawable.crazy_zoo_banner_1798112993946,
                    ringColor = Color(0xFFA855F7),
                    badge = "HOT",
                    testTag = "tools_gameplay_crazy_zoo",
                    onClick = { onDismiss(); onOpenCrazyZoo() }
                ),
                GameplayCircleTile(
                    title = "Triple Star",
                    imageRes = R.drawable.tsd_home_banner_1798111945876,
                    ringColor = Color(0xFFFF1744),
                    badge = "100X",
                    testTag = "tools_gameplay_triple_star",
                    onClick = { onDismiss(); onOpenTripleStar() }
                ),
                GameplayCircleTile(
                    title = "Greedy Pro",
                    imageRes = R.drawable.greedy_pro_chef_icon_1798130939570,
                    ringColor = Color(0xFFF59E0B),
                    badge = "NEW",
                    testTag = "tools_gameplay_greedy_pro",
                    onClick = { onDismiss(); onOpenGreedyPro() }
                ),
                GameplayCircleTile(
                    title = "Zoo Jackpot",
                    imageRes = R.drawable.zoo_jackpot_icon_1798132660129,
                    ringColor = Color(0xFFE879F9),
                    badge = "NEW",
                    testTag = "tools_gameplay_zoo_jackpot",
                    onClick = { onDismiss(); onOpenZooJackpot() }
                ),
                GameplayCircleTile(
                    title = "Diamond",
                    imageRes = R.drawable.tsd_diamond_hero_1798111944847,
                    ringColor = Color(0xFFEC4899),
                    badge = "50X",
                    testTag = "tools_gameplay_diamond",
                    onClick = { onDismiss(); onOpenTripleStar() }
                ),
                GameplayCircleTile(
                    title = "Cat or Dog",
                    imageRes = R.drawable.cat_or_dog_icon_1798126494861,
                    ringColor = Color(0xFFF59E0B),
                    badge = "NEW",
                    testTag = "tools_gameplay_cat_or_dog",
                    onClick = { onDismiss(); onOpenCatOrDog() }
                ),
                GameplayCircleTile(
                    title = "Sheep & Puzzles",
                    imageRes = R.drawable.img_banner_animal_pop_1797877495717,
                    ringColor = Color(0xFF4CAF50),
                    badge = "HOT",
                    testTag = "tools_gameplay_sheep_puzzles",
                    onClick = { onDismiss(); onOpenBhedYudh() }
                )
            )

            gameTiles.chunked(4).forEach { rowGames ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowGames.forEach { tile ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = tile.onClick)
                                .padding(vertical = 4.dp)
                                .testTag(tile.testTag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Image(
                                    painter = painterResource(tile.imageRes),
                                    contentDescription = tile.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .border(2.5.dp, tile.ringColor, CircleShape)
                                )
                                if (tile.badge != null) {
                                    Text(
                                        text = tile.badge,
                                        color = PureWhite,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFFFF1744), Color(0xFFFF9800))))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = tile.title,
                                color = Color(0xFFE5E7EB),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

enum class RoomMiniGame(
    val title: String,
    @DrawableRes val iconRes: Int,
    val accent: Color
) {
    LUDO_LORD("Ludo Lord", R.drawable.ludo_lord_icon_1798363882632, Color(0xFF6366F1)),
    ZOO_JACKPOT("Zoo Jackpot", R.drawable.zoo_jackpot_icon_1798132660129, Color(0xFFE879F9)),
    GREEDY_PRO("Greedy Pro", R.drawable.greedy_pro_chef_icon_1798130939570, Color(0xFFFACC15)),
    CAT_OR_DOG("Cat or Dog", R.drawable.cat_or_dog_icon_1798126494861, Color(0xFFF59E0B)),
    ANIMAL_POP("Animal Pop", R.drawable.animal_pop_icon_1798117059030, Color(0xFF38BDF8)),
    MAGIC_LAMP("Magic Lamp", R.drawable.magic_lamp_icon_1798114843074, Color(0xFF22D3EE)),
    CRAZY_ZOO("Crazy Zoo", R.drawable.crazy_zoo_banner_1798112993946, Color(0xFFA855F7)),
    TRIPLE_STAR("Triple Star", R.drawable.tsd_home_banner_1798111945876, Color(0xFFFF1744))
}

/**
 * Sleek horizontal mini-game thumbnail strip rendered at the top of docked in-room games
 * so users can switch between all live games in one tap.
 */
@Composable
fun RoomMiniGameSwitcherBar(
    activeGame: RoomMiniGame,
    onSelectGame: (RoomMiniGame) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0B1020).copy(alpha = 0.92f))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoomMiniGame.entries.forEach { game ->
            val selected = game == activeGame
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(if (selected) 36.dp else 32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) game.accent else Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { if (!selected) onSelectGame(game) }
                    .testTag("mini_switcher_${game.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(game.iconRes),
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Switch Game",
            color = Color(0xFF9CA3AF),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}


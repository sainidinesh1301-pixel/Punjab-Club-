package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.ClubStrings
import com.example.data.GameItem
import com.example.data.GamesCatalog
import com.example.ui.ChatMessage
import com.example.ui.components.BhedYudhBannerArt
import com.example.ui.components.CarromBannerArt
import com.example.ui.components.CuteSheepSprite
import com.example.ui.components.DominoBannerArt
import com.example.ui.components.GlossyDieCanvas
import com.example.ui.components.GoldCoinIcon
import com.example.ui.components.UniformFeaturedGameCard
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MobileGreen
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueBadge
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.brandFontFamily
import kotlinx.coroutines.delay

private val LightBg = Color(0xFFFFFFFF)
private val LightDivider = Color(0xFFF0F1F5)
private val TextPrimary = Color(0xFF141824)
private val TextSecondary = Color(0xFF7B8191)
private val ActiveNavColor = Color(0xFF0A1A8A)
private val NavInactive = Color(0xFF6B7280)

@Composable
fun ClubLobbyScreen(
    isHindi: Boolean,
    playerName: String,
    selectedTab: Int,
    selectedCategory: String,
    searchQuery: String,
    activeGame: GameItem?,
    lastDiceRoll: Int,
    rollCount: Int,
    messages: List<ChatMessage>,
    onSetLanguage: (Boolean) -> Unit,
    onSelectTab: (Int) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenGame: (GameItem) -> Unit,
    onCloseGame: () -> Unit,
    onRollDice: () -> Unit,
    onSendMessage: (String) -> Unit,
    onLogout: () -> Unit,
    onBackToLudo: (() -> Unit)? = null,
    coins: Int = 1600,
    onOpenBonus: () -> Unit = {},
    onOpenLudoDirect: () -> Unit = {},
    onOpenBhedYudh: () -> Unit = {},
    onOpenLudoHub: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeLiveRoom by remember { mutableStateOf<LiveStreamCard?>(null) }
    var activeLiveBoardIsCustom by remember { mutableStateOf(false) }
    var activePartyRoom by remember { mutableStateOf<LiveStreamCard?>(null) }
    var showLiveRoomCreator by remember { mutableStateOf(false) }
    val createdPartyRooms = remember { mutableStateListOf<LiveStreamCard>() }
    val createdLiveBoards = remember { mutableStateListOf<LiveStreamCard>() }
    var showTripleStarGame by remember { mutableStateOf(false) }
    var showCrazyZooGame by remember { mutableStateOf(false) }
    var showMagicLampGame by remember { mutableStateOf(false) }
    var showAnimalPopGame by remember { mutableStateOf(false) }
    var showCatOrDogGame by remember { mutableStateOf(false) }
    var showGreedyProGame by remember { mutableStateOf(false) }
    var showZooJackpotGame by remember { mutableStateOf(false) }
    var showCricketGame by remember { mutableStateOf(false) }
    var lobbyToast by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val userProfile by UserProfileStore.observe(context).collectAsState()
    val myUserId = userProfile.userId.ifBlank { OWNER_USER_ID }
    val myDisplayName = userProfile.nickname.ifBlank { playerName.ifBlank { "P R Saini" } }

    LaunchedEffect(lobbyToast) {
        if (lobbyToast != null) {
            delay(2200L)
            lobbyToast = null
        }
    }

    fun openMyRoomAndInviteFriend(friend: SavedFriendEntry) {
        val targetRoomId = "my_room_$myUserId"
        val targetRoomTitle = "$myDisplayName Room"
        val myRoom = LiveStreamCard(
            id = targetRoomId,
            hostName = myDisplayName,
            roomTitle = targetRoomTitle,
            viewerCount = 1,
            coverRes = R.drawable.img_punjab_club_sher_hero,
            avatarRes = userProfile.avatarRes
        )
        activePartyRoom = myRoom
        IdInviteStore.inviteFriendToRoom(
            context = context,
            roomId = targetRoomId,
            roomTitle = targetRoomTitle,
            friend = friend
        )
    }

    BackHandler(onBack = {
        when {
            showCricketGame -> showCricketGame = false
            showZooJackpotGame -> showZooJackpotGame = false
            showGreedyProGame -> showGreedyProGame = false
            showCatOrDogGame -> showCatOrDogGame = false
            showAnimalPopGame -> showAnimalPopGame = false
            showMagicLampGame -> showMagicLampGame = false
            showCrazyZooGame -> showCrazyZooGame = false
            showTripleStarGame -> showTripleStarGame = false
            showLiveRoomCreator -> showLiveRoomCreator = false
            activePartyRoom != null -> activePartyRoom = null
            activeLiveRoom != null -> {
                activeLiveRoom = null
                activeLiveBoardIsCustom = false
            }
            activeGame != null -> onCloseGame()
            selectedTab != 0 -> onSelectTab(0)
            onBackToLudo != null -> onBackToLudo()
            else -> onLogout()
        }
    })

    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var searchOpen by remember { mutableStateOf(false) }
    var followedCreatorIds by remember { mutableStateOf(emptySet<String>()) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    val isReelsTab = selectedTab == 1
    val isLiveTab = selectedTab == 2
    val isMessagesTab = selectedTab == 3
    val isMeTab = selectedTab == 4
    val hagoBlue = Color(0xFF1A8CFF)

    val currentPartyRoom = activePartyRoom
    if (currentPartyRoom != null) {
        PartyRoom8SeatScreen(
            room = currentPartyRoom,
            playerName = playerName,
            isHindi = isHindi,
            onBack = { activePartyRoom = null },
            modifier = modifier
        )
        return
    }

    val currentLiveRoom = activeLiveRoom
    if (currentLiveRoom != null) {
        LiveRoomScreen(
            stream = currentLiveRoom,
            playerName = playerName,
            isHindi = isHindi,
            onBack = {
                activeLiveRoom = null
                activeLiveBoardIsCustom = false
            },
            initialIsPkActive = !activeLiveBoardIsCustom,
            showSeatsOverlay = activeLiveBoardIsCustom,
            modifier = modifier
        )
        return
    }

    if (showLiveRoomCreator) {
        LiveChatRoomCreatorScreen(
            isHindi = isHindi,
            onBack = { showLiveRoomCreator = false },
            onLaunchRoom = { boardName, isLiveBoard, _ ->
                val cleanHost = playerName.ifBlank { "You" }
                if (isLiveBoard) {
                    val createdBoard = LiveStreamCard(
                        id = "custom_live_board_${System.currentTimeMillis()}",
                        hostName = cleanHost,
                        roomTitle = boardName,
                        viewerCount = 1,
                        coverRes = R.drawable.img_punjab_club_sher_hero,
                        avatarRes = R.drawable.img_player_avatar_1797738287552
                    )
                    createdLiveBoards.add(0, createdBoard)
                    activeLiveBoardIsCustom = true
                    showLiveRoomCreator = false
                    activeLiveRoom = createdBoard
                } else {
                    val createdRoom = LiveStreamCard(
                        id = "custom_chat_room_${System.currentTimeMillis()}",
                        hostName = cleanHost,
                        roomTitle = boardName,
                        viewerCount = 1,
                        coverRes = R.drawable.img_punjab_club_sher_hero,
                        avatarRes = R.drawable.img_player_avatar_1797738287552
                    )
                    createdPartyRooms.add(0, createdRoom)
                    showLiveRoomCreator = false
                    activePartyRoom = createdRoom
                }
            },
            modifier = modifier
        )
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LightBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column(modifier = Modifier.background(LightBg)) {
                HorizontalDivider(color = LightDivider, thickness = 1.dp)
                NavigationBar(
                    containerColor = LightBg,
                    tonalElevation = 0.dp
                ) {
                    val navItems = listOf(
                        Triple(0, if (isHindi) "होम" else "Home", Icons.Rounded.SportsEsports to Icons.Outlined.SportsEsports),
                        Triple(1, if (isHindi) "खोजें" else "Discover", Icons.Rounded.Explore to Icons.Outlined.Explore),
                        Triple(2, if (isHindi) "लाइव" else "Live", Icons.Rounded.Videocam to Icons.Rounded.Videocam),
                        Triple(3, if (isHindi) "संदेश" else "Messages", Icons.Rounded.ChatBubble to Icons.Outlined.ChatBubbleOutline),
                        Triple(4, if (isHindi) "मैं" else "Me", Icons.Rounded.Person to Icons.Outlined.PersonOutline)
                    )
                    navItems.forEach { (idx, label, icons) ->
                        val selected = selectedTab == idx
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onSelectTab(idx) },
                            icon = {
                                when {
                                    idx == 1 && selected -> {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(hagoBlue),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Explore,
                                                contentDescription = label,
                                                tint = PureWhite,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    idx == 3 && messages.isNotEmpty() -> {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = Color(0xFFE53935)) {
                                                    Text("${messages.size}", color = PureWhite, fontSize = 10.sp)
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) icons.first else icons.second,
                                                contentDescription = label
                                            )
                                        }
                                    }
                                    else -> {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    }
                                }
                            },
                            label = {
                                Text(
                                    text = label,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = if (idx == 1) hagoBlue else ActiveNavColor,
                                selectedTextColor = if (idx == 1) TextPrimary else ActiveNavColor,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = NavInactive,
                                unselectedTextColor = NavInactive
                            ),
                            modifier = Modifier.testTag("lobby_nav_$idx")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightBg)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            if (!isReelsTab && !isLiveTab && !isMessagesTab && !isMeTab) {
            // Crisp white Top Header (matches Hago recording top bar!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LightBg)
                    .padding(top = topInset + 10.dp, bottom = 8.dp, start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (searchOpen) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = if (isHindi) "गेम खोजें..." else "Search games...",
                                fontFamily = fontFamily,
                                fontSize = 14.sp
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(30.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ActiveNavColor,
                            unfocusedBorderColor = Color(0xFFD5D9E4),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Color(0xFFF5F6FA),
                            unfocusedContainerColor = Color(0xFFF5F6FA)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("games_search_input")
                    )
                    IconButton(
                        onClick = {
                            searchOpen = false
                            onSearchChange("")
                        }
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close search", tint = TextPrimary)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "PUNJAB CLUB",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 23.sp,
                            letterSpacing = 0.5.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ClubYellow)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Shared 1600 coins pill (same exact coins shown inside Ludo Chat Room!)
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .clickable(onClick = onOpenBonus)
                                .testTag("punjab_home_coins_pill"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFF0A1A8A))
                                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GoldCoinIcon(size = 18.dp)
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "$coins",
                                    color = ClubYellow,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                searchOpen = true
                                if (selectedTab != 0 && selectedTab != 1) onSelectTab(0)
                            },
                            modifier = Modifier.testTag("top_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = TextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = LightDivider, thickness = 1.dp)
            }

            when (selectedTab) {
                0 -> HagoStyleHomeFeed(
                    isHindi = isHindi,
                    searchQuery = searchQuery,
                    onOpenGame = { game ->
                        if (game.name.equals("Punjab Club Cricket", ignoreCase = true)) {
                            showCricketGame = true
                        } else {
                            onOpenGame(game)
                        }
                    },
                    onOpenLudoDirect = onOpenLudoDirect,
                    onOpenBhedYudh = onOpenBhedYudh,
                    onOpenLudoHub = onOpenLudoHub,
                    onOpenTripleStar = { showTripleStarGame = true },
                    onOpenCrazyZoo = { showCrazyZooGame = true },
                    onOpenMagicLamp = { showMagicLampGame = true },
                    onOpenAnimalPop = { showAnimalPopGame = true },
                    onOpenCatOrDog = { showCatOrDogGame = true },
                    onOpenGreedyPro = { showGreedyProGame = true },
                    onOpenZooJackpot = { showZooJackpotGame = true },
                    onOpenCricket = { showCricketGame = true },
                    onSeeAll = { onSelectTab(1) },
                    modifier = Modifier.weight(1f)
                )
                1 -> FollowingScreen(
                    isHindi = isHindi,
                    followedIds = followedCreatorIds,
                    onToggleFollow = { creatorId ->
                        followedCreatorIds = if (creatorId in followedCreatorIds) {
                            followedCreatorIds - creatorId
                        } else {
                            followedCreatorIds + creatorId
                        }
                    },
                    onOpenCreatePost = { showCreatePostDialog = true },
                    modifier = Modifier.weight(1f)
                )
                2 -> LiveGridScreen(
                    isHindi = isHindi,
                    playerName = playerName,
                    onOpenRoom = { stream ->
                        activeLiveBoardIsCustom = stream.id.startsWith("custom_live_board_")
                        activeLiveRoom = stream
                    },
                    onOpenCreator = { showLiveRoomCreator = true },
                    extraLiveStreams = createdLiveBoards,
                    partyTabContent = {
                        PartyRoomsGridScreen(
                            isHindi = isHindi,
                            onOpenRoom = { stream -> activePartyRoom = stream },
                            extraPartyRooms = createdPartyRooms,
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                3 -> MessagesMainHubScreen(
                    isHindi = isHindi,
                    playerName = playerName,
                    onOpenPartyRoom = { stream -> activePartyRoom = stream },
                    onInviteFriendToRoom = { friend -> openMyRoomAndInviteFriend(friend) },
                    modifier = Modifier.weight(1f)
                )
                else -> MeProfileHubScreen(
                    isHindi = isHindi,
                    playerName = playerName,
                    onSetLanguage = onSetLanguage,
                    onLogout = onLogout,
                    onBack = { onSelectTab(0) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showCreatePostDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePostDialog = false },
            containerColor = Color(0xFF16192B),
            title = {
                Text(
                    text = if (isHindi) "नया वीडियो डालें" else "Create Video",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (isHindi) {
                        "अपनी डांस या होली रील शेयर करें — आपके फॉलोअर्स को यह Following पेज पर दिखेगी!"
                    } else {
                        "Share a dance or Holi reel with your followers on the Following page!"
                    },
                    color = PureWhite.copy(alpha = 0.85f),
                    fontFamily = fontFamily,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreatePostDialog = false
                        onSelectTab(1)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF2E63),
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("create_post_go_following")
                ) {
                    Text(
                        text = if (isHindi) "Following देखें" else "Open Following",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCreatePostDialog = false },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("create_post_close")
                ) {
                    Text(
                        text = if (isHindi) "बंद करें" else "Close",
                        color = ClubYellow,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    if (activeGame != null &&
        !activeGame.name.equals("KNIFE HIT", ignoreCase = true) &&
        !activeGame.name.equals("Hotel Manager", ignoreCase = true) &&
        !activeGame.name.equals("Fruit Tile Match VS", ignoreCase = true) &&
        !activeGame.name.equals("Animal Pop", ignoreCase = true) &&
        !activeGame.name.equals("Dominoes", ignoreCase = true) &&
        !activeGame.name.equals("Carrom", ignoreCase = true) &&
        !activeGame.name.equals("Cat Merge", ignoreCase = true)
    ) {
        GameQuickPlayDialog(
            game = activeGame,
            isHindi = isHindi,
            lastDiceRoll = lastDiceRoll,
            rollCount = rollCount,
            onRollDice = onRollDice,
            onDismiss = onCloseGame
        )
    }
    if (showTripleStarGame) {
        TripleStarDiamondGameOverlay(
            onClose = { showTripleStarGame = false }
        )
    }
    if (showCrazyZooGame) {
        CrazyZooGameOverlay(
            playerName = playerName,
            dockedInRoom = false,
            onClose = { showCrazyZooGame = false }
        )
    }
    if (showMagicLampGame) {
        MagicLampGameOverlay(
            dockedInRoom = false,
            onClose = { showMagicLampGame = false }
        )
    }
    if (showAnimalPopGame) {
        AnimalPopGameOverlay(
            playerName = playerName,
            dockedInRoom = false,
            onClose = { showAnimalPopGame = false }
        )
    }
    if (showCatOrDogGame) {
        CatOrDogGameOverlay(
            playerName = playerName,
            dockedInRoom = false,
            onClose = { showCatOrDogGame = false }
        )
    }
    if (showGreedyProGame) {
        GreedyProGameOverlay(
            playerName = playerName,
            dockedInRoom = false,
            onClose = { showGreedyProGame = false }
        )
    }
    if (showZooJackpotGame) {
        ZooJackpotGameOverlay(
            playerName = playerName,
            dockedInRoom = false,
            onClose = { showZooJackpotGame = false }
        )
    }
    if (showCricketGame) {
        PunjabClubCricketOverlay(
            onClose = { showCricketGame = false }
        )
    }

    AnimatedVisibility(
        visible = lobbyToast != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = topInset + 14.dp)
            .zIndex(98f)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(Color(0xFF0A1A8A).copy(alpha = 0.95f))
                .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(
                text = lobbyToast.orEmpty(),
                color = PureWhite,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
    }
}

@Composable
private fun HagoStyleHomeFeed(
    isHindi: Boolean,
    searchQuery: String,
    onOpenGame: (GameItem) -> Unit,
    onOpenLudoDirect: () -> Unit,
    onOpenBhedYudh: () -> Unit,
    onOpenLudoHub: () -> Unit,
    onOpenTripleStar: () -> Unit,
    onOpenCrazyZoo: () -> Unit,
    onOpenMagicLamp: () -> Unit,
    onOpenAnimalPop: () -> Unit,
    onOpenCatOrDog: () -> Unit,
    onOpenGreedyPro: () -> Unit,
    onOpenZooJackpot: () -> Unit,
    onOpenCricket: () -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    val cleanQuery = searchQuery.trim().lowercase()

    if (cleanQuery.isNotEmpty()) {
        val matches = GamesCatalog.allGames.filter { g ->
            g.name.lowercase().contains(cleanQuery) ||
                g.hindiName.lowercase().contains(cleanQuery) ||
                g.desc.lowercase().contains(cleanQuery)
        }
        LazyColumn(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (matches.isEmpty()) {
                item {
                    Text(
                        text = if (isHindi) "कोई गेम नहीं मिला" else "No matching games found",
                        color = TextSecondary,
                        fontFamily = fontFamily,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    )
                }
            } else {
                val rows = matches.chunked(3)
                items(rows.size) { idx ->
                    ThreeColumnGameRow(rows[idx], isHindi, false, onOpenGame)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. RECENTLY PLAYED (Horizontal row of mini rounded squares)
        item(key = "sec_recent") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(top = 14.dp)
            ) {
                SectionHeadingRow(
                    title = if (isHindi) "हाल ही में खेले गए" else "RECENTLY PLAYED",
                    isHindi = isHindi,
                    showArrow = false,
                    onClick = null
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(GamesCatalog.gamesInCategory("Recently Played"), key = { it.id }) { game ->
                        RecentMiniTile(game = game, isHindi = isHindi, onClick = { onOpenGame(game) })
                    }
                }
            }
        }

        // 2..10 Exact Hago-order 3-column sections!
        val sections = listOf(
            "Hot Games" to ("HOT GAMES" to false),
            "Crystal Game" to ("Crystal Game" to true), // Circular glossy badges!
            "Editor's Choice" to ("EDITORS' CHOICE" to false),
            "Forest Treasure" to ("Games of Forest Treasure Exploration" to false),
            "Everyone's Playing" to ("Everyone's Playing" to false),
            "Girls' Favorites" to ("Girls' Favorites" to false),
            "Boys' Favorites" to ("Boys' Favorites" to false),
            "Top Rated" to ("Top Rated" to false),
            "More Games" to ("MORE GAMES" to false)
        )

        sections.forEach { (categoryKey, meta) ->
            val heading = if (isHindi) GamesCatalog.categoryLabel(categoryKey, true) else meta.first
            val isCircular = meta.second
            val games = GamesCatalog.gamesInCategory(categoryKey)
            val showArrow = categoryKey == "More Games"

            item(key = "heading_$categoryKey") {
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    SectionHeadingRow(
                        title = heading,
                        isHindi = isHindi,
                        showArrow = showArrow,
                        onClick = if (showArrow) onSeeAll else null
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Featured LUDO & BHED YUDH cards side-by-side right at the top of HOT GAMES!
            if (categoryKey == "Hot Games") {
                item(key = "featured_hot_cards") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // 00000. ZOO JACKPOT (5x3 neon animal jackpot cabinet playable inside Room 4-dots & outside!)
                            UniformFeaturedGameCard(
                                title = "ZOO JACKPOT",
                                subtitle = if (isHindi) "5×3 नियॉन स्लॉट्स • WILD • फ्री डायमंड" else "5×3 Neon Slots • WILD • Free Diamonds",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF4C1D95),
                                footerColorEnd = Color(0xFFDB2777),
                                testTag = "hot_games_zoo_jackpot_card",
                                onClick = onOpenZooJackpot,
                                bannerContent = { ZooJackpotBannerArt() }
                            )

                            // 0000. GREEDY PRO (same 8-food ferris wheel playable inside Room 4-dots & outside!)
                            UniformFeaturedGameCard(
                                title = "GREEDY PRO",
                                subtitle = if (isHindi) "8-फूड व्हील • 1:45 • फ्री डायमंड" else "8-Food Wheel • 1:45 • Free Diamonds",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFFB45309),
                                footerColorEnd = Color(0xFFDC2626),
                                testTag = "hot_games_greedy_pro_card",
                                onClick = onOpenGreedyPro,
                                bannerContent = { GreedyProBannerArt() }
                            )

                            // 000. CAT or DOG (same unlocked boxing duel playable inside Room 4-dots & outside!)
                            UniformFeaturedGameCard(
                                title = "CAT or DOG",
                                subtitle = if (isHindi) "बॉक्सिंग मुकाबला • ×2 • बिल्कुल फ्री" else "Boxing Duel • ×2 • Unlocked Free",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF0C4A6E),
                                footerColorEnd = Color(0xFFB45309),
                                testTag = "hot_games_cat_or_dog_card",
                                onClick = onOpenCatOrDog,
                                bannerContent = { CatOrDogBannerArt() }
                            )

                            // 00. ANIMAL POP (same 7x7 cascade game playable inside Room 4-dots & outside!)
                            UniformFeaturedGameCard(
                                title = "ANIMAL POP",
                                subtitle = if (isHindi) "7×7 कैस्केड • WILD • फ्री डायमंड" else "7×7 Cascade • WILD • Free Diamonds",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF2E1065),
                                footerColorEnd = Color(0xFF0284C7),
                                testTag = "hot_games_animal_pop_card",
                                onClick = onOpenAnimalPop,
                                bannerContent = { AnimalPopBannerArt() }
                            )

                            // 0. MAGIC LAMP (same 5x3 palace game playable inside Room 4-dots & outside!)
                            UniformFeaturedGameCard(
                                title = "MAGIC LAMP",
                                subtitle = if (isHindi) "5×3 महल स्पिन • WILD • फ्री डायमंड" else "5×3 Palace Spin • WILD • Free Diamonds",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF1E1B4B),
                                footerColorEnd = Color(0xFFB45309),
                                testTag = "hot_games_magic_lamp_card",
                                onClick = onOpenMagicLamp,
                                bannerContent = { MagicLampBannerArt() }
                            )

                            // 0A. CRAZY ZOO (same 8-animal game playable inside Room 4-dots & outside!)
                            UniformFeaturedGameCard(
                                title = "CRAZY ZOO",
                                subtitle = if (isHindi) "8 जानवर • 1:5 से 1:45 • फ्री डायमंड" else "8 Animals • 1:5 to 1:45 • Free Diamonds",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF4C1D95),
                                footerColorEnd = Color(0xFFEC4899),
                                testTag = "hot_games_crazy_zoo_card",
                                onClick = onOpenCrazyZoo,
                                bannerContent = { CrazyZooBannerArt() }
                            )

                            // 0B. TRIPLE STAR DIAMOND (same game playable inside Room 4-dots & outside!)
                            UniformFeaturedGameCard(
                                title = "TRIPLE STAR DIAMOND",
                                subtitle = if (isHindi) "3-रील स्पिन • 100X • फ्री कॉइन्स" else "3-Reel Spin • 100X • Free Coins",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF880E4F),
                                footerColorEnd = Color(0xFFD97706),
                                testTag = "hot_games_triple_star_card",
                                onClick = onOpenTripleStar,
                                bannerContent = { TripleStarDiamondBannerArt() }
                            )

                            // 1. LUDO LORD (Unified Ludo Lord experience)
                            UniformFeaturedGameCard(
                                title = "LUDO LORD",
                                subtitle = if (isHindi) "ऑनलाइन • लोकल • कंप्यूटर • लकी व्हील" else "Online • Local • Computer • Lucky Wheel",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF1E1B4B),
                                footerColorEnd = Color(0xFF4338CA),
                                testTag = "hot_games_ludo_lord_card",
                                onClick = onOpenLudoDirect,
                                bannerResId = R.drawable.ludo_lord_banner_1798363882004
                            )

                            // 2. BHED YUDH
                            UniformFeaturedGameCard(
                                title = "BHED YUDH",
                                subtitle = if (isHindi) "5 लेन जंग • 20,100 लाइव" else "5-Lane Battle • 20,100 Live",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF1B5E20),
                                footerColorEnd = Color(0xFF2E7D32),
                                testTag = "hot_games_bhed_yudh_card",
                                onClick = onOpenBhedYudh,
                                bannerContent = { BhedYudhBannerArt() }
                            )

                            // 3. ANIMAL POP
                            UniformFeaturedGameCard(
                                title = "ANIMAL POP",
                                subtitle = if (isHindi) "6×6 स्पिन • WILD • जीत" else "6×6 SPIN • WILD • Total Win",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF312E81),
                                footerColorEnd = Color(0xFF1D4ED8),
                                testTag = "hot_games_animal_pop_card",
                                onClick = {
                                    GamesCatalog.allGames.find {
                                        it.name.equals("Animal Pop", ignoreCase = true)
                                    }?.let(onOpenGame)
                                },
                                bannerResId = R.drawable.img_banner_animal_pop_1797877495717
                            )

                            // 4. CAT MERGE (Pure fun — NO money, NO coins, NO withdraw!)
                            UniformFeaturedGameCard(
                                title = if (isHindi) "CAT MERGE • बिल्ली मिलाओ" else "CAT MERGE",
                                subtitle = if (isHindi) "LV1 + LV1 = LV2 • सिर्फ मजे के लिए" else "LV1 + LV1 = LV2 • Just for Fun",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF9F1239),
                                footerColorEnd = Color(0xFFDB2777),
                                testTag = "hot_games_cat_merge_card",
                                onClick = {
                                    GamesCatalog.allGames.find {
                                        it.name.equals("Cat Merge", ignoreCase = true)
                                    }?.let(onOpenGame)
                                },
                                bannerResId = R.drawable.img_banner_cat_merge_1797877495493
                            )

                            // 5. KNIFE HIT
                            UniformFeaturedGameCard(
                                title = "KNIFE HIT",
                                subtitle = if (isHindi) "सोलो मोड • निशाना लगाओ" else "Solo Mode • Boss Fight",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF7F1D1D),
                                footerColorEnd = Color(0xFFC2410C),
                                testTag = "hot_games_knife_hit_card",
                                onClick = {
                                    GamesCatalog.allGames.find {
                                        it.name.equals("KNIFE HIT", ignoreCase = true)
                                    }?.let(onOpenGame)
                                },
                                bannerResId = R.drawable.img_banner_knife_hit_1797877496553
                            )

                            // 6. HOTEL MANAGER
                            UniformFeaturedGameCard(
                                title = "HOTEL MANAGER",
                                subtitle = if (isHindi) "बेलबॉय • कमरे साफ करो" else "Bellboy • Clean Rooms",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF0D47A1),
                                footerColorEnd = Color(0xFF1565C0),
                                testTag = "hot_games_hotel_card",
                                onClick = {
                                    GamesCatalog.allGames.find {
                                        it.name.equals("Hotel Manager", ignoreCase = true)
                                    }?.let(onOpenGame)
                                },
                                bannerResId = R.drawable.img_banner_hotel_manager_1797877496398
                            )

                            // 7. FRUIT TILE MATCH
                            UniformFeaturedGameCard(
                                title = "FRUIT TILE MATCH",
                                subtitle = if (isHindi) "1v1 फल मैच • 7 स्लॉट" else "1v1 Fruit Match • 7 Slots",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF14532D),
                                footerColorEnd = Color(0xFF15803D),
                                testTag = "hot_games_fruit_match_card",
                                onClick = {
                                    GamesCatalog.allGames.find {
                                        it.name.equals("Fruit Tile Match VS", ignoreCase = true)
                                    }?.let(onOpenGame)
                                },
                                bannerResId = R.drawable.img_banner_fruit_match_1797877496613
                            )

                            // 8. CARROM PARTY ROOM
                            UniformFeaturedGameCard(
                                title = "CARROM PARTY ROOM",
                                subtitle = if (isHindi) "8 सीट • Queen +50 • खेलो" else "8 Seats • Queen +50 • Party",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF0B328A),
                                footerColorEnd = Color(0xFF6B3A1B),
                                testTag = "hot_games_carrom_card",
                                onClick = {
                                    GamesCatalog.allGames.find {
                                        it.name.equals("Carrom", ignoreCase = true)
                                    }?.let(onOpenGame)
                                },
                                bannerContent = { CarromBannerArt() }
                            )

                            // 9. DOMINO 4 PLAYER
                            UniformFeaturedGameCard(
                                title = "DOMINO 4 PLAYER",
                                subtitle = if (isHindi) "4 प्लेयर • BET: 4K • 16K POT" else "4 Players • BET: 4K • 16K POT",
                                isHindi = isHindi,
                                footerColorStart = Color(0xFF004D30),
                                footerColorEnd = Color(0xFF007A4D),
                                testTag = "hot_games_domino_card",
                                onClick = {
                                    GamesCatalog.allGames.find {
                                        it.name.equals("Dominoes", ignoreCase = true)
                                    }?.let(onOpenGame)
                                },
                                bannerContent = { DominoBannerArt() }
                            )

                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            val gridGames = if (categoryKey == "Hot Games") games.filterNot { it.id == "ludo_lord_hot" } else games
            val rows = gridGames.chunked(3)
            items(rows.size, key = { "row_${categoryKey}_$it" }) { rowIdx ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    ThreeColumnGameRow(
                        games = rows[rowIdx],
                        isHindi = isHindi,
                        circular = isCircular,
                        onOpenGame = onOpenGame
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeadingRow(
    title: String,
    isHindi: Boolean,
    showArrow: Boolean,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = TextPrimary,
            fontFamily = brandFontFamily(isHindi),
            fontWeight = FontWeight.Black,
            fontSize = 19.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (showArrow) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0F1F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = "See all",
                    tint = TextSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentMiniTile(
    game: GameItem,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(74.dp)
            .clickable(onClick = onClick)
            .testTag("recent_game_${game.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameIconArtwork(
            game = game,
            circular = false,
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(16.dp))
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = game.displayName(isHindi),
            color = TextPrimary,
            fontFamily = brandFontFamily(isHindi),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ThreeColumnGameRow(
    games: List<GameItem>,
    isHindi: Boolean,
    circular: Boolean,
    onOpenGame: (GameItem) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        games.forEach { game ->
            HagoGameTile(
                game = game,
                isHindi = isHindi,
                circular = circular,
                onClick = { onOpenGame(game) },
                modifier = Modifier.weight(1f)
            )
        }
        repeat(3 - games.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun HagoGameTile(
    game: GameItem,
    isHindi: Boolean,
    circular: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("game_tile_${game.id}"),
        horizontalAlignment = if (circular) Alignment.CenterHorizontally else Alignment.Start
    ) {
        GameIconArtwork(
            game = game,
            circular = circular,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(if (circular) CircleShape else RoundedCornerShape(16.dp))
                .then(
                    if (circular) Modifier.border(3.dp, game.pastelColor.copy(alpha = 0.85f), CircleShape)
                    else Modifier
                )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = game.displayName(isHindi),
            color = TextPrimary,
            fontFamily = brandFontFamily(isHindi),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (circular) TextAlign.Center else TextAlign.Start
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 1.dp)
        ) {
            Text(
                text = game.players,
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.Rounded.People,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

@Composable
private fun GameIconArtwork(
    game: GameItem,
    circular: Boolean,
    modifier: Modifier = Modifier
) {
    val base = game.pastelColor
    val darker = Color(
        red = (base.red * 0.78f).coerceIn(0f, 1f),
        green = (base.green * 0.78f).coerceIn(0f, 1f),
        blue = (base.blue * 0.78f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val lighter = Color(
        red = (base.red + (1f - base.red) * 0.45f).coerceIn(0f, 1f),
        green = (base.green + (1f - base.green) * 0.45f).coerceIn(0f, 1f),
        blue = (base.blue + (1f - base.blue) * 0.45f).coerceIn(0f, 1f),
        alpha = 1f
    )

    Box(
        modifier = modifier.background(
            Brush.linearGradient(colors = listOf(lighter, base, darker))
        ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle glossy top highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(if (circular) 56.dp else 50.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = game.iconVector,
                contentDescription = game.name,
                tint = Color(0xFF0A1A8A),
                modifier = Modifier.size(if (circular) 32.dp else 28.dp)
            )
        }
    }
}

@Composable
private fun DiscoverGamesTab(
    isHindi: Boolean,
    selectedCategory: String,
    searchQuery: String,
    lastDiceRoll: Int,
    rollCount: Int,
    onSelectCategory: (String) -> Unit,
    onOpenGame: (GameItem) -> Unit,
    onRollDice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    val allChips = listOf("All") + GamesCatalog.categories
    val cleanQuery = searchQuery.trim().lowercase()
    val filtered = GamesCatalog.allGames.filter { g ->
        val catOk = selectedCategory == "All" || g.category == selectedCategory
        val qOk = cleanQuery.isEmpty() ||
            g.name.lowercase().contains(cleanQuery) ||
            g.hindiName.lowercase().contains(cleanQuery) ||
            g.desc.lowercase().contains(cleanQuery)
        catOk && qOk
    }
    val rotation by animateFloatAsState(
        targetValue = rollCount * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "discover_dice"
    )

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "discover_dice_banner") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBlueDeep)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .rotate(rotation)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClubYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$lastDiceRoll",
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp,
                            color = InkBlack
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "लकी पासा रोलर" else "Lucky Dice Roller",
                            color = ClubYellow,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isHindi) "नंबर: $lastDiceRoll" else "Rolled: $lastDiceRoll",
                            color = PureWhite,
                            fontFamily = fontFamily,
                            fontSize = 13.sp
                        )
                    }
                    Button(
                        onClick = onRollDice,
                        colors = ButtonDefaults.buttonColors(containerColor = MobileGreen, contentColor = PureWhite),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("roll_dice_button")
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(if (isHindi) "रोल" else "Roll", fontFamily = fontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item(key = "discover_chips") {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allChips, key = { it }) { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(GamesCatalog.categoryLabel(cat, isHindi), fontFamily = fontFamily) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlueDeep,
                            selectedLabelColor = ClubYellow,
                            containerColor = Color(0xFFF3F4F8),
                            labelColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(50.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        val rows = filtered.chunked(3)
        items(rows.size, key = { "disc_row_$it" }) { idx ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                ThreeColumnGameRow(rows[idx], isHindi, false, onOpenGame)
            }
        }
    }
}

@Composable
private fun PartyRoomsTab(
    isHindi: Boolean,
    onOpenChat: () -> Unit,
    onRollDice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    val rooms = listOf(
        Triple(if (isHindi) "पंजाब लाउंज" else "Punjab Lounge", if (isHindi) "दोस्त बनाएं & गपशप" else "Hang out & make friends", Color(0xFF3949AB)),
        Triple(if (isHindi) "लूडो चैट रूम" else "Ludo Voice Room", if (isHindi) "लाइव डाइस के साथ मस्ती" else "Dice rolls & friendly matches", Color(0xFFD81B60)),
        Triple(if (isHindi) "म्यूज़िक नाइट" else "Music & Chill", if (isHindi) "पंजाबी बीट्स और कहानियां" else "Bhangra beats & club stories", Color(0xFF00897B))
    )

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = if (isHindi) "क्लब पार्टी रूम" else "Club Party Rooms",
                color = TextPrimary,
                fontFamily = fontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isHindi) "डेमो मोड — लाइव वॉइस रूम सर्वर जुड़ने पर चालू होंगे" else "Preview rooms — live audio activates when connected to a server",
                color = TextSecondary,
                fontFamily = fontFamily,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
            )
        }
        items(rooms.size) { idx ->
            val r = rooms[idx]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .clickable { if (idx == 1) onRollDice() else onOpenChat() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = r.third)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (idx) {
                                0 -> Icons.Rounded.People
                                1 -> Icons.Rounded.Casino
                                else -> Icons.Rounded.MusicNote
                            },
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.first, color = PureWhite, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(r.second, color = PureWhite.copy(alpha = 0.85f), fontFamily = fontFamily, fontSize = 13.sp)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun LightChatTab(
    isHindi: Boolean,
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = ClubStrings(isHindi)
    val fontFamily = brandFontFamily(isHindi)
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(strings.chatHeader, color = TextPrimary, fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            Text(strings.chatSubtitle, color = TextSecondary, fontFamily = fontFamily, fontSize = 13.sp)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFF3F4F8),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Text(
                            text = strings.chatEmpty,
                            color = TextSecondary,
                            fontFamily = fontFamily,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Surface(
                            color = RoyalBlueDeep,
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                                Text(msg.sender, color = ClubYellow, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = fontFamily)
                                Text(msg.text, color = PureWhite, fontSize = 15.sp, fontFamily = fontFamily)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(strings.chatPlaceholder, fontFamily = fontFamily) },
                singleLine = true,
                shape = RoundedCornerShape(30.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlueDeep,
                    unfocusedBorderColor = Color(0xFFD5D9E4),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = Color(0xFFF5F6FA),
                    unfocusedContainerColor = Color(0xFFF5F6FA)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    onSendMessage(draft)
                    draft = ""
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(RoyalBlueDeep)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.sendLabel, tint = ClubYellow)
            }
        }
    }
}

@Composable
private fun ProfileMeTab(
    isHindi: Boolean,
    playerName: String,
    onSetLanguage: (Boolean) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    val display = playerName.ifBlank { if (isHindi) "दोस्त" else "Player" }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(RoyalBlueDeep)
                .border(3.dp, ClubYellow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = ClubYellow, modifier = Modifier.size(48.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(display, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextPrimary)
        Text("Punjab Club • ${GamesCatalog.allGames.size} Games", color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clickable { onSetLanguage(!isHindi) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F8))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Translate, contentDescription = null, tint = RoyalBlueDeep)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isHindi) "भाषा बदलें: हिंदी" else "Language: English",
                    color = TextPrimary,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (isHindi) "English" else "हिंदी",
                    color = FacebookBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .height(50.dp)
                .testTag("lobby_logout_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color(0xFFE53935))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isHindi) "लॉगआउट करें" else "Sign Out",
                color = Color(0xFFE53935),
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GameQuickPlayDialog(
    game: GameItem,
    isHindi: Boolean,
    lastDiceRoll: Int,
    rollCount: Int,
    onRollDice: () -> Unit,
    onDismiss: () -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)
    val rotation by animateFloatAsState(
        targetValue = rollCount * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "dialog_dice"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightBg,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GameIconArtwork(
                    game = game,
                    circular = false,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.displayName(isHindi),
                        color = TextPrimary,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = if (isHindi) game.name else game.hindiName,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Surface(shape = RoundedCornerShape(50.dp), color = game.pastelColor.copy(alpha = 0.45f)) {
                    Text(
                        text = "${GamesCatalog.categoryLabel(game.category, isHindi)}  •  ${game.players}",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(game.desc, color = TextSecondary, textAlign = TextAlign.Center, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .rotate(rotation)
                        .clip(RoundedCornerShape(16.dp))
                        .background(RoyalBlueDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$lastDiceRoll", color = ClubYellow, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onRollDice,
                colors = ButtonDefaults.buttonColors(containerColor = MobileGreen, contentColor = PureWhite),
                shape = RoundedCornerShape(50.dp)
            ) {
                Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isHindi) "अभी खेलें" else "Quick Roll", fontFamily = fontFamily, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "बंद करें" else "Close", color = RoyalBlueDeep, fontFamily = fontFamily)
            }
        }
    )
}

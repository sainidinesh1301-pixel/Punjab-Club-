package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LudoRoute
import com.example.ui.PunjabClubViewModel
import com.example.ui.components.BonusCoinsDialog
import com.example.ui.components.DailyAutoCoinsRewardDialog
import com.example.ui.screens.ClubRoomDemoWallet
import com.example.ui.screens.AnimalPopGameScreen
import com.example.ui.screens.BhedYudhGameScreen
import com.example.ui.screens.BhedYudhShopScreen
import com.example.ui.screens.CarromPartyGameScreen
import com.example.ui.screens.CatMergeGameScreen
import com.example.ui.screens.ClubLobbyScreen
import com.example.ui.screens.DominoGameScreen
import com.example.ui.screens.FruitTileMatchGameScreen
import com.example.ui.screens.HotelGameScreen
import com.example.ui.screens.KnifeHitGameScreen
import com.example.ui.screens.LoginDialogModal
import com.example.ui.screens.LudoLordOverlayScreen
import com.example.ui.screens.PunjabClubLoginScreen
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PunjabClubTheme
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: PunjabClubViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            val isKnifeHitOpen = state.activeGame?.name?.equals("KNIFE HIT", ignoreCase = true) == true
            val isHotelOpen = state.activeGame?.name?.equals("Hotel Manager", ignoreCase = true) == true
            val isFruitMatchOpen = state.activeGame?.name?.equals("Fruit Tile Match VS", ignoreCase = true) == true
            val isAnimalPopOpen = state.activeGame?.name?.equals("Animal Pop", ignoreCase = true) == true
            val isDominoOpen = state.activeGame?.name?.equals("Dominoes", ignoreCase = true) == true
            val isCarromOpen = state.activeGame?.name?.equals("Carrom", ignoreCase = true) == true
            val isCatMergeOpen = state.activeGame?.name?.equals("Cat Merge", ignoreCase = true) == true
            val isLightScreen = state.isSignedIn && !state.showLudoLord && !isKnifeHitOpen && !isHotelOpen && !isFruitMatchOpen && !isAnimalPopOpen && !isDominoOpen && !isCarromOpen && !isCatMergeOpen && state.ludoRoute == LudoRoute.CHANNEL

            // Switch system bar icons: light icons on dark-blue Ludo/Login/Knife Hit, dark icons on white Channel Lobby
            LaunchedEffect(isLightScreen) {
                if (isLightScreen) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.WHITE,
                            android.graphics.Color.WHITE
                        )
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                }
            }

            // Keep room wallet (gifts & mini-games) synced with persisted DataStore coins & diamonds
            LaunchedEffect(state.coins, state.diamonds) {
                if (ClubRoomDemoWallet.coins != state.coins) {
                    ClubRoomDemoWallet.coins = state.coins
                }
                if (ClubRoomDemoWallet.diamonds != state.diamonds) {
                    ClubRoomDemoWallet.diamonds = state.diamonds
                }
            }
            LaunchedEffect(viewModel) {
                ClubRoomDemoWallet.onPersist = { coins, diamonds ->
                    viewModel.syncWalletFromRoom(coins = coins, diamonds = diamonds)
                }
            }

            // Auto-dismiss transient feedback toast banner
            LaunchedEffect(state.feedbackMessage) {
                if (state.feedbackMessage != null) {
                    delay(2600L)
                    viewModel.clearFeedback()
                }
            }

            PunjabClubTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (state.isSignedIn && isKnifeHitOpen) {
                        KnifeHitGameScreen(
                            isHindi = state.isHindi,
                            onBack = viewModel::closeGame
                        )
                    } else if (state.isSignedIn && isHotelOpen) {
                        HotelGameScreen(
                            isHindi = state.isHindi,
                            onBack = viewModel::closeGame
                        )
                    } else if (state.isSignedIn && isFruitMatchOpen) {
                        FruitTileMatchGameScreen(
                            isHindi = state.isHindi,
                            onBack = viewModel::closeGame
                        )
                    } else if (state.isSignedIn && isAnimalPopOpen) {
                        AnimalPopGameScreen(
                            isHindi = state.isHindi,
                            onBack = viewModel::closeGame
                        )
                    } else if (state.isSignedIn && isDominoOpen) {
                        DominoGameScreen(
                            isHindi = state.isHindi,
                            onBack = viewModel::closeGame
                        )
                    } else if (state.isSignedIn && isCarromOpen) {
                        CarromPartyGameScreen(
                            isHindi = state.isHindi,
                            onBack = viewModel::closeGame
                        )
                    } else if (state.isSignedIn && isCatMergeOpen) {
                        CatMergeGameScreen(
                            isHindi = state.isHindi,
                            onBack = viewModel::closeGame
                        )
                    } else {
                        AnimatedContent(
                            targetState = state.isSignedIn to state.ludoRoute,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                            },
                            label = "punjab_club_router"
                        ) { (signedIn, route) ->
                            if (!signedIn) {
                                PunjabClubLoginScreen(
                                    isHindi = state.isHindi,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSelectLogin = viewModel::directSignIn
                                )
                            } else if (state.showLudoLord) {
                                LudoLordOverlayScreen(
                                    playerName = state.playerName,
                                    isHindi = state.isHindi,
                                    dockedInRoom = false,
                                    onClose = viewModel::closeLudoLord
                                )
                            } else {
                                when (route) {
                                    LudoRoute.CHANNEL -> ClubLobbyScreen(
                                        isHindi = state.isHindi,
                                        playerName = state.playerName,
                                        selectedTab = state.selectedLobbyTab,
                                        selectedCategory = state.selectedGameCategory,
                                        searchQuery = state.gameSearchQuery,
                                        activeGame = state.activeGame,
                                        lastDiceRoll = state.lastDiceRoll,
                                        rollCount = state.rollCount,
                                        messages = state.messages,
                                        onSetLanguage = viewModel::setLanguage,
                                        onSelectTab = viewModel::selectLobbyTab,
                                        onSelectCategory = viewModel::selectGameCategory,
                                        onSearchChange = viewModel::updateGameSearch,
                                        onOpenGame = viewModel::openGame,
                                        onCloseGame = viewModel::closeGame,
                                        onRollDice = viewModel::rollDice,
                                        onSendMessage = viewModel::sendMessage,
                                        onLogout = viewModel::signOut,
                                        coins = state.coins,
                                        onOpenBonus = viewModel::openBonusDialog,
                                        onOpenLudoDirect = viewModel::openLudoLord,
                                        onOpenBhedYudh = viewModel::openBhedYudhGame,
                                        onOpenLudoHub = viewModel::openLudoLord
                                    )

                                    LudoRoute.BHED_YUDH_SHOP -> BhedYudhShopScreen(
                                        isHindi = state.isHindi,
                                        coins = state.coins,
                                        unlockedIds = state.bhedUnlockedIds,
                                        equippedId = state.bhedEquippedId,
                                        onEquipSkin = viewModel::equipBhedSkin,
                                        onDrawRandom = viewModel::drawRandomBhedSkin,
                                        onStartGame = viewModel::openBhedYudhGame,
                                        onOpenBonus = viewModel::openBonusDialog,
                                        onBack = { viewModel.navigateLudo(LudoRoute.CHANNEL) }
                                    )

                                    LudoRoute.BHED_YUDH_GAME -> BhedYudhGameScreen(
                                        isHindi = state.isHindi,
                                        coins = state.coins,
                                        unlockedIds = state.bhedUnlockedIds,
                                        equippedSkinId = state.bhedEquippedId,
                                        onEquipSkin = viewModel::equipBhedSkin,
                                        onDrawRandom = viewModel::drawRandomBhedSkin,
                                        onOpenBonus = viewModel::openBonusDialog,
                                        onWinReward = viewModel::recordBhedYudhWin,
                                        onBackHome = { viewModel.navigateLudo(LudoRoute.CHANNEL) }
                                    )
                                }
                            }
                        }
                    }

                    // Floating feedback banner for coins/skins/match alerts
                    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                    AnimatedVisibility(
                        visible = state.feedbackMessage != null,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = topInset + 64.dp, start = 20.dp, end = 20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFF0A1A5E))
                                .border(2.dp, ClubYellow, RoundedCornerShape(50.dp))
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = state.feedbackMessage.orEmpty(),
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (state.showDailyAutoRewardDialog) {
                    Dialog(onDismissRequest = viewModel::dismissDailyAutoRewardDialog) {
                        DailyAutoCoinsRewardDialog(
                            totalCoins = state.coins,
                            onDismiss = viewModel::dismissDailyAutoRewardDialog,
                            onOpenExchange = {
                                viewModel.dismissDailyAutoRewardDialog()
                                viewModel.openBonusDialog()
                            }
                        )
                    }
                }

                if (state.showBonusDialog) {
                    Dialog(onDismissRequest = viewModel::dismissBonusDialog) {
                        BonusCoinsDialog(
                            isHindi = state.isHindi,
                            alreadyClaimed = state.bonusClaimedToday,
                            diamonds = state.diamonds,
                            coins = state.coins,
                            onBuyCoinsWithDiamonds = { diamondCost, coinReward ->
                                viewModel.buyCoinsWithDiamonds(diamondCost, coinReward)
                            },
                            onBuyDiamondsWithCoins = { coinCost, diamondReward ->
                                viewModel.buyDiamondsWithCoins(coinCost, diamondReward)
                            },
                            onClaim = { viewModel.claimBonusCoins(1000) },
                            onDismiss = viewModel::dismissBonusDialog
                        )
                    }
                }

                val dialogProvider = state.activeDialogProvider
                if (dialogProvider != null) {
                    LoginDialogModal(
                        provider = dialogProvider,
                        isHindi = state.isHindi,
                        onDismiss = viewModel::dismissLoginDialog,
                        onConfirm = { name -> viewModel.completeSignIn(name, dialogProvider) }
                    )
                }
            }
        }
    }
}

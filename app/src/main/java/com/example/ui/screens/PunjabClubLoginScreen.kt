package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.LoginProvider
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.brandFontFamily

private val MockupBlueTop = Color(0xFF001484)
private val MockupBlueCenter = Color(0xFF0239D8)
private val MockupBlueBottom = Color(0xFF00168A)
private val MockupGoldBorder = Color(0xFFFFD84D)
private val LinkBlue = Color(0xFF62C3FF)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PunjabClubLoginScreen(
    isHindi: Boolean,
    onSetLanguage: (Boolean) -> Unit,
    onSelectLogin: (LoginProvider) -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = brandFontFamily(isHindi)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val scrollState = rememberScrollState()

    var agreedToTerms by rememberSaveable { mutableStateOf(false) }
    var showTickWarning by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showUserAgreementDialog by remember { mutableStateOf(false) }

    fun attemptLogin(provider: LoginProvider) {
        if (!agreedToTerms) {
            showTickWarning = true
        } else {
            showTickWarning = false
            onSelectLogin(provider)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to MockupBlueTop,
                        0.48f to MockupBlueCenter,
                        0.88f to MockupBlueBottom,
                        1.0f to MockupBlueTop
                    )
                )
            )
    ) {
        val isCompactHeight = maxHeight < 580.dp

        // Subtle radial glow behind buttons area
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0059FF).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.65f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f, size.height * 0.65f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isCompactHeight) Modifier.verticalScroll(scrollState) else Modifier
                )
                .padding(top = topInset),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. COMPACT TOP HERO AREA + CENTER TAGLINE IN EMPTY BLUE SPACE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .then(
                        if (isCompactHeight) Modifier else Modifier.weight(1f, fill = true)
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
                // Festive starry royal-blue & golden aura in upper space
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF196BFF).copy(alpha = 0.50f),
                                Color(0xFF0239D8).copy(alpha = 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.42f),
                            radius = size.width * 0.72f
                        ),
                        radius = size.width * 0.72f,
                        center = Offset(size.width * 0.5f, size.height * 0.42f)
                    )
                    val starPositions = listOf(
                        Offset(0.10f, 0.14f) to 5f,
                        Offset(0.86f, 0.12f) to 6f,
                        Offset(0.16f, 0.84f) to 4.5f,
                        Offset(0.84f, 0.82f) to 5f
                    )
                    starPositions.forEach { (frac, rDp) ->
                        val cx = size.width * frac.x
                        val cy = size.height * frac.y
                        val r = rDp.dp.toPx()
                        val star = Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r * 0.3f, cy - r * 0.3f)
                            lineTo(cx + r, cy)
                            lineTo(cx + r * 0.3f, cy + r * 0.3f)
                            lineTo(cx, cy + r)
                            lineTo(cx - r * 0.3f, cy + r * 0.3f)
                            lineTo(cx - r, cy)
                            lineTo(cx - r * 0.3f, cy - r * 0.3f)
                            close()
                        }
                        drawPath(star, Color(0xFFFFD84D).copy(alpha = 0.85f))
                    }
                }

                Column(
                    modifier = Modifier.then(
                        if (isCompactHeight) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Compact Hero Image (shifted cleanly below status bar, 100% unclipped)
                    Box(
                        modifier = Modifier
                            .padding(top = 28.dp)
                            .fillMaxWidth()
                            .aspectRatio(1024f / 805f),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_club_hero_v3),
                            contentDescription = stringResource(R.string.cd_hero_mascot),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            0.0f to Color.Black,
                                            0.87f to Color.Black,
                                            1.0f to Color.Transparent
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                                .testTag("punjab_club_hero_art")
                        )

                        // Tight sky patches masking ONLY baked-in top-left & top-right text (never touching rainbow arch)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Top-left ("Play Games Make Friends" + yellow swoosh) strictly above/left of rainbow
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xFF00198A),
                                        0.68f to Color(0xFF011E9C),
                                        0.88f to Color(0xFF0122A4).copy(alpha = 0.72f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = Offset(w * 0.092f, h * 0.138f),
                                    radius = w * 0.098f
                                ),
                                radius = w * 0.098f,
                                center = Offset(w * 0.092f, h * 0.138f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xFF001C92),
                                        0.66f to Color(0xFF0121A2),
                                        0.88f to Color(0xFF0226AC).copy(alpha = 0.70f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = Offset(w * 0.132f, h * 0.225f),
                                    radius = w * 0.056f
                                ),
                                radius = w * 0.056f,
                                center = Offset(w * 0.132f, h * 0.225f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xFF001A8C),
                                        0.68f to Color(0xFF011E9C),
                                        0.88f to Color(0xFF0122A4).copy(alpha = 0.70f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = Offset(w * 0.205f, h * 0.095f),
                                    radius = w * 0.088f
                                ),
                                radius = w * 0.088f,
                                center = Offset(w * 0.205f, h * 0.095f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xFF001B90),
                                        0.68f to Color(0xFF0120A0),
                                        0.88f to Color(0xFF0225AB).copy(alpha = 0.65f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = Offset(w * 0.288f, h * 0.115f),
                                    radius = w * 0.062f
                                ),
                                radius = w * 0.062f,
                                center = Offset(w * 0.288f, h * 0.115f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xFF001C92),
                                        0.65f to Color(0xFF0121A2),
                                        0.88f to Color(0xFF0226AC).copy(alpha = 0.65f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = Offset(w * 0.195f, h * 0.202f),
                                    radius = w * 0.045f
                                ),
                                radius = w * 0.045f,
                                center = Offset(w * 0.195f, h * 0.202f)
                            )

                            // Top-right ("हिंदी English" pill) strictly above rainbow arch
                            val pillCenters = listOf(0.742f, 0.835f, 0.922f)
                            pillCenters.forEach { cxFrac ->
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color(0xFF001A8C),
                                            0.68f to Color(0xFF011F9D),
                                            0.88f to Color(0xFF0122A6).copy(alpha = 0.72f),
                                            1.0f to Color.Transparent
                                        ),
                                        center = Offset(w * cxFrac, h * 0.056f),
                                        radius = w * 0.063f
                                    ),
                                    radius = w * 0.063f,
                                    center = Offset(w * cxFrac, h * 0.056f)
                                )
                            }

                            // Subtle golden sparkle stars in cleaned top sky corners
                            listOf(
                                Offset(w * 0.14f, h * 0.15f) to 4.5.dp.toPx(),
                                Offset(w * 0.86f, h * 0.075f) to 5.0.dp.toPx()
                            ).forEach { (pt, r) ->
                                val star = Path().apply {
                                    moveTo(pt.x, pt.y - r)
                                    lineTo(pt.x + r * 0.3f, pt.y - r * 0.3f)
                                    lineTo(pt.x + r, pt.y)
                                    lineTo(pt.x + r * 0.3f, pt.y + r * 0.3f)
                                    lineTo(pt.x, pt.y + r)
                                    lineTo(pt.x - r * 0.3f, pt.y + r * 0.3f)
                                    lineTo(pt.x - r, pt.y)
                                    lineTo(pt.x - r * 0.3f, pt.y - r * 0.3f)
                                    close()
                                }
                                drawPath(star, Color(0xFFFFD84D).copy(alpha = 0.84f))
                            }
                        }
                    }

                    // Large, bright glowing "Play Games Make Friends" centered right below Punjab Club
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isCompactHeight) Modifier.padding(vertical = 10.dp)
                                else Modifier.weight(1f, fill = true)
                            )
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Yellow & white radial glow aura behind tagline
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                        ) {
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFE14D).copy(alpha = 0.28f),
                                        Color.White.copy(alpha = 0.14f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                                    radius = size.width * 0.42f
                                )
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.testTag("play_games_tagline")
                        ) {
                            Text(
                                text = "Play Games",
                                style = TextStyle(
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 27.sp,
                                    letterSpacing = 0.6.sp,
                                    shadow = Shadow(
                                        color = Color(0xFFFFE04D).copy(alpha = 0.90f),
                                        offset = Offset(0f, 0f),
                                        blurRadius = 18f
                                    )
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Make Friends",
                                style = TextStyle(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFFFFFBCC),
                                            Color(0xFFFFE135),
                                            Color(0xFFFFB800)
                                        )
                                    ),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 29.sp,
                                    letterSpacing = 0.6.sp,
                                    shadow = Shadow(
                                        color = Color(0xFF001166).copy(alpha = 0.85f),
                                        offset = Offset(0f, 4f),
                                        blurRadius = 12f
                                    )
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            // Glowing white-and-gold curved highlight bar beneath text
                            Box(
                                modifier = Modifier
                                    .width(210.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xFFFFD84D),
                                                PureWhite,
                                                Color(0xFFFFD84D),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // 2. BOTTOM LOGIN STACK (shifted cleanly right above Hindi / English with NO large empty gap!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(top = 6.dp, bottom = bottomInset + 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Subtle "— लॉगिन करें —" / "— Login with —"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 86.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        thickness = 1.dp,
                        color = PureWhite.copy(alpha = 0.48f)
                    )
                    Text(
                        text = if (isHindi) "लॉगिन करें" else "Login with",
                        color = PureWhite.copy(alpha = 0.92f),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        thickness = 1.dp,
                        color = PureWhite.copy(alpha = 0.48f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Big Blue Pill Facebook Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .height(54.dp)
                        .shadow(elevation = 8.dp, shape = RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF288CFF), Color(0xFF1877F2), Color(0xFF0E63E8))
                            )
                        )
                        .border(1.4.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(30.dp))
                        .clickable { attemptLogin(LoginProvider.FACEBOOK) }
                        .testTag("login_facebook_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "f",
                            color = PureWhite,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isHindi) "Facebook से Login" else "FACEBOOK",
                            color = PureWhite,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Row of 4 Circular Logos: Google, Instagram, Snapchat, Mobile
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularLoginIconButton(
                        bgColor = PureWhite,
                        borderColor = Color.White.copy(alpha = 0.5f),
                        testTag = "login_gmail_button",
                        onClick = { attemptLogin(LoginProvider.GMAIL) }
                    ) {
                        GoogleGLogoCanvas(modifier = Modifier.size(28.dp))
                    }

                    CircularLoginIconButton(
                        bgColor = PureWhite,
                        borderColor = Color.White.copy(alpha = 0.5f),
                        testTag = "login_instagram_button",
                        onClick = { attemptLogin(LoginProvider.INSTAGRAM) }
                    ) {
                        InstagramLogoCanvas(modifier = Modifier.size(32.dp))
                    }

                    CircularLoginIconButton(
                        bgColor = Color(0xFFFFFC00),
                        borderColor = InkBlack.copy(alpha = 0.25f),
                        testTag = "login_snapchat_button",
                        onClick = { attemptLogin(LoginProvider.SNAPCHAT) }
                    ) {
                        SnapchatLogoCanvas(modifier = Modifier.size(32.dp))
                    }

                    CircularLoginIconButton(
                        bgColor = Color(0xFF07B322),
                        borderColor = Color.White.copy(alpha = 0.45f),
                        testTag = "login_mobile_button",
                        onClick = { attemptLogin(LoginProvider.MOBILE) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = "Mobile Number Login",
                            tint = PureWhite,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Circular tick agreement row + clickable blue Privacy Policy & User Agreement
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                agreedToTerms = !agreedToTerms
                                if (agreedToTerms) showTickWarning = false
                            }
                            .testTag("agree_terms_checkbox"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (agreedToTerms) ClubYellow else Color.White.copy(alpha = 0.14f)
                                )
                                .border(
                                    width = 1.8.dp,
                                    color = if (agreedToTerms) ClubYellow else PureWhite.copy(alpha = 0.85f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (agreedToTerms) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Agreed",
                                    tint = InkBlack,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    FlowRow(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "I have read and agree ",
                            color = PureWhite.copy(alpha = 0.86f),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Privacy Policy",
                            color = LinkBlue,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { showPrivacyPolicyDialog = true }
                                .padding(horizontal = 2.dp, vertical = 2.dp)
                                .testTag("privacy_policy_link")
                        )
                        Text(
                            text = " and ",
                            color = PureWhite.copy(alpha = 0.86f),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "User Agreement",
                            color = LinkBlue,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { showUserAgreementDialog = true }
                                .padding(horizontal = 2.dp, vertical = 2.dp)
                                .testTag("user_agreement_link")
                        )
                    }
                }

                // Inline warning shown when user taps Login without ticking the checkbox
                AnimatedVisibility(
                    visible = showTickWarning && !agreedToTerms,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(180))
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp, start = 24.dp, end = 24.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFB71C1C).copy(alpha = 0.92f))
                            .border(1.dp, ClubYellow.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                            .testTag("tick_warning_text")
                    ) {
                        Text(
                            text = if (isHindi) {
                                "पहले टिक लगाओ (Privacy Policy और User Agreement)"
                            } else {
                                "Pehle tick lagao — Please agree to Privacy Policy & User Agreement"
                            },
                            color = PureWhite,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Very bottom: Hindi / English switcher directly underneath the agreement row!
                LanguageTogglePill(
                    isHindi = isHindi,
                    onSetLanguage = onSetLanguage
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.login_version_label),
                    color = PureWhite.copy(alpha = 0.80f),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.testTag("login_version_label")
                )
            }
        }
    }

    if (showPrivacyPolicyDialog) {
        LegalDocumentDialog(
            title = if (isHindi) "प्राइवेसी पॉलिसी (Privacy Policy)" else "Privacy Policy",
            body = if (isHindi) {
                "Punjab Club आपकी निजता का सम्मान करता है।\n\n" +
                    "1. अकाउंट जानकारी: आपका चुना हुआ नाम और लॉगिन तरीका केवल क्लब प्रोफ़ाइल और गेम रूम में दिखाने के लिए उपयोग होता है।\n\n" +
                    "2. वॉइस व म्यूज़िक अनुमति: माइक्रोफ़ोन का उपयोग केवल तभी होता है जब आप वॉइस सीट पर माइक चालू करते हैं। डिवाइस के गाने केवल तभी स्कैन होते हैं जब आप म्यूज़िक प्लेयर में गाना जोड़ते हैं।\n\n" +
                    "3. सुरक्षा व नियंत्रण: रूम में मौजूद किसी भी यूज़र को ब्लॉक या रिपोर्ट किया जा सकता है। डेमो कॉइन्स और डायमंड्स केवल मनोरंजन के लिए हैं।"
            } else {
                "Punjab Club respects your privacy and safety.\n\n" +
                    "1. Account Information: Your chosen profile name and sign-in provider are used only to identify your seat and profile inside game and voice rooms.\n\n" +
                    "2. Microphone & Audio Access: Microphone access is used only while you actively enable your mic on a room seat. Device music scanning runs only when you choose Add Music.\n\n" +
                    "3. Safety Controls: You can mute, block, or report abusive users at any time. Demo coins and diamonds inside the app are virtual and for entertainment only."
            },
            isHindi = isHindi,
            onAgreeAndClose = {
                agreedToTerms = true
                showTickWarning = false
                showPrivacyPolicyDialog = false
            },
            onDismiss = { showPrivacyPolicyDialog = false }
        )
    }

    if (showUserAgreementDialog) {
        LegalDocumentDialog(
            title = if (isHindi) "यूज़र एग्रीमेंट (User Agreement)" else "User Agreement",
            body = if (isHindi) {
                "Punjab Club यूज़र एग्रीमेंट की मुख्य शर्तें:\n\n" +
                    "1. सम्मानजनक व्यवहार: सभी चैट रूम, लूडो और भेड़-पज़ल गेम्स में सभी खिलाड़ियों से सम्मानपूर्वक बात करें। गाली-गलौज या स्पैम सख्त मना है।\n\n" +
                    "2. निष्पक्ष खेल: किसी भी गेम में चीटिंग या अनुचित तरीका अपनाना वर्जित है।\n\n" +
                    "3. वर्चुअल आइटम्स: गिफ्ट्स, कॉइन्स, डायमंड्स और स्किन्स केवल ऐप में मज़े और सोशल गेमिंग के लिए हैं, इनका कोई वास्तविक नकद मूल्य नहीं है।\n\n" +
                    "4. उम्र व सुरक्षा: यह प्लेटफॉर्म ज़िम्मेदार सोशल गेमिंग और सुरक्षित समुदाय के लिए बनाया गया है।"
            } else {
                "Welcome to Punjab Club. By continuing, you agree to:\n\n" +
                    "1. Community Conduct: Keep voice rooms, text chat, and games respectful and friendly. Harassment, hate speech, or spam is strictly prohibited.\n\n" +
                    "2. Fair Play: Play Ludo, Sheep & Puzzles, and party games fairly without exploits.\n\n" +
                    "3. Virtual Items: In-app coins, diamonds, skins, and animated gifts are virtual entertainment items with no real-world monetary value.\n\n" +
                    "4. Safe Space: Hosts and moderators may mute or remove disruptive accounts to protect the club community."
            },
            isHindi = isHindi,
            onAgreeAndClose = {
                agreedToTerms = true
                showTickWarning = false
                showUserAgreementDialog = false
            },
            onDismiss = { showUserAgreementDialog = false }
        )
    }
}

@Composable
private fun CircularLoginIconButton(
    bgColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .shadow(elevation = 6.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.5.dp, borderColor, CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun LegalDocumentDialog(
    title: String,
    body: String,
    isHindi: Boolean,
    onAgreeAndClose: () -> Unit,
    onDismiss: () -> Unit
) {
    val fontFamily = brandFontFamily(isHindi)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A1A5E),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.border(1.5.dp, ClubYellow, RoundedCornerShape(22.dp)),
        title = {
            Text(
                text = title,
                color = ClubYellow,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = body,
                    color = PureWhite.copy(alpha = 0.92f),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAgreeAndClose,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ClubYellow,
                    contentColor = InkBlack
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = if (isHindi) "सहमति दें" else "Agree",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Black
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = if (isHindi) "बंद करें" else "Close",
                    color = PureWhite.copy(alpha = 0.85f),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
fun LanguageTogglePill(
    isHindi: Boolean,
    onSetLanguage: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val hindiBg by animateColorAsState(
        targetValue = if (isHindi) ClubYellow else Color.Transparent,
        animationSpec = tween(180),
        label = "hindi_pill"
    )
    val englishBg by animateColorAsState(
        targetValue = if (!isHindi) ClubYellow else Color.Transparent,
        animationSpec = tween(180),
        label = "english_pill"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFF001C8C))
            .border(1.8.dp, MockupGoldBorder, RoundedCornerShape(30.dp))
            .testTag("language_toggle"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(30.dp))
                .background(hindiBg)
                .clickable { onSetLanguage(true) }
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("lang_hindi_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.lang_hindi),
                fontFamily = brandFontFamily(true),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isHindi) InkBlack else PureWhite
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(30.dp))
                .background(englishBg)
                .clickable { onSetLanguage(false) }
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .testTag("lang_english_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.lang_english),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (!isHindi) InkBlack else PureWhite
            )
        }
    }
}

@Composable
private fun GoogleGLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.width * 0.2f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 135f,
            sweepAngle = 82f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 40f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -15f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.5f, size.height * 0.5f),
            end = Offset(size.width - inset * 0.7f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
private fun InstagramLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.06f
        val boxW = w - pad * 2f
        val boxH = h - pad * 2f

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFEDA75),
                    Color(0xFFFA7E1E),
                    Color(0xFFD62976),
                    Color(0xFF962FBF),
                    Color(0xFF4F5BD5)
                ),
                start = Offset(pad, h - pad),
                end = Offset(w - pad, pad)
            ),
            topLeft = Offset(pad, pad),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
        )

        val camPad = w * 0.22f
        val camSize = w - camPad * 2f
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(camPad, camPad),
            size = Size(camSize, camSize),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = w * 0.085f)
        )

        drawCircle(
            color = PureWhite,
            radius = w * 0.15f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = w * 0.085f)
        )

        drawCircle(
            color = PureWhite,
            radius = w * 0.048f,
            center = Offset(w * 0.67f, h * 0.33f)
        )
    }
}

@Composable
private fun SnapchatLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val ghostPath = Path().apply {
            moveTo(w * 0.50f, h * 0.13f)
            cubicTo(w * 0.68f, h * 0.13f, w * 0.72f, h * 0.28f, w * 0.70f, h * 0.42f)
            cubicTo(w * 0.79f, h * 0.41f, w * 0.84f, h * 0.47f, w * 0.76f, h * 0.52f)
            cubicTo(w * 0.73f, h * 0.60f, w * 0.85f, h * 0.69f, w * 0.88f, h * 0.73f)
            cubicTo(w * 0.80f, h * 0.79f, w * 0.72f, h * 0.78f, w * 0.66f, h * 0.82f)
            cubicTo(w * 0.58f, h * 0.87f, w * 0.42f, h * 0.87f, w * 0.34f, h * 0.82f)
            cubicTo(w * 0.28f, h * 0.78f, w * 0.20f, h * 0.79f, w * 0.12f, h * 0.73f)
            cubicTo(w * 0.15f, h * 0.69f, w * 0.27f, h * 0.60f, w * 0.24f, h * 0.52f)
            cubicTo(w * 0.16f, h * 0.47f, w * 0.21f, h * 0.41f, w * 0.30f, h * 0.42f)
            cubicTo(w * 0.28f, h * 0.28f, w * 0.32f, h * 0.13f, w * 0.50f, h * 0.13f)
            close()
        }

        drawPath(path = ghostPath, color = PureWhite)
        drawPath(
            path = ghostPath,
            color = InkBlack,
            style = Stroke(
                width = w * 0.082f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

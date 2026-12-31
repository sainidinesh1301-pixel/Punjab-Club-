package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

private val SellerBgDark = Color(0xFF0F101A)
private val SellerCardBg = Color(0xFF1A1C2A)
private val SellerBorder = Color(0xFF2E324B)
private val SellerAccentCyan = Color(0xFF38BDF8)
private val SellerSuccessGreen = Color(0xFF4ADE80)
private val SellerErrorRed = Color(0xFFF87171)

/**
 * Secret Owner-only screen:
 * 1) Private Owner Vault to silently create (mint) Diamonds (zero public notification/broadcast).
 * 2) Give Diamonds from Owner Vault to any Seller (records full Owner Hisab).
 * 3) Add/Remove Sellers up to max 50 (numbered slots 1..50).
 * 4) Owner Hisab ledger: which Seller received how many Diamonds and when.
 */
@Composable
fun OwnerSellerListScreen(
    isOwner: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val storeState by SellerStore.observe(context).collectAsState()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var mintAmountInput by remember { mutableStateOf("10000") }
    var giveSellerIdInput by remember(storeState.sellers) {
        mutableStateOf(storeState.sellers.firstOrNull()?.userId.orEmpty())
    }
    var giveAmountInput by remember { mutableStateOf("1000") }

    var newSellerId by remember { mutableStateOf("") }
    var newSellerName by remember { mutableStateOf("") }
    var newSellerDiamonds by remember { mutableStateOf("1000") }
    var selectedEmptySlot by remember { mutableStateOf<Int?>(null) }

    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val sellerBySlot = remember(storeState.sellers) {
        storeState.sellers.associateBy { it.slot }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1D1338), SellerBgDark))
            )
            .testTag("owner_seller_list_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 8.dp, start = 6.dp, end = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("owner_seller_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Column {
                    Text(
                        text = "Owner Private Panel",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Sirf Owner ko dikhta hai • Secret Vault",
                        color = PureWhite.copy(alpha = 0.72f),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF312E81))
                    .border(1.5.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("owner_seller_count_pill")
            ) {
                Text(
                    text = "${storeState.sellers.size}/$MAX_SELLERS",
                    color = ClubYellow,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }

        if (!isOwner) {
            LockedRoleCard(
                message = "Ye option sirf Owner ID ($OWNER_USER_ID) ke liye hai!",
                modifier = Modifier.padding(20.dp)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 4.dp,
                bottom = bottomInset + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Summary strip
            item(key = "owner_summary_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SellerStatMiniCard(
                        label = "Owner Vault",
                        value = "💎 ${storeState.ownerVaultDiamonds}",
                        accent = ClubYellow,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("owner_vault_diamonds")
                    )
                    SellerStatMiniCard(
                        label = "Seller ko Diye",
                        value = "💎 ${storeState.totalGivenToSellers}",
                        accent = SellerAccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                    SellerStatMiniCard(
                        label = "Hisab",
                        value = "${storeState.ownerToSellerTransfers.size}",
                        accent = SellerSuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (statusMsg != null) {
                item(key = "owner_status") {
                    StatusBanner(text = statusMsg.orEmpty(), isError = isError)
                }
            }

            // 1. Secret Owner Diamond Vault Mint Card
            item(key = "owner_secret_mint_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF281A45), Color(0xFF1A1C2A))
                            )
                        )
                        .border(1.5.dp, Color(0xFFC084FC), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color(0xFFD8B4FE),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Private Diamond Vault (Chupke se)",
                            color = Color(0xFFE9D5FF),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = "Kisi ko pata nahi chalta • Koi message ya notification nahi jata",
                        color = PureWhite.copy(alpha = 0.68f),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp
                    )
                    OutlinedTextField(
                        value = mintAmountInput,
                        onValueChange = { mintAmountInput = it.filter { ch -> ch.isDigit() }.take(8) },
                        label = { Text("Kitne Diamond banane hain", fontSize = 12.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sellerFieldColors(Color(0xFFC084FC)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_mint_amount_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1000, 5000, 10000, 50000).forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF3B2466))
                                    .border(1.dp, Color(0xFFC084FC).copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .clickable { mintAmountInput = preset.toString() }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$preset",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val amt = mintAmountInput.toIntOrNull() ?: 0
                            val res = SellerStore.mintOwnerDiamonds(
                                context = context,
                                isOwner = isOwner,
                                amount = amt
                            )
                            isError = res is SellerActionResult.Error
                            statusMsg = when (res) {
                                is SellerActionResult.Success -> res.message
                                is SellerActionResult.Error -> res.message
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFA855F7),
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("owner_mint_diamonds_btn")
                    ) {
                        Text(
                            text = "Vault me Diamond Banao",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // 2. Owner Give Diamonds to Seller Card
            item(key = "owner_give_seller_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SellerCardBg)
                        .border(1.5.dp, SellerAccentCyan.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Seller ko Diamond Do (Vault se)",
                        color = SellerAccentCyan,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = giveSellerIdInput,
                            onValueChange = { giveSellerIdInput = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text("Seller ID", fontSize = 12.sp) },
                            placeholder = { Text("820590") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sellerFieldColors(SellerAccentCyan),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("owner_give_seller_id_input")
                        )
                        OutlinedTextField(
                            value = giveAmountInput,
                            onValueChange = { giveAmountInput = it.filter { ch -> ch.isDigit() }.take(8) },
                            label = { Text("Diamond", fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sellerFieldColors(ClubYellow),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("owner_give_amount_input")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1000, 2000, 5000, 10000).forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF172F4B))
                                    .border(1.dp, SellerAccentCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .clickable { giveAmountInput = preset.toString() }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$preset",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val amt = giveAmountInput.toIntOrNull() ?: 0
                            val res = SellerStore.giveDiamondsToSellerByOwner(
                                context = context,
                                isOwner = isOwner,
                                sellerId = giveSellerIdInput,
                                amount = amt
                            )
                            isError = res is SellerActionResult.Error
                            statusMsg = when (res) {
                                is SellerActionResult.Success -> res.message
                                is SellerActionResult.Error -> res.message
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SellerSuccessGreen,
                            contentColor = Color(0xFF052E16)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("owner_give_seller_btn")
                    ) {
                        Text(
                            text = "Seller ko Diamond Do",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // 3. Add Seller Form (Max 50)
            item(key = "add_seller_form") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SellerCardBg)
                        .border(1.5.dp, ClubYellow.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = ClubYellow,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (selectedEmptySlot != null) {
                                "Naya Seller Banao (Slot #$selectedEmptySlot)"
                            } else {
                                "Naya Seller Banao (Max $MAX_SELLERS)"
                            },
                            color = ClubYellow,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newSellerId,
                            onValueChange = { newSellerId = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text("User ID", fontSize = 12.sp) },
                            placeholder = { Text("e.g. 712041") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sellerFieldColors(ClubYellow),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("owner_seller_id_input")
                        )
                        OutlinedTextField(
                            value = newSellerDiamonds,
                            onValueChange = { newSellerDiamonds = it.filter { ch -> ch.isDigit() }.take(8) },
                            label = { Text("Starting 💎", fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sellerFieldColors(SellerAccentCyan),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("owner_seller_diamonds_input")
                        )
                    }

                    OutlinedTextField(
                        value = newSellerName,
                        onValueChange = { newSellerName = it.take(24) },
                        label = { Text("Seller Naam (optional)", fontSize = 12.sp) },
                        placeholder = { Text("e.g. Khwaish") },
                        singleLine = true,
                        colors = sellerFieldColors(PureWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_seller_name_input")
                    )

                    Button(
                        onClick = {
                            val result = SellerStore.addSellerByOwner(
                                context = context,
                                isOwner = isOwner,
                                userId = newSellerId,
                                name = newSellerName,
                                initialDiamonds = newSellerDiamonds.toIntOrNull() ?: 0,
                                preferredSlot = selectedEmptySlot
                            )
                            when (result) {
                                is SellerActionResult.Success -> {
                                    isError = false
                                    statusMsg = result.message
                                    newSellerId = ""
                                    newSellerName = ""
                                    selectedEmptySlot = null
                                }
                                is SellerActionResult.Error -> {
                                    isError = true
                                    statusMsg = result.message
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ClubYellow,
                            contentColor = Color(0xFF1A1200)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("owner_add_seller_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Seller Banao",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // 4. Owner Hisab: Kis Seller ko Kitne Diamond Diye
            item(key = "owner_hisab_heading") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = ClubYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Owner Hisab: Kis Seller ko Kitne Diamond Diye",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }

            if (storeState.ownerToSellerTransfers.isEmpty()) {
                item(key = "owner_hisab_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SellerCardBg)
                            .border(1.dp, SellerBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Abhi kisi Seller ko Diamond nahi diye gaye.",
                            color = PureWhite.copy(alpha = 0.65f),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(
                    storeState.ownerToSellerTransfers,
                    key = { "owner_tx_${it.id}_${it.sellerId}" }
                ) { tx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SellerCardBg)
                            .border(1.dp, ClubYellow.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("owner_hisab_row_${tx.sellerId}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Slot #${tx.sellerSlot} • ${tx.sellerName} (ID: ${tx.sellerId})",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = SellerStore.formatTransferTime(tx.timestampMs),
                                color = PureWhite.copy(alpha = 0.65f),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "+${tx.amount} 💎",
                            color = SellerSuccessGreen,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // 5. Seller List 1..50
            item(key = "list_heading") {
                Text(
                    text = "Seller List (1 se $MAX_SELLERS tak)",
                    color = PureWhite,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }

            items((1..MAX_SELLERS).toList(), key = { "seller_slot_$it" }) { slotNumber ->
                val seller = sellerBySlot[slotNumber]
                if (seller != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SellerCardBg)
                            .border(1.2.dp, SellerAccentCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                            .clickable { giveSellerIdInput = seller.userId }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("owner_seller_slot_$slotNumber"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ClubYellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$slotNumber",
                                    color = Color(0xFF1A1200),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = seller.name,
                                        color = PureWhite,
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Seller",
                                        tint = SellerAccentCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "ID: ${seller.userId} • 💎 ${seller.diamonds} • Bheje: ${seller.totalSent}",
                                    color = PureWhite.copy(alpha = 0.78f),
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF064E3B))
                                    .border(1.dp, SellerSuccessGreen.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        val res = SellerStore.giveDiamondsToSellerByOwner(
                                            context = context,
                                            isOwner = isOwner,
                                            sellerId = seller.userId,
                                            amount = 1000
                                        )
                                        isError = res is SellerActionResult.Error
                                        statusMsg = when (res) {
                                            is SellerActionResult.Success -> res.message
                                            is SellerActionResult.Error -> res.message
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("owner_give_1000_slot_$slotNumber"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+1000",
                                    color = SellerSuccessGreen,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                            IconButton(
                                onClick = {
                                    val res = SellerStore.removeSellerByOwner(
                                        context = context,
                                        isOwner = isOwner,
                                        sellerId = seller.userId
                                    )
                                    isError = res is SellerActionResult.Error
                                    statusMsg = when (res) {
                                        is SellerActionResult.Success -> res.message
                                        is SellerActionResult.Error -> res.message
                                    }
                                },
                                modifier = Modifier.testTag("owner_remove_seller_$slotNumber")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove Seller",
                                    tint = SellerErrorRed
                                )
                            }
                        }
                    }
                } else {
                    val isPicked = selectedEmptySlot == slotNumber
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isPicked) Color(0xFF28224A) else Color(0xFF151724))
                            .border(
                                1.dp,
                                if (isPicked) ClubYellow else SellerBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedEmptySlot = slotNumber }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("owner_seller_slot_$slotNumber"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF262A40)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$slotNumber",
                                    color = PureWhite.copy(alpha = 0.72f),
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Khali Seller Slot #$slotNumber",
                                color = PureWhite.copy(alpha = 0.52f),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.5.sp
                            )
                        }
                        Text(
                            text = if (isPicked) "Selected" else "+ Banayein",
                            color = if (isPicked) ClubYellow else SellerAccentCyan.copy(alpha = 0.8f),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Seller-only screen allowing active Seller IDs to sell/send Diamonds to any User ID
 * strictly from stock received from Owner (Sellers cannot create Diamonds).
 */
@Composable
fun SellerDiamondTransferScreen(
    currentUserId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val storeState by SellerStore.observe(context).collectAsState()
    val seller = remember(storeState.sellers, currentUserId) {
        storeState.sellers.firstOrNull { it.userId == currentUserId.trim() }
    }
    val sellerTransfers = remember(storeState.transfers, currentUserId) {
        storeState.transfers.filter { it.sellerId == currentUserId.trim() }
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var recipientIdInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("100") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A2E2B), SellerBgDark))
            )
            .testTag("seller_transfer_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 8.dp, start = 6.dp, end = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("seller_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Column {
                    Text(
                        text = "Seller Panel",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Stock se user ko Diamond bhejein",
                        color = PureWhite.copy(alpha = 0.72f),
                        fontFamily = PoppinsFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
            if (seller != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color(0xFF0F3D38))
                        .border(1.5.dp, SellerAccentCyan, RoundedCornerShape(50.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                        .testTag("seller_remaining_diamonds")
                ) {
                    Text(
                        text = "💎 ${seller.diamonds}",
                        color = ClubYellow,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp,
                        maxLines = 1
                    )
                }
            }
        }

        if (seller == null) {
            LockedRoleCard(
                message = "Ye option sirf Seller ID ke liye hai!",
                modifier = Modifier.padding(20.dp)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 4.dp,
                bottom = bottomInset + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 3 Summary Cards
            item(key = "summary_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SellerStatMiniCard(
                        label = "Stock",
                        value = "💎 ${seller.diamonds}",
                        accent = SellerAccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                    SellerStatMiniCard(
                        label = "Total Bheje",
                        value = "💎 ${seller.totalSent}",
                        accent = ClubYellow,
                        modifier = Modifier.weight(1f)
                    )
                    SellerStatMiniCard(
                        label = "Hisab",
                        value = "${sellerTransfers.size}",
                        accent = SellerSuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Send Diamond Form (NO mint/create button for Sellers!)
            item(key = "send_form") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SellerCardBg)
                        .border(1.5.dp, SellerAccentCyan.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ID par Diamond Bhejo",
                        color = SellerAccentCyan,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )

                    OutlinedTextField(
                        value = recipientIdInput,
                        onValueChange = { recipientIdInput = it.filter { ch -> ch.isDigit() }.take(10) },
                        label = { Text("User ID number likhein", fontSize = 12.sp) },
                        placeholder = { Text("e.g. 712041") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sellerFieldColors(SellerAccentCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seller_recipient_id_input")
                    )

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Kitne Diamond bhejne hain", fontSize = 12.sp) },
                        placeholder = { Text("100") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sellerFieldColors(ClubYellow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seller_diamond_amount_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(100, 500, 1000, 2000).forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E3A5F))
                                    .border(1.dp, SellerAccentCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .clickable { amountInput = preset.toString() }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$preset",
                                    color = PureWhite,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    if (statusMsg != null) {
                        StatusBanner(text = statusMsg.orEmpty(), isError = isError)
                    }

                    Button(
                        onClick = {
                            val amount = amountInput.toIntOrNull() ?: 0
                            val res = SellerStore.sendDiamondsFromSeller(
                                context = context,
                                sellerId = seller.userId,
                                recipientId = recipientIdInput,
                                amount = amount,
                                currentActiveUserId = currentUserId
                            )
                            when (res) {
                                is SellerActionResult.Success -> {
                                    isError = false
                                    statusMsg = res.message
                                }
                                is SellerActionResult.Error -> {
                                    isError = true
                                    statusMsg = res.message
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SellerSuccessGreen,
                            contentColor = Color(0xFF052E16)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("seller_send_diamond_btn")
                    ) {
                        Text(
                            text = "Diamond Bhejo",
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // History Heading
            item(key = "history_heading") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = ClubYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Hisab: Kisko, Kitne Diamond, Kab Bheje",
                        color = PureWhite,
                        fontFamily = PoppinsFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }

            if (sellerTransfers.isEmpty()) {
                item(key = "empty_history") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SellerCardBg)
                            .border(1.dp, SellerBorder, RoundedCornerShape(14.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Abhi tak koi Diamond nahi bheja gaya hai.",
                            color = PureWhite.copy(alpha = 0.65f),
                            fontFamily = PoppinsFontFamily,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(sellerTransfers, key = { "tx_${it.id}_${it.recipientId}" }) { tx ->
                    val userTotal = storeState.userDiamondBalances[tx.recipientId] ?: tx.amount
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SellerCardBg)
                            .border(1.dp, SellerBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("seller_hisab_row_${tx.recipientId}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${tx.recipientName} (ID: ${tx.recipientId})",
                                color = PureWhite,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = SellerStore.formatTransferTime(tx.timestampMs),
                                color = PureWhite.copy(alpha = 0.65f),
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.5.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "-${tx.amount} 💎",
                                color = ClubYellow,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = "User total: $userTotal 💎",
                                color = SellerSuccessGreen,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerStatMiniCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SellerCardBg)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = PureWhite.copy(alpha = 0.68f),
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = accent,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.5.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun LockedRoleCard(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SellerCardBg)
            .border(1.5.dp, SellerErrorRed.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = SellerErrorRed,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = message,
            color = PureWhite,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatusBanner(text: String, isError: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isError) Color(0xFF450A0A) else Color(0xFF052E16))
            .border(
                1.2.dp,
                if (isError) SellerErrorRed else SellerSuccessGreen,
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("seller_status_banner"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isError) Color(0xFFFECACA) else Color(0xFF86EFAC),
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun sellerFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedLabelColor = accent,
    unfocusedLabelColor = PureWhite.copy(alpha = 0.72f),
    cursorColor = accent
)

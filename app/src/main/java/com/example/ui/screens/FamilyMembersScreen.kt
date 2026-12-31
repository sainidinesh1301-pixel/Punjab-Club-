package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

@Composable
fun FamilyMembersScreen(
    state: FamilyStateHolder,
    currentUserName: String,
    onBack: () -> Unit,
    onShareInvite: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableIntStateOf(0) } // 0 = All members, 1 = Inactive members
    var selectedMember by remember { mutableStateOf<FamilyMemberItem?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showOlaJoinDialog by remember { mutableStateOf(false) }
    var newMemberName by remember { mutableStateOf("") }

    val canManage = remember(currentUserName, state.members.size) { state.canManageMembers() }

    val filteredMembers by remember(searchQuery, activeFilter, state.members.size, state.members.toList()) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            state.sortedMembers.filter { member ->
                val matchesTab = if (activeFilter == 1) member.isInactive else true
                val matchesQuery = q.isEmpty() ||
                    member.name.lowercase().contains(q) ||
                    member.id.lowercase().contains(q) ||
                    member.role.label.lowercase().contains(q)
                matchesTab && matchesQuery
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FamilyBgSoft)
            .testTag("family_members_screen")
    ) {
        // White Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(top = topInset + 4.dp, bottom = 6.dp, start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("family_members_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = FamilyTextDark)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Family Members",
                    color = FamilyTextDark,
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
                Text(
                    text = "${state.totalMembersCount} Total • Unlimited members",
                    color = Color(0xFF15803D),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFDCFCE7))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Unlimited",
                    color = Color(0xFF166534),
                    fontFamily = PoppinsFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }
        }

        // Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search member name or ID...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = FamilyTextMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = FamilyTextMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF3F4F6),
                    unfocusedContainerColor = Color(0xFFF3F4F6),
                    focusedBorderColor = FamilyRoyal,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("family_member_search_input")
            )
        }

        // Filter Chips: All members 300 | Inactive members 200
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MemberFilterPill(
                label = "All members ${state.totalMembersCount}",
                selected = activeFilter == 0,
                modifier = Modifier.weight(1f),
                testTag = "family_filter_all"
            ) { activeFilter = 0 }

            MemberFilterPill(
                label = "Inactive members ${state.inactiveMembersCount}",
                selected = activeFilter == 1,
                modifier = Modifier.weight(1f),
                testTag = "family_filter_inactive"
            ) { activeFilter = 1 }
        }
        HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Ola Party Se Aao + Invite to join card at top (Unlimited!)
            item(key = "invite_to_join_card") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFEEF2FF),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFC7D2FE), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(FamilyRoyal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = PureWhite)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ola Party Se Aao • Invite",
                                    color = FamilyTextDark,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = "ID: ${FamilyConstants.FAMILY_ID} • No member limit",
                                    color = FamilyRoyal,
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showOlaJoinDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FamilyGold,
                                    contentColor = Color(0xFF1F1600)
                                ),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("family_members_ola_join_btn")
                            ) {
                                Text("Ola Party Se Aao", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black, fontSize = 11.5.sp, maxLines = 1)
                            }
                            Button(
                                onClick = { showAddMemberDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FamilyRoyal,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("family_members_invite_btn")
                            ) {
                                Text("Invite", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            items(filteredMembers, key = { it.id }) { member ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedMember = member }
                        .testTag("family_member_row_${member.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val avatarMod = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (member.role == FamilyRole.HEAD) 2.5.dp else if (member.role == FamilyRole.ADMIN) 2.dp else 1.dp,
                                color = when (member.role) {
                                    FamilyRole.HEAD -> FamilyGold
                                    FamilyRole.ADMIN -> Color(0xFF3B82F6)
                                    FamilyRole.MEMBER -> if (member.sourceLabel == "Ola Party") Color(0xFF10B981) else Color(0xFFE5E7EB)
                                },
                                shape = CircleShape
                            )
                        if (!member.photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(member.photoUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = member.name,
                                contentScale = ContentScale.Crop,
                                modifier = avatarMod
                            )
                        } else {
                            Image(
                                painter = painterResource(id = member.avatarRes),
                                contentDescription = member.name,
                                contentScale = ContentScale.Crop,
                                modifier = avatarMod
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = member.name,
                                    color = FamilyTextDark,
                                    fontFamily = PoppinsFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                FamilyRolePill(member.role)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "Lv.${member.level}",
                                        color = Color(0xFFB45309),
                                        fontFamily = PoppinsFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.5.sp
                                    )
                                }
                                Text(
                                    text = "ID: ${member.id}",
                                    color = FamilyTextMuted,
                                    fontSize = 10.5.sp
                                )
                                Text(
                                    text = "• ${member.lastActiveLabel}",
                                    color = if (member.isInactive) Color(0xFF9CA3AF) else Color(0xFF16A34A),
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatFamilyNumber(member.quarterlyContribution),
                                color = FamilyRoyal,
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "Quarterly",
                                color = FamilyTextMuted,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Member Tap Action Dialog — Set admin & Remove member ONLY visible to Head & Admin!
    val target = selectedMember
    if (target != null) {
        AlertDialog(
            onDismissRequest = { selectedMember = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!target.photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(target.photoUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = target.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = target.avatarRes),
                            contentDescription = target.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                        )
                    }
                    Column {
                        Text(
                            text = target.name,
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "ID: ${target.id} • Lv.${target.level}",
                            color = FamilyTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF3F4F6))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Role", color = FamilyTextMuted, fontSize = 11.sp)
                            Text(target.role.label, color = FamilyTextDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Quarterly Contribution", color = FamilyTextMuted, fontSize = 11.sp)
                            Text(
                                formatFamilyNumber(target.quarterlyContribution),
                                color = FamilyRoyal,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Admin/Head-only management controls
                    if (canManage && target.role != FamilyRole.HEAD) {
                        Button(
                            onClick = {
                                if (state.toggleAdminRole(target.id)) {
                                    val msg = if (target.role == FamilyRole.ADMIN) {
                                        "${target.name} removed from Administrator"
                                    } else {
                                        "${target.name} promoted to Administrator!"
                                    }
                                    onNotify(msg)
                                }
                                selectedMember = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FamilyRoyal,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("member_set_admin_btn")
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (target.role == FamilyRole.ADMIN) "Remove admin" else "Set admin",
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (state.removeMember(target.id)) {
                                    onNotify("${target.name} removed from family")
                                }
                                selectedMember = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("member_remove_btn")
                        ) {
                            Icon(Icons.Rounded.PersonRemove, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Remove member",
                                color = Color(0xFFDC2626),
                                fontFamily = PoppinsFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (target.role == FamilyRole.HEAD) {
                        Text(
                            text = "Head of ${FamilyConstants.FAMILY_NAME}",
                            color = Color(0xFF92400E),
                            fontFamily = PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    } else {
                        Text(
                            text = "Only Head & Admin can manage member roles.",
                            color = FamilyTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMember = null }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Invite / Add Unlimited Member Dialog
    if (showAddMemberDialog) {
        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = {
                Text("Invite to join", fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Black)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Family ID: ${FamilyConstants.FAMILY_ID} • Unlimited members allowed! Share invite or add a friend directly below:",
                        color = FamilyTextMuted,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = newMemberName,
                        onValueChange = { newMemberName = it },
                        placeholder = { Text("Enter friend's name...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("invite_member_name_input")
                    )
                    Button(
                        onClick = {
                            onShareInvite()
                            showAddMemberDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FamilyGold,
                            contentColor = Color(0xFF1F1600)
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Share Invite Link (kpz102976)", fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val added = state.addMember(newMemberName)
                        if (added != null) {
                            onNotify("${added.name} joined! Total: ${state.totalMembersCount}")
                            newMemberName = ""
                            showAddMemberDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FamilyRoyal)
                ) { Text("Add Member", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddMemberDialog = false }) { Text("Close") }
            }
        )
    }

    if (showOlaJoinDialog) {
        OlaPartyJoinDialog(
            state = state,
            onDismiss = { showOlaJoinDialog = false },
            onNotify = onNotify
        )
    }
}

@Composable
private fun MemberFilterPill(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(FamilyRoyal, Color(0xFF4F46E5)))
                else Brush.horizontalGradient(listOf(Color(0xFFF3F4F6), Color(0xFFF3F4F6)))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) PureWhite else FamilyTextDark,
            fontFamily = PoppinsFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

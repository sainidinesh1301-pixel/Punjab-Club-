package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClubStrings
import com.example.ui.LoginProvider
import com.example.ui.theme.ClubYellow
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.GmailRed
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MobileGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueBadge
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.brandFontFamily

@Composable
fun LoginDialogModal(
    provider: LoginProvider,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val strings = ClubStrings(isHindi)
    val fontFamily = brandFontFamily(isHindi)
    var playerName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf(false) }

    val accentColor = when (provider) {
        LoginProvider.FACEBOOK -> FacebookBlue
        LoginProvider.GMAIL -> GmailRed
        LoginProvider.MOBILE -> MobileGreen
        LoginProvider.INSTAGRAM -> androidx.compose.ui.graphics.Color(0xFFDD2A7B)
        LoginProvider.SNAPCHAT -> ClubYellow
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ClubYellow,
        unfocusedBorderColor = ClubYellow.copy(alpha = 0.55f),
        focusedLabelColor = ClubYellow,
        unfocusedLabelColor = SoftWhite,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        cursorColor = ClubYellow
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalBlueBadge,
        modifier = Modifier
            .border(1.5.dp, ClubYellow, RoundedCornerShape(24.dp))
            .testTag("login_dialog_${provider.name.lowercase()}"),
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (provider == LoginProvider.MOBILE) {
                    strings.mobileSheetTitle
                } else {
                    strings.socialTitle(provider.label)
                },
                color = ClubYellow,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (provider == LoginProvider.MOBILE) {
                        strings.mobileSheetSubtitle
                    } else {
                        strings.socialSubtitle(provider.label)
                    },
                    color = SoftWhite,
                    fontFamily = fontFamily,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text(strings.nameLabel, fontFamily = fontFamily) },
                    placeholder = { Text(strings.namePlaceholder, color = SoftWhite.copy(alpha = 0.6f)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = ClubYellow
                        )
                    },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_name_input")
                )
                if (provider == LoginProvider.MOBILE) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(10)
                            mobileNumber = digits
                            phoneError = false
                        },
                        label = { Text(strings.phoneLabel, fontFamily = fontFamily) },
                        placeholder = { Text("9876543210", color = SoftWhite.copy(alpha = 0.6f)) },
                        prefix = { Text("+91 ", color = ClubYellow, fontWeight = FontWeight.Bold) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = null,
                                tint = ClubYellow
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        isError = phoneError,
                        supportingText = if (phoneError) {
                            { Text(strings.phoneError, color = ClubYellow, fontFamily = fontFamily) }
                        } else null,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_phone_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (provider == LoginProvider.MOBILE && mobileNumber.length != 10) {
                        phoneError = true
                    } else {
                        onConfirm(playerName)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .border(1.dp, ClubYellow, RoundedCornerShape(50.dp))
                    .padding(bottom = 4.dp)
                    .testTag("dialog_confirm_button")
            ) {
                Text(
                    text = if (provider == LoginProvider.MOBILE) strings.continueAction else strings.enterAsGuest,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_button")
            ) {
                Text(
                    text = strings.cancelAction,
                    color = ClubYellow,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PoppinsFontFamily
import com.example.ui.theme.PureWhite

/**
 * Persistent registry for Imported External IDs from Bolo, Ola Party, or Other apps.
 * Ensures Dinesh, Anuj, Rishi (and authorized owners) can import and bind legacy IDs.
 */
object ImportedIdRegistry {
    // Map of ID number -> App Source ("Bolo", "Ola Party", "Other")
    private val claimedIds = mutableStateMapOf<String, String>(
        "1009284" to "Bolo",
        "8839201" to "Ola Party",
        "5544332" to "Other"
    )

    // Map of Player Name -> Claimed External ID
    private val playerImportedIds = mutableStateMapOf<String, String>(
        "Dinesh" to "1009284",
        "Anuj" to "8839201",
        "Rishi" to "5544332"
    )

    fun isIdTaken(idNum: String): Boolean {
        return claimedIds.containsKey(idNum.trim())
    }

    fun getAppSource(idNum: String): String? {
        return claimedIds[idNum.trim()]
    }

    fun getImportedIdForPlayer(playerName: String): String? {
        return playerImportedIds[playerName.trim()]
    }

    fun importIdForPlayer(context: Context, playerName: String, idNum: String, appSource: String): Boolean {
        val cleanId = idNum.trim()
        if (cleanId.isEmpty()) return false
        if (isIdTaken(cleanId)) {
            // Already taken
            return false
        }
        claimedIds[cleanId] = appSource
        playerImportedIds[playerName.trim()] = cleanId
        return true
    }

    fun searchPlayerByImportedId(idNum: String): String? {
        val clean = idNum.trim()
        return playerImportedIds.entries.find { it.value == clean }?.key
    }
}

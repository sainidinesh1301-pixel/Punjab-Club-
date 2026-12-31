package com.example

import com.example.ui.screens.EmojiAdminStore
import com.example.ui.screens.ThemeAdminAccess
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnerSyncTest {

    @Test
    fun `normal users are strictly rejected`() {
        val rejected = listOf("", "   ", "Rahul", "Priya", "Gmail Player", "Mobile Player", "Insta Star", "123456")
        rejected.forEach { input ->
            assertFalse("Expected '$input' to be rejected by ThemeAdminAccess", ThemeAdminAccess.canManageThemes(input))
            assertFalse("Expected '$input' to be rejected by EmojiAdminStore", EmojiAdminStore.isOwner(input))
        }
    }

    @Test
    fun `dinesh anuj rishi are strictly allowed`() {
        val allowed = listOf(
            "Dinesh",
            "dinesh",
            "sainidinesh1301@gmail.com",
            "Anuj",
            "2081878495",
            "Rishi",
            "2023702660"
        )
        allowed.forEach { input ->
            assertTrue("Expected '$input' to be allowed by ThemeAdminAccess", ThemeAdminAccess.canManageThemes(input))
            assertTrue("Expected '$input' to be allowed by EmojiAdminStore", EmojiAdminStore.isOwner(input))
        }
    }
}

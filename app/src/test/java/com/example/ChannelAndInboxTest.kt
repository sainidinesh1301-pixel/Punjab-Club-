package com.example

import com.example.ui.screens.ChannelMember
import com.example.ui.screens.ChannelRepository
import com.example.ui.screens.ChannelRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelAndInboxTest {

    @Test
    fun testPermanentOwnersPrivilege() {
        val owners = listOf("Dinesh", "dinesh", "sainidinesh1301@gmail.com", "Anuj", "2081878495", "Rishi", "2023702660")
        owners.forEach { owner ->
            assertTrue("Expected $owner to be permanent owner", ChannelRepository.isUserPermanentOwner(owner))
            assertTrue("Expected $owner to have manage rights", ChannelRepository.canManageChannel(owner))
        }

        val normalUsers = listOf("Rahul", "Lisandro", "Priya", "Stranger", "Guest123")
        normalUsers.forEach { user ->
            assertFalse("Expected $user NOT to be permanent owner", ChannelRepository.isUserPermanentOwner(user))
        }
    }

    @Test
    fun testWelcomeNewMemberFlow() {
        val msgId = 3 // Lisandro join card
        ChannelRepository.welcomeMember(msgId, "Dinesh")
        val msg = ChannelRepository.channelMessages.find { it.id == msgId }
        assertTrue("Expected welcome card to be marked welcomed", msg?.welcomed == true)
    }

    @Test
    fun testAdminsCapAndInvite() {
        assertTrue("Administrators size should be <= 8", ChannelRepository.administrators.size <= 8)
        val initialMembers = ChannelRepository.members.size
        ChannelRepository.inviteFriend("TestFriend")
        assertEquals(initialMembers + 1, ChannelRepository.members.size)
    }
}

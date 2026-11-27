
package com.example.spartanlink.data.model

import com.google.firebase.firestore.Exclude

data class Chat(
    val chatId: String = "",
    val claimId: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val itemPhotoUrl: String? = null,
    val itemPhotoBase64: String? = null,
    val finderId: String = "",
    val finderName: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val participantIds: List<String> = emptyList(),
    val chatType: String = CLAIM_CHAT,
    val createdAt: Long = 0L,
    val lastMessage: String = "",
    val lastMessageAt: Long = 0L,
    val handoverStatus: String = HANDOVER_PENDING,
    val finderConfirmed: Boolean = false,
    val ownerConfirmed: Boolean = false,
    val completedAt: Long? = null,
    @get:Exclude
    val otherUserDeleted: Boolean = false
) {
    companion object {
        const val CLAIM_CHAT = "Claim"
        const val HANDOVER_CHAT = "Handover"

        const val HANDOVER_PENDING = "Pending"
        const val HANDOVER_COMPLETED = "Completed"
    }
}

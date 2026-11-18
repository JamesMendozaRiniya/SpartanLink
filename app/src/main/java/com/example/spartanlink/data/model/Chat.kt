package com.example.spartanlink.data.model

data class Chat(
    val chatId: String = "",
    val claimId: String = "",
    val itemId: String = "",
    val itemName: String = "",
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
    val completedAt: Long? = null
) {
    companion object {
        const val CLAIM_CHAT = "Claim"
        const val HANDOVER_CHAT = "Handover"

        const val HANDOVER_PENDING = "Pending"
        const val HANDOVER_COMPLETED = "Completed"
    }
}

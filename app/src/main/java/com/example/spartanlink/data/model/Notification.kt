package com.example.spartanlink.data.model

import com.google.firebase.firestore.PropertyName

data class Notification(
    val notificationId: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "",
    val relatedId: String = "",
    val senderId: String = "",
    val createdAt: Long = 0L,

    @get:PropertyName("isRead")
    @set:PropertyName("isRead")
    var isRead: Boolean = false
) {
    companion object {
        const val TYPE_MESSAGE = "message"
        const val TYPE_NEW_CLAIM = "new_claim"
        const val TYPE_CLAIM_APPROVED = "claim_approved"
        const val TYPE_CLAIM_REJECTED = "claim_rejected"
        const val TYPE_ITEM_RETURNED = "item_returned"
    }
}

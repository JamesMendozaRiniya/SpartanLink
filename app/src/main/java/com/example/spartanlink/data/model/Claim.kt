package com.example.spartanlink.data.model

data class Claim(
    val claimId: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val itemOwnerId: String = "",
    val claimantId: String = "",
    val claimantName: String = "",
    val description: String = "",
    val contactNumber: String = "",
    val status: String = PENDING,
    val createdAt: Long = 0L
) {
    companion object {
        const val PENDING = "Pending"
        const val APPROVED = "Approved"
        const val REJECTED = "Rejected"
    }
}

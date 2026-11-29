
package com.example.spartanlink.data.model

data class Item(
    val itemId: String = "",
    val userId: String = "",
    val userName: String = "",
    val itemName: String = "",
    val description: String = "",
    val category: String = "",
    val location: String = "",
    val dateReported: Long = 0L,
    val photoUrl: String? = null,
    val photoBase64: String? = null,
    val itemType: String = LOST,
    val status: String = AVAILABLE,
    val createdAt: Long = 0L,
    val claimedBy: String? = null,
    val ownerDeleted: Boolean = false,
    val otherUserDeleted: Boolean = false
) {
    companion object {
        const val LOST = "Lost"
        const val FOUND = "Found"

        const val AVAILABLE = "Available"
        const val CLAIMED = "Claimed"
        const val RETURNED = "Returned"

        val CATEGORIES = listOf(
            "Electronics",
            "Wallet & IDs",
            "Bags",
            "Keys",
            "Clothing",
            "Books & Notes",
            "Accessories",
            "Others"
        )
    }
}

package com.example.spartanlink.data

import com.example.spartanlink.data.model.Item
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Turns Firestore exceptions into messages a student can understand. */
fun friendlyFirestoreMessage(e: Exception, fallback: String): String {
    return if (e is FirebaseFirestoreException &&
        e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
    ) {
        "You don't have permission to do that."
    } else {
        e.message ?: fallback
    }
}

class ItemRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val itemsCollection = firestore.collection("items")

    fun observeItems(): Flow<List<Item>> = callbackFlow {
        val registration = itemsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val items = snapshot.documents.mapNotNull { document ->
                    document.toObject(Item::class.java)?.copy(itemId = document.id)
                }.sortedByDescending { it.createdAt }

                trySend(items)
            }
        }

        awaitClose { registration.remove() }
    }

    fun createItem(item: Item, onError: (String) -> Unit): String {
        val document = itemsCollection.document()

        val newItem = item.copy(
            itemId = document.id,
            status = Item.AVAILABLE,
            claimedBy = null,
            createdAt = System.currentTimeMillis()
        )

        document.set(newItem).addOnFailureListener { e ->
            onError(friendlyFirestoreMessage(e, "Failed to post item."))
        }

        return document.id
    }

    fun updateItem(item: Item, onError: (String) -> Unit) {
        require(item.itemId.isNotBlank()) { "Item ID cannot be empty." }

        val changes = mapOf(
            "itemName" to item.itemName,
            "description" to item.description,
            "category" to item.category,
            "location" to item.location,
            "dateReported" to item.dateReported,
            "itemType" to item.itemType,
            "photoBase64" to item.photoBase64
        )

        itemsCollection.document(item.itemId)
            .update(changes)
            .addOnFailureListener { e ->
                onError(friendlyFirestoreMessage(e, "Failed to update item."))
            }
    }

    fun deleteItem(itemId: String, onError: (String) -> Unit) {
        itemsCollection.document(itemId)
            .delete()
            .addOnFailureListener { e ->
                onError(friendlyFirestoreMessage(e, "Failed to delete item."))
            }
    }

    suspend fun getItems(): List<Item> {
        val snapshot = itemsCollection.get().await()

        return snapshot.documents.mapNotNull { document ->
            document.toObject(Item::class.java)?.copy(itemId = document.id)
        }.sortedByDescending { it.createdAt }
    }

    suspend fun getItemById(itemId: String): Item? {
        val document = itemsCollection
            .document(itemId)
            .get()
            .await()

        return document.toObject(Item::class.java)?.copy(itemId = document.id)
    }

    suspend fun getItemsByType(type: String): List<Item> {
        val snapshot = itemsCollection
            .whereEqualTo("itemType", type)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            document.toObject(Item::class.java)?.copy(itemId = document.id)
        }.sortedByDescending { it.createdAt }
    }

    suspend fun updateItemStatus(
        itemId: String,
        newStatus: String
    ) {
        itemsCollection
            .document(itemId)
            .update("status", newStatus)
            .await()
    }
}

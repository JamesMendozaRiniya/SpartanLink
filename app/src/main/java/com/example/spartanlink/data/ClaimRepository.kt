package com.example.spartanlink.data

import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class ClaimRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val claimsCollection = firestore.collection("claims")
    private val itemsCollection = firestore.collection("items")

    companion object {
        fun claimId(itemId: String, claimantId: String) =
            "${itemId}_$claimantId"
    }

    // Observe claims submitted for one specific item by its owner.
    fun observeClaimsForItem(
        itemId: String,
        ownerId: String
    ): Flow<List<Claim>> = callbackFlow {

        val registration = claimsCollection
            .whereEqualTo("itemId", itemId)
            .whereEqualTo("itemOwnerId", ownerId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val claims = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(Claim::class.java)
                                ?.copy(claimId = document.id)
                        }
                        .sortedByDescending { it.createdAt }

                    trySend(claims)
                }
            }

        awaitClose {
            registration.remove()
        }
    }

    // Observe all claims received by the logged-in item owner.
    fun observeClaimsReceived(
        ownerId: String
    ): Flow<List<Claim>> = callbackFlow {

        val registration = claimsCollection
            .whereEqualTo("itemOwnerId", ownerId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val claims = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(Claim::class.java)
                                ?.copy(claimId = document.id)
                        }
                        .sortedByDescending { it.createdAt }

                    trySend(claims)
                }
            }

        awaitClose {
            registration.remove()
        }
    }

    // Observe all claims submitted by the logged-in user.
    fun observeMySubmittedClaims(
        claimantId: String
    ): Flow<List<Claim>> = callbackFlow {

        val registration = claimsCollection
            .whereEqualTo("claimantId", claimantId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val claims = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(Claim::class.java)
                                ?.copy(claimId = document.id)
                        }
                        .sortedByDescending { it.createdAt }

                    trySend(claims)
                }
            }

        awaitClose {
            registration.remove()
        }
    }

    // Observe one specific claim.
    fun observeClaim(claimId: String): Flow<Claim?> = callbackFlow {

        val registration = claimsCollection
            .document(claimId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                trySend(
                    snapshot?.toObject(Claim::class.java)
                        ?.copy(claimId = snapshot.id)
                )
            }

        awaitClose {
            registration.remove()
        }
    }

    // Submit a new claim.
    fun submitClaim(
        claim: Claim,
        onError: (String) -> Unit
    ): String {

        val id = claimId(claim.itemId, claim.claimantId)

        val newClaim = claim.copy(
            claimId = id,
            status = Claim.PENDING,
            createdAt = System.currentTimeMillis()
        )

        claimsCollection.document(id)
            .set(newClaim)
            .addOnFailureListener { e ->
                onError(
                    friendlyFirestoreMessage(
                        e,
                        "Failed to submit claim."
                    )
                )
            }

        return id
    }

    // Reject a claim.
    fun rejectClaim(
        claim: Claim,
        onError: (String) -> Unit
    ) {
        claimsCollection.document(claim.claimId)
            .update("status", Claim.REJECTED)
            .addOnFailureListener { e ->
                onError(
                    friendlyFirestoreMessage(
                        e,
                        "Failed to reject claim."
                    )
                )
            }
    }

    // Approve a claim and mark its item as claimed.
    fun approveClaim(
        claim: Claim,
        onError: (String) -> Unit
    ) {
        val batch = firestore.batch()

        batch.update(
            claimsCollection.document(claim.claimId),
            "status",
            Claim.APPROVED
        )

        batch.update(
            itemsCollection.document(claim.itemId),
            mapOf(
                "status" to Item.CLAIMED,
                "claimedBy" to claim.claimantId
            )
        )

        batch.commit()
            .addOnFailureListener { e ->
                onError(
                    friendlyFirestoreMessage(
                        e,
                        "Failed to approve claim."
                    )
                )
            }
    }
}

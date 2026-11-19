package com.example.spartanlink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spartanlink.data.ClaimRepository
import com.example.spartanlink.data.model.Claim
import com.example.spartanlink.data.model.Item
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ClaimViewModel(
    private val repository: ClaimRepository = ClaimRepository()
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var itemClaims by mutableStateOf<List<Claim>>(emptyList())
        private set

    var itemClaimsFor by mutableStateOf<String?>(null)
        private set

    // Claims received for the current user's items.
    var receivedClaims by mutableStateOf<List<Claim>>(emptyList())
        private set

    // Claims submitted by the current user.
    var submittedClaims by mutableStateOf<List<Claim>>(emptyList())
        private set

    var isLoadingAllClaims by mutableStateOf(false)
        private set

    var isLoadingClaims by mutableStateOf(false)
        private set

    var myClaim by mutableStateOf<Claim?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    private var claimsJob: Job? = null
    private var myClaimJob: Job? = null
    private var receivedClaimsJob: Job? = null
    private var submittedClaimsJob: Job? = null

    // Observe all claims received and submitted by the current user.
    fun observeAllClaims() {
        val uid = auth.currentUser?.uid ?: return

        receivedClaimsJob?.cancel()
        submittedClaimsJob?.cancel()

        receivedClaims = emptyList()
        submittedClaims = emptyList()
        isLoadingAllClaims = true
        errorMessage = null

        receivedClaimsJob = viewModelScope.launch {
            repository.observeClaimsReceived(uid)
                .catch { e ->
                    errorMessage = e.message ?: "Failed to load received claims."
                    isLoadingAllClaims = false
                }
                .collect { latest ->
                    receivedClaims = latest
                    isLoadingAllClaims = false
                }
        }

        submittedClaimsJob = viewModelScope.launch {
            repository.observeMySubmittedClaims(uid)
                .catch { e ->
                    errorMessage = e.message ?: "Failed to load submitted claims."
                }
                .collect { latest ->
                    submittedClaims = latest
                }
        }
    }

    fun observeItemClaims(itemId: String) {
        val uid = auth.currentUser?.uid ?: return

        claimsJob?.cancel()
        itemClaims = emptyList()
        itemClaimsFor = itemId
        isLoadingClaims = true

        claimsJob = viewModelScope.launch {
            repository.observeClaimsForItem(itemId, uid)
                .catch { e ->
                    errorMessage = e.message ?: "Failed to load claims."
                    isLoadingClaims = false
                }
                .collect { latest ->
                    itemClaims = latest
                    isLoadingClaims = false
                }
        }
    }

    fun observeMyClaim(itemId: String) {
        val uid = auth.currentUser?.uid ?: return

        myClaimJob?.cancel()
        myClaim = null

        myClaimJob = viewModelScope.launch {
            repository.observeClaim(
                ClaimRepository.claimId(itemId, uid)
            )
                .catch { e ->
                    errorMessage = e.message ?: "Failed to load your claim."
                }
                .collect { latest ->
                    myClaim = latest
                }
        }
    }

    fun submitClaim(
        item: Item,
        claimantName: String,
        description: String,
        contactNumber: String
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            errorMessage = "You must be logged in to claim an item."
            return
        }

        errorMessage = null

        repository.submitClaim(
            Claim(
                itemId = item.itemId,
                itemName = item.itemName,
                itemOwnerId = item.userId,
                claimantId = uid,
                claimantName = claimantName.ifBlank { "Student" },
                description = description,
                contactNumber = contactNumber
            )
        ) { message ->
            errorMessage = message
        }

        successMessage = "Claim submitted. The finder will review it."
    }

    fun approveClaim(claim: Claim) {
        errorMessage = null

        repository.approveClaim(claim) { message ->
            errorMessage = message
        }

        successMessage = "Claim approved."
    }

    fun rejectClaim(claim: Claim) {
        errorMessage = null

        repository.rejectClaim(claim) { message ->
            errorMessage = message
        }

        successMessage = "Claim rejected."
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    fun clear() {
        claimsJob?.cancel()
        myClaimJob?.cancel()
        receivedClaimsJob?.cancel()
        submittedClaimsJob?.cancel()

        claimsJob = null
        myClaimJob = null
        receivedClaimsJob = null
        submittedClaimsJob = null

        itemClaims = emptyList()
        itemClaimsFor = null
        receivedClaims = emptyList()
        submittedClaims = emptyList()
        myClaim = null

        isLoadingAllClaims = false
        isLoadingClaims = false

        errorMessage = null
        successMessage = null
    }
}

package com.example.spartanlink.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spartanlink.data.AuthRepository
import com.example.spartanlink.data.ItemRepository
import com.example.spartanlink.data.model.Item
import com.example.spartanlink.data.model.ItemFilters
import com.example.spartanlink.data.model.applyFilters
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ItemViewModel(
    private val repository: ItemRepository = ItemRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    val currentUserId: String
        get() = auth.currentUser?.uid.orEmpty()

    var currentUserName by mutableStateOf("")
        private set

    var items by mutableStateOf<List<Item>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var loadError by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    var filters by mutableStateOf(ItemFilters())
        private set

    val filteredItems: List<Item>
        get() = items.applyFilters(filters, currentUserId)

    private var observeJob: Job? = null
    private var loadedUserId: String? = null

    fun startObserving() {
        if (observeJob?.isActive == true) return

        isLoading = true
        loadError = null

        observeJob = viewModelScope.launch {
            repository.observeItems()
                .catch { e ->
                    loadError = e.message ?: "Failed to load listings."
                    isLoading = false
                }
                .collect { latest ->
                    items = latest
                    isLoading = false
                }
        }
    }

    fun retry() {
        observeJob?.cancel()
        observeJob = null
        startObserving()
    }

    fun refreshCurrentUser() {
        val user = auth.currentUser ?: return

        if (loadedUserId == user.uid && currentUserName.isNotBlank()) return
        loadedUserId = user.uid

        currentUserName = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@").orEmpty()

        viewModelScope.launch {
            authRepository.getUserProfile().onSuccess { profile ->
                if (profile.username.isNotBlank()) {
                    currentUserName = profile.username
                }
            }
        }
    }

    fun updateFilters(newFilters: ItemFilters) {
        filters = newFilters
    }

    fun findItem(itemId: String): Item? = items.firstOrNull { it.itemId == itemId }

    fun createItem(item: Item): String {
        errorMessage = null
        return repository.createItem(item) { message ->
            errorMessage = message
        }
    }

    fun updateItem(item: Item): String {
        errorMessage = null
        repository.updateItem(item) { message ->
            errorMessage = message
        }
        return item.itemId
    }

    fun deleteItem(itemId: String) {
        errorMessage = null
        repository.deleteItem(itemId) { message ->
            errorMessage = message
        }
        successMessage = "Report deleted."
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    fun clear() {
        observeJob?.cancel()
        observeJob = null
        items = emptyList()
        filters = ItemFilters()
        isLoading = false
        loadError = null
        errorMessage = null
        successMessage = null
        currentUserName = ""
        loadedUserId = null
    }
}
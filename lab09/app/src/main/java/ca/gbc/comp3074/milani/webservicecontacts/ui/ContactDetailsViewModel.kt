package ca.gbc.comp3074.milani.webservicecontacts.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.milani.webservicecontacts.model.User
import ca.gbc.comp3074.milani.webservicecontacts.network.RetrofitInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Same idea as UsersUiState, but for ONE user. This replaces the three separate variables
// (user / errorMessage / loading) that the original details screen kept.
sealed interface ContactDetailsUiState {
    data object Loading : ContactDetailsUiState
    data class Success(val user: User) : ContactDetailsUiState
    data class Error(val message: String) : ContactDetailsUiState
}

class ContactDetailsViewModel(
    // Navigation Compose puts the route arguments ("details/{userId}") into this
    // SavedStateHandle, so the ViewModel can read the ID without the screen passing it in.
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Route arguments are Strings; toIntOrNull() gives null instead of crashing on bad input.
    private val userId: Int? = savedStateHandle.get<String>("userId")?.toIntOrNull()

    private val _uiState = MutableStateFlow<ContactDetailsUiState>(ContactDetailsUiState.Loading)
    val uiState: StateFlow<ContactDetailsUiState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    // Also called by the Retry button.
    fun loadUser() {
        val id = userId
        if (id == null) {
            _uiState.value = ContactDetailsUiState.Error("Invalid user ID.")
            return
        }

        viewModelScope.launch {
            _uiState.value = ContactDetailsUiState.Loading
            // The SECOND REST request: GET /users/{id}
            _uiState.value = try {
                ContactDetailsUiState.Success(RetrofitInstance.api.getUser(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ContactDetailsUiState.Error(e.message ?: "Unable to load contact.")
            }
        }
    }
}

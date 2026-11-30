package ca.gbc.comp3074.milani.webservicecontacts.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.gbc.comp3074.milani.webservicecontacts.model.User
import ca.gbc.comp3074.milani.webservicecontacts.network.RetrofitInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Part 8: the three states the list screen can be in.
// "sealed" = the compiler knows every possible subtype, so `when` must cover all of them.
sealed interface UsersUiState {
    data object Loading : UsersUiState                          // request in progress
    data class Success(val users: List<User>) : UsersUiState    // request worked, here is the data
    data class Error(val message: String) : UsersUiState        // request failed
}

// Extension task: network state moved out of the composable into a ViewModel.
//
// Why a ViewModel? It SURVIVES configuration changes (rotating the phone). A composable's
// remember { } state is lost on rotation, so the list would be downloaded again and the
// search text would be cleared. The ViewModel keeps both.
class ContactsViewModel : ViewModel() {

    // MutableStateFlow is private: only this class can change the state.
    // The screen gets the read-only StateFlow ("immutable UI state") and can only observe it.
    private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    // Text typed in the search box (extension task: search by name).
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // Load as soon as the ViewModel is created (i.e. when the list screen first appears).
    init {
        loadUsers()
    }

    // Also called by the Retry button (extension task).
    fun loadUsers() {
        // viewModelScope = a coroutine scope that is cancelled automatically when the
        // ViewModel is destroyed. It replaces LaunchedEffect from the original lab.
        viewModelScope.launch {
            _uiState.value = UsersUiState.Loading
            _uiState.value = try {
                UsersUiState.Success(RetrofitInstance.api.getUsers())
            } catch (e: CancellationException) {
                // Cancellation is not a failure: let it propagate instead of showing an error.
                throw e
            } catch (e: Exception) {
                UsersUiState.Error(e.message ?: "Unable to load contacts.")
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }
}

// Pure function (no Android classes) so it is easy to reason about:
// keep the contacts whose NAME contains the query, ignoring upper/lower case.
// An empty (or blank) query keeps everybody.
fun filterContacts(users: List<User>, query: String): List<User> {
    val trimmed = query.trim()
    return if (trimmed.isEmpty()) {
        users
    } else {
        users.filter { it.name.contains(trimmed, ignoreCase = true) }
    }
}

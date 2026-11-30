package ca.gbc.comp3074.milani.webservicecontacts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.gbc.comp3074.milani.webservicecontacts.model.User

// Part 9: screen 1 - the list of contacts.
// onContactClick is a callback: this screen does not know about navigation,
// it just reports "the user tapped contact #id" to whoever called it.
//
// The network request and the state now live in ContactsViewModel (extension task).
// viewModel() gives us the ViewModel that belongs to this screen: the same instance comes
// back after a rotation, so nothing is reloaded.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    onContactClick: (Int) -> Unit,
    viewModel: ContactsViewModel = viewModel()
) {
    // Turn the ViewModel's StateFlows into Compose State: when the flow emits a new value
    // the UI redraws automatically (and stops collecting while the app is in the background).
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contacts") }
            )
        }
    ) { paddingValues ->
        // paddingValues keeps our content from sliding under the top bar.
        when (val state = uiState) {
            UsersUiState.Loading -> {
                LoadingView(modifier = Modifier.padding(paddingValues))
            }

            is UsersUiState.Error -> {
                ErrorView(
                    message = state.message,
                    onRetry = viewModel::loadUsers,
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is UsersUiState.Success -> {
                ContactList(
                    users = state.users,
                    query = query,
                    onQueryChange = viewModel::onQueryChange,
                    onContactClick = onContactClick,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

// The search box on top of the list of contacts.
@Composable
private fun ContactList(
    users: List<User>,
    query: String,
    onQueryChange: (String) -> Unit,
    onContactClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Recomputed only when the users or the query change, not on every redraw.
    val filteredUsers = remember(users, query) {
        filterContacts(users, query)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Extension task: search field that filters contacts by name as you type.
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search by name") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                // Clear button, only shown when there is something to clear.
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true
        )

        if (filteredUsers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No contacts match \"$query\"")
            }
        } else {
            // LazyColumn only composes the rows that are visible on screen.
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filteredUsers,
                    key = { it.id } // stable identity for each row
                ) { user ->
                    ContactRow(
                        user = user,
                        onClick = {
                            onContactClick(user.id)
                        }
                    )
                }
            }
        }
    }
}

// Part 10: one row of the list: the name, with the email underneath as supporting text.
@Composable
fun ContactRow(
    user: User,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = user.name,
                fontWeight = FontWeight.SemiBold
            )
        },
        supportingContent = {
            Text(user.email)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
    HorizontalDivider()
}

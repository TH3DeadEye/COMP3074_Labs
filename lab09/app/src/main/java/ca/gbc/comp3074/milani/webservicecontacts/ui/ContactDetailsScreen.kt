package ca.gbc.comp3074.milani.webservicecontacts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.gbc.comp3074.milani.webservicecontacts.model.User

// Part 13: screen 2 - full record of one user.
// The request (GET /users/{id}) and the loading/error/success state live in
// ContactDetailsViewModel, which reads the userId from the navigation route itself.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsScreen(
    onBack: () -> Unit,
    viewModel: ContactDetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            ContactDetailsUiState.Loading -> {
                LoadingView(modifier = Modifier.padding(paddingValues))
            }

            is ContactDetailsUiState.Error -> {
                ErrorView(
                    message = state.message,
                    onRetry = viewModel::loadUser,
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is ContactDetailsUiState.Success -> {
                ContactDetails(
                    user = state.user,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

// Part 14: show EVERY field of the user (including nested address/geo/company).
// Phone, email, website and the map link are tappable rows with an icon (ActionRow).
@Composable
fun ContactDetails(
    user: User,
    modifier: Modifier = Modifier
) {
    // A Context is needed to start another app (dialer, email, browser, maps).
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            // The full record may not fit on screen, so make the column scrollable.
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = user.name,
            style = MaterialTheme.typography.headlineMedium
        )

        DetailRow("ID", user.id.toString())
        DetailRow("Username", user.username)

        // Tapping the email opens the email app (ACTION_SENDTO + mailto:).
        ActionRow(
            icon = Icons.Default.Email,
            label = "Email",
            value = user.email,
            onClick = { composeEmail(context, user.email) }
        )

        // Tapping the phone number opens the dialer (ACTION_DIAL + tel:).
        ActionRow(
            icon = Icons.Default.Phone,
            label = "Phone",
            value = user.phone,
            onClick = { dialPhoneNumber(context, user.phone) }
        )

        // Tapping the website opens the browser (ACTION_VIEW + https:).
        ActionRow(
            icon = Icons.Default.Home,
            label = "Website",
            value = user.website,
            onClick = { openWebsite(context, user.website) }
        )

        HorizontalDivider()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                "Address",
                style = MaterialTheme.typography.titleMedium
            )
        }
        DetailRow("Street", user.address.street)
        DetailRow("Suite", user.address.suite)
        DetailRow("City", user.address.city)
        DetailRow("Zip code", user.address.zipcode)
        DetailRow("Latitude", user.address.geo.lat)
        DetailRow("Longitude", user.address.geo.lng)

        // Tapping opens the coordinates in a maps app (ACTION_VIEW + geo:).
        ActionRow(
            icon = Icons.Default.Place,
            label = "Map",
            value = "Open in Maps",
            onClick = {
                openMap(
                    context = context,
                    lat = user.address.geo.lat,
                    lng = user.address.geo.lng,
                    label = user.name
                )
            }
        )

        HorizontalDivider()

        Text(
            "Company",
            style = MaterialTheme.typography.titleMedium
        )
        DetailRow("Name", user.company.name)
        DetailRow(
            "Catch phrase",
            user.company.catchPhrase
        )
        DetailRow("Business", user.company.bs)
    }
}

// Small reusable piece: a bold label with its value underneath.
@Composable
fun DetailRow(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Text(text = value)
    }
}

// Like DetailRow, but with an icon on the left and the value shown in the primary colour
// to signal that the whole row can be tapped.
@Composable
fun ActionRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

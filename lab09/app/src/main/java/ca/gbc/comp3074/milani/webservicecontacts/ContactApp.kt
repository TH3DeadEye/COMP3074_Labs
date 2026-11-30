package ca.gbc.comp3074.milani.webservicecontacts

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ca.gbc.comp3074.milani.webservicecontacts.ui.ContactDetailsScreen
import ca.gbc.comp3074.milani.webservicecontacts.ui.ContactListScreen

// Part 11: the navigation graph. Two destinations ("routes"):
//   "contacts"          -> the list
//   "details/{userId}"  -> details; {userId} is a placeholder filled in when we navigate
@Composable
fun ContactApp() {
    // The NavController keeps the back stack and performs navigate()/popBackStack().
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "contacts"
    ) {
        composable("contacts") {
            ContactListScreen(
                onContactClick = { userId ->
                    // e.g. userId = 3  ->  route "details/3"
                    navController.navigate(
                        "details/$userId"
                    )
                }
            )
        }

        composable(
            route = "details/{userId}"
        ) {
            // We no longer read {userId} here: ContactDetailsViewModel gets it from the route
            // (through its SavedStateHandle) and loads that user.
            ContactDetailsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

package ca.gbc.comp3074.milani.webservicecontacts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ca.gbc.comp3074.milani.webservicecontacts.ui.theme.WebServiceContactsTheme

// Part 16: the only Activity. It just hosts the Compose UI; ContactApp() holds the navigation.
class MainActivity : ComponentActivity() {
    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
        setContent {
            WebServiceContactsTheme {
                ContactApp()
            }
        }
    }
}

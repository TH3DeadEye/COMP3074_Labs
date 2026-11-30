package ca.gbc.comp3074.milani.webservicecontacts.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

// All the IMPLICIT Intents of the app. An implicit Intent does not name an app: it says what
// we want to do (action) and on what (a URI), and Android picks an app that can do it.
// Each Intent type needs a matching <queries> entry in AndroidManifest.xml (Android 11+).

// Part 15: ACTION_DIAL + tel:  -> phone app with the number filled in (user presses Call).
// ACTION_DIAL does not place the call itself, so no CALL_PHONE permission is needed.
fun dialPhoneNumber(
    context: Context,
    phoneNumber: String
) {
    // JSONPlaceholder numbers look like "1-770-736-8031 x56442". The " x56442" extension is
    // not part of a dialable tel: number, so drop it (and the space before it).
    val dialable = phoneNumber.substringBefore("x").trim()

    // Uri.fromParts("tel", number, null) builds "tel:<number>" and escapes special characters.
    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", dialable, null))
    launchIntent(context, intent, "No phone app found")
}

// Extension task: ACTION_SENDTO + mailto:  -> email app with the recipient filled in.
// (ACTION_SENDTO with mailto: only offers real email apps, not every "share" target.)
fun composeEmail(
    context: Context,
    email: String
) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null))
    launchIntent(context, intent, "No email app found")
}

// Extension task: ACTION_VIEW + https URL  -> browser.
fun openWebsite(
    context: Context,
    website: String
) {
    // The service gives "hildegard.org" with no scheme, and a browser needs one.
    val url = if (website.startsWith("http://") || website.startsWith("https://")) {
        website
    } else {
        "https://$website"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    launchIntent(context, intent, "No browser found")
}

// Extension task: ACTION_VIEW + geo:  -> maps app.
// geo:LAT,LNG?q=LAT,LNG(Label) centres the map on the point and drops a labelled pin.
fun openMap(
    context: Context,
    lat: String,
    lng: String,
    label: String
) {
    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    launchIntent(context, intent, "No maps app found")
}

// Only launch if some app can handle the Intent (an emulator may not have, say, an email app).
// Otherwise tell the user instead of crashing with ActivityNotFoundException.
private fun launchIntent(
    context: Context,
    intent: Intent,
    notFoundMessage: String
) {
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, notFoundMessage, Toast.LENGTH_SHORT).show()
    }
}

package ca.gbc.comp3074.milani.webservicecontacts.model

// These classes mirror the JSON returned by https://jsonplaceholder.typicode.com/users.
// Gson matches each JSON key to the Kotlin property with the SAME NAME, so the names
// below must not be changed (e.g. "catchPhrase" is spelled exactly like the JSON key).
// Nested JSON objects ("address", "geo", "company") become nested data classes.

data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val address: Address,
    val phone: String,
    val website: String,
    val company: Company
)

data class Address(
    val street: String,
    val suite: String,
    val city: String,
    val zipcode: String,
    val geo: Geo
)

// lat/lng are JSON strings (e.g. "-37.3159"), so they are Strings here, not Doubles.
data class Geo(
    val lat: String,
    val lng: String
)

data class Company(
    val name: String,
    val catchPhrase: String,
    val bs: String
)

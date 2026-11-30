package ca.gbc.comp3074.milani.webservicecontacts.network

import ca.gbc.comp3074.milani.webservicecontacts.model.User
import retrofit2.http.GET
import retrofit2.http.Path

// Retrofit turns this interface into a working HTTP client.
// Each function = one endpoint. "suspend" lets us call it from a coroutine
// so the network wait does not block (freeze) the UI thread.
interface JsonPlaceholderApi {

    // GET https://jsonplaceholder.typicode.com/users  -> JSON array -> List<User>
    @GET("users")
    suspend fun getUsers(): List<User>

    // GET https://jsonplaceholder.typicode.com/users/3  -> one JSON object -> User
    // {id} in the path is replaced by the value of the @Path("id") parameter.
    @GET("users/{id}")
    suspend fun getUser(
        @Path("id") id: Int
    ): User
}

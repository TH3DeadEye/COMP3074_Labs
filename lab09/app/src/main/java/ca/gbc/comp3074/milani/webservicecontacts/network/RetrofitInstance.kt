package ca.gbc.comp3074.milani.webservicecontacts.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// "object" = a singleton: one shared Retrofit client for the whole app.
object RetrofitInstance {

    // Retrofit REQUIRES the base URL to end with "/" (otherwise it throws at startup).
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // "by lazy" builds the client the first time it is used, then reuses it.
    val api: JsonPlaceholderApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Converts JSON text <-> Kotlin objects using Gson.
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JsonPlaceholderApi::class.java)
    }
}

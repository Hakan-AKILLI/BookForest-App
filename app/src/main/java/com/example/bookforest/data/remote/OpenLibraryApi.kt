package com.example.bookforest.data.remote

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface OpenLibraryApi {

    @Headers("User-Agent: BookForestAndroidApp/1.0")
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 8,
        @Query("fields") fields: String = "key,title,author_name,number_of_pages_median,subject"
    ): OpenLibraryResponse
}

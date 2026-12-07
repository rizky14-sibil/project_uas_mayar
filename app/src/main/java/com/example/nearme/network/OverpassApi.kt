package com.example.nearme.network

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface OverpassApi {
    @GET
    suspend fun cari(
        @Url url: String,
        @Query("data") query: String
    ): OverpassResponse
}


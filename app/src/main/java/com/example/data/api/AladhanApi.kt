package com.example.data.api

import retrofit2.http.GET
import retrofit2.http.Query

interface AladhanApi {
    @GET("v1/timingsByAddress")
    suspend fun getTimings(
        @Query("address") address: String = "Siwalan,Pekalongan,Indonesia",
        @Query("method") method: Int = 11
    ): AladhanResponse
}

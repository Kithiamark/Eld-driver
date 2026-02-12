package com.example.elddriver.data.api

import retrofit2.http.Body
import retrofit2.http.POST

interface SyncApi {

    @POST("/sync")
    suspend fun sync(
        @Body request: SyncRequest
    ): SyncResponse
}

package com.example.elddriver.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class UnassignedEvent(
    val id: Int,
    val start_time: String,
    val start_odometer: Double,
    val vehicle_id: Int
)

data class RejectReason(
    val reason: String
)

interface DriverApi {

    @GET("/driver/unassigned")
    suspend fun getUnassignedEvents(): List<UnassignedEvent>

    @POST("/driver/unassigned/{id}/claim")
    suspend fun claimEvent(
        @Path("id") id: Int
    ): Map<String, String>

    @POST("/driver/unassigned/{id}/reject")
    suspend fun rejectEvent(
        @Path("id") id: Int,
        @Body reason: RejectReason
    ): Map<String, String>
}

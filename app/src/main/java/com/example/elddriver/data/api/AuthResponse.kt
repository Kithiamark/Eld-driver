package com.example.elddriver.data.api

data class AuthResponse(
    val access_token: String,
    val token_type: String,
    val driver: DriverDto,
    val vehicle: VehicleDto?
)

data class DriverDto(
    val id: Long,
    val email: String,
    val full_name: String?,
    val license_number: String?
)

data class VehicleDto(
    val id: Long,
    val plate_number: String,
    val vin: String
)

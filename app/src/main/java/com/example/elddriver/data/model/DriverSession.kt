package com.example.elddriver.data.model

data class DriverSession(
    val driverId: Long,
    val email: String,
    val fullName: String?,
    val licenseNumber: String?,
    val vehicleId: Long?,
    val plateNumber: String?,
    val vin: String?
)

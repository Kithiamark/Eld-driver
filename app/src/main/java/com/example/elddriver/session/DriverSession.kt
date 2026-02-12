package com.example.elddriver.session

data class DriverSession(
    val driverId: Int,
    val email: String,
    val fullName: String?,
    val licenseNumber: String?,
    val vehicleId: Int?,
    val plateNumber: String?,
    val vin: String?
)

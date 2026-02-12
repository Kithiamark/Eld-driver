package com.example.elddriver.data.api

data class AuthRequest(
    val email: String,
    val password: String,
    val totp_code: String? = null
)

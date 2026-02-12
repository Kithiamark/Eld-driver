package com.example.elddriver.ui.auth

import com.example.elddriver.data.api.UnassignedEvent

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val token: String) : AuthState()
    data class Error(val message: String) : AuthState()
    data class UnassignedCheck(val token: String, val events: List<UnassignedEvent>) : AuthState()
}

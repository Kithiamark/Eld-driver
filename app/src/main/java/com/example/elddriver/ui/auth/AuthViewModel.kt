package com.example.elddriver.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.elddriver.data.api.ApiClient
import com.example.elddriver.data.api.AuthRequest
import com.example.elddriver.data.api.RejectReason
import com.example.elddriver.session.DriverSession
import com.example.elddriver.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                // Fix: Pass AuthRequest object instead of separate arguments
                val response = ApiClient.authApi.login(AuthRequest(email, password))

                // ✅ BUILD SESSION (Long → Int conversion)
                val session = DriverSession(
                    driverId = response.driver.id.toInt(),
                    email = response.driver.email,
                    fullName = response.driver.full_name,
                    licenseNumber = response.driver.license_number,
                    vehicleId = response.vehicle?.id?.toInt(),
                    plateNumber = response.vehicle?.plate_number,
                    vin = response.vehicle?.vin
                )

                // ✅ SAVE SESSION + TOKEN
                SessionManager.saveSession(
                    context = context,
                    token = response.access_token,
                    session = session
                )

                // Check for Unassigned Driving (FMCSA Requirement)
                try {
                    val events = ApiClient.driverApi.getUnassignedEvents()
                    if (events.isNotEmpty()) {
                        _state.value = AuthState.UnassignedCheck(response.access_token, events)
                    } else {
                        _state.value = AuthState.Success(response.access_token)
                    }
                } catch (e: Exception) {
                    // Fallback to success if check fails (don't block login, but maybe log error)
                    _state.value = AuthState.Success(response.access_token)
                }

            } catch (e: Exception) {
                _state.value = AuthState.Error(
                    e.message ?: "Invalid email or password"
                )
            }
        }
    }

    fun claimEvent(id: Int) {
        viewModelScope.launch {
            try {
                ApiClient.driverApi.claimEvent(id)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun rejectEvent(id: Int, reason: String) {
        viewModelScope.launch {
            try {
                ApiClient.driverApi.rejectEvent(id, RejectReason(reason))
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun completeLogin(token: String) {
        _state.value = AuthState.Success(token)
    }

    fun reset() {
        _state.value = AuthState.Idle
    }
}

package com.example.elddriver.eld


object EldServiceBridge {

    @Volatile
    var drivingStateManager: DrivingStateManager? = null

    fun setManualState(state: DrivingState) {
        drivingStateManager?.setManualState(state)
    }
}

package com.example.elddriver.eld

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object InspectionModeManager {

    private val _inspectionActive = MutableStateFlow(false)
    val inspectionActive: StateFlow<Boolean> = _inspectionActive

    fun enterInspection() {
        _inspectionActive.value = true
    }

    fun exitInspection() {
        _inspectionActive.value = false
    }

    fun isInspectionActive(): Boolean {
        return _inspectionActive.value
    }
}

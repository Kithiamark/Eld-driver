package com.example.elddriver.ui.inspection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.eld.HosCalculator
import com.example.elddriver.eld.InspectionSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit

class InspectionViewModel(
    private val db: EldDatabase
) : ViewModel() {

    /* ---------- SUMMARY ---------- */

    private val _summary =
        MutableStateFlow<InspectionSummary?>(null)
    val summary: StateFlow<InspectionSummary?> = _summary

    /* ---------- PHOTOS ---------- */

    private val _photos =
        MutableStateFlow<List<File>>(emptyList())
    val photos: StateFlow<List<File>> = _photos

    init {
        loadInspectionData()
    }

    /**
     * Inspection data is calculated from
     * a fixed 8-day window and is NOT reactive.
     */
    private fun loadInspectionData() {
        viewModelScope.launch {

            val now = System.currentTimeMillis()
            val inspectionStart =
                now - TimeUnit.DAYS.toMillis(8)

            val logs = db.eldLogDao()
                .getForInspection(
                    start = inspectionStart,
                    end = now
                )

            if (logs.isEmpty()) return@launch

            val hos = HosCalculator.calculate(
                logs = logs,
                now = now
            )

            val latestDutyLog =
                logs.lastOrNull {
                    it.eventType.name == "DUTY_STATUS"
                } ?: logs.last()

            _summary.value = InspectionSummary(
                currentStatus = latestDutyLog.state,

                drivingRemainingMin =
                    hos.drivingRemainingMin,

                dutyRemainingMin =
                    hos.dutyRemainingMin,

                /**
                 * Inspection seconds are DERIVED
                 * (not used for live clocks)
                 */
                drivingRemainingSec =
                    hos.drivingRemainingMin * 60L,

                violated = hos.violated
            )
        }
    }

    /* ---------- PHOTOS ---------- */

    fun attachPhoto(file: File) {
        viewModelScope.launch {
            _photos.value = _photos.value + file
        }
    }

    fun photoCount(): Int = _photos.value.size
}

package com.example.elddriver.ui.inspection

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.session.DriverSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class InspectionExportViewModel(
    private val db: EldDatabase
) : ViewModel() {

    private val _exportFile = MutableStateFlow<File?>(null)
    val exportFile: StateFlow<File?> = _exportFile

    fun exportPdf(
        context: Context,
        session: DriverSession
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = InspectionExportService.exportPdf(
                context = context,
                db = db,
                session = session
            )
            _exportFile.value = file
        }
    }

    fun exportJson(
        context: Context,
        session: DriverSession
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = InspectionExportService.exportJson(
                context = context,
                db = db,
                session = session
            )
            _exportFile.value = file
        }
    }

    fun clear() {
        _exportFile.value = null
    }
}

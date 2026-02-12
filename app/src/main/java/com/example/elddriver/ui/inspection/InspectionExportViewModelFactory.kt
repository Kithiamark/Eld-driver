package com.example.elddriver.ui.inspection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.elddriver.db.EldDatabase

class InspectionExportViewModelFactory(
    private val db: EldDatabase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InspectionExportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InspectionExportViewModel(db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

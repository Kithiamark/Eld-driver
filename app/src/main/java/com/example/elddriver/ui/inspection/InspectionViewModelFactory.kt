package com.example.elddriver.ui.inspection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.elddriver.db.EldDatabase

class InspectionViewModelFactory(
    private val db: EldDatabase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InspectionViewModel::class.java)) {
            return InspectionViewModel(db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

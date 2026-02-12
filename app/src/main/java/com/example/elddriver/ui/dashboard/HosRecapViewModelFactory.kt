package com.example.elddriver.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.elddriver.db.EldDatabase

class HosRecapViewModelFactory(
    private val db: EldDatabase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HosRecapViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HosRecapViewModel(db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

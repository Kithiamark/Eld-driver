package com.example.elddriver.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.elddriver.db.EldDatabase

class LogsViewModelFactory(
    private val db: EldDatabase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LogsViewModel::class.java)) {
            return LogsViewModel(db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

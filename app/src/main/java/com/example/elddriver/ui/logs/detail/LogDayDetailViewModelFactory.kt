package com.example.elddriver.ui.logs.detail

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.elddriver.db.EldDatabase
import java.time.LocalDate

class LogDayDetailViewModelFactory(
    private val application: Application,
    private val db: EldDatabase,
    private val date: LocalDate
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LogDayDetailViewModel::class.java)) {
            return LogDayDetailViewModel(
                application = application,
                db = db,
                date = date
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

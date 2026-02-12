package com.example.elddriver.ui.logs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.ui.logs.model.LogDay

@Composable
fun LogsRoute(
    db: EldDatabase,
    onBack: () -> Unit,
    onOpenDay: (LogDay) -> Unit
) {
    val vm: LogsViewModel = viewModel(
        factory = LogsViewModelFactory(db)
    )

    val days by vm.days.collectAsState()

    LogsScreen(
        days = days,
        onOpenDay = onOpenDay,
        onBack = onBack
    )
}

package com.example.elddriver.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.session.DriverSession

@Composable
fun DashboardRoute(
    session: DriverSession,
    onInspect: () -> Unit,
    onLogout: () -> Unit,
    onHosRecap: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current

    // NOTE: acceptable for now; can be lifted to AppNav later
    val db = EldDatabase.get(context)

    val vm: DashboardViewModel = viewModel(
        factory = DashboardViewModelFactory(db)
    )

    // Collect state (MINUTES ONLY — NO SECONDS)
    val minutesRemaining by vm.minutesRemaining.collectAsState()
    val dutyLabel by vm.dutyLabel.collectAsState()
    val isDriving by vm.isDriving.collectAsState()
    val speedHistory by vm.speedHistory.collectAsState()
    val path by vm.path.collectAsState()
    val hosClocks by vm.hosClocks.collectAsState()
    val inspectionActive by vm.inspectionActive.collectAsState(initial = false)

    DashboardScreen(
        minutesRemaining = minutesRemaining,
        dutyLabel = dutyLabel,
        isDriving = isDriving,
        speedHistory = speedHistory,
        path = path,
        hosClocks = hosClocks,
        session = session,
        inspectionActive = inspectionActive,

        onInspect = onInspect,
        onLogout = onLogout,
        onHosRecap = onHosRecap,
        onOpenLogs = onOpenLogs,
        onOpenSettings = onOpenSettings,

        onDutyChange = vm::changeDutyStatus,

        onSleep = {
            vm.changeDutyStatus("SLEEPER")
        }
    )
}

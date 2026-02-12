package com.example.elddriver.ui.navigation

import android.app.Application
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.eld.InspectionModeManager
import com.example.elddriver.security.SecurePrefs
import com.example.elddriver.session.SessionManager
import com.example.elddriver.ui.auth.AuthViewModel
import com.example.elddriver.ui.dashboard.DashboardRoute
import com.example.elddriver.ui.dashboard.HosRecapScreen
import com.example.elddriver.ui.dashboard.HosRecapViewModel
import com.example.elddriver.ui.dashboard.HosRecapViewModelFactory
import com.example.elddriver.ui.inspection.InspectionRoute
import com.example.elddriver.ui.login.LoginScreen
import com.example.elddriver.ui.logs.LogsRoute
import com.example.elddriver.ui.logs.detail.LogDayDetailScreen
import com.example.elddriver.ui.logs.detail.LogDayDetailViewModel
import com.example.elddriver.ui.logs.detail.LogDayDetailViewModelFactory
import com.example.elddriver.ui.settings.SettingsScreen
import com.example.elddriver.ui.dot.DotSubmissionScreen
import java.time.LocalDate
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.elddriver.sync.SyncWorker

/* ---------- ROUTES ---------- */

sealed class AppRoute(val route: String) {
    object Login : AppRoute("login")
    object Dashboard : AppRoute("dashboard")
    object Logs : AppRoute("logs")
    object HosRecap : AppRoute("hos_recap")
    object Inspect : AppRoute("inspect")
    object Settings : AppRoute("settings")
    data class LogDay(val date: String) : AppRoute("logs/$date")
}

@Composable
fun AppNav(
    onLoginSuccess: (String) -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val db = remember { EldDatabase.get(context) }

    val inspectionActive by InspectionModeManager.inspectionActive.collectAsState()

    val startDestination =
        if (SessionManager.getSession(context) == null)
            AppRoute.Login.route
        else
            AppRoute.Dashboard.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        /* ---------- LOGIN ---------- */

        composable(AppRoute.Login.route) {
            val authVm: AuthViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return AuthViewModel(context.applicationContext) as T
                    }
                }
            )

            LoginScreen(
                viewModel = authVm,
                onLoginSuccess = { token ->
                    onLoginSuccess(token)
                    navController.navigate(AppRoute.Dashboard.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        /* ---------- DASHBOARD ---------- */

        composable(AppRoute.Dashboard.route) {
            val session = SessionManager.getSession(context)

            if (session == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.Dashboard.route) { inclusive = true }
                    }
                }
                return@composable
            }

            DashboardRoute(
                session = session,
                onInspect = {
                    navController.navigate(AppRoute.Inspect.route)
                },
                onHosRecap = {
                    navController.navigate(AppRoute.HosRecap.route)
                },
                onOpenLogs = {
                    navController.navigate(AppRoute.Logs.route)
                },
                onOpenSettings = {
                    if (!inspectionActive) {
                        navController.navigate(AppRoute.Settings.route)
                    }
                },
                onLogout = {
                    if (!inspectionActive) {
                        SessionManager.clear(context)
                        SecurePrefs.clear(context)
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(AppRoute.Dashboard.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        /* ---------- LOGS ---------- */

        composable(AppRoute.Logs.route) {
            LogsRoute(
                db = db,
                onBack = { navController.popBackStack() },
                onOpenDay = { day ->
                    navController.navigate(
                        AppRoute.LogDay(day.date.toString()).route
                    )
                }
            )
        }

        composable(
            route = "logs/{date}",
            arguments = listOf(navArgument("date") { type = NavType.StringType })
        ) { entry ->
            val date = LocalDate.parse(entry.arguments!!.getString("date")!!)
            val vm: LogDayDetailViewModel = viewModel(
                factory = LogDayDetailViewModelFactory(
                    application = context.applicationContext as Application,
                    db = db,
                    date = date
                )
            )


            LogDayDetailScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        /* ---------- HOS RECAP ---------- */

        composable(AppRoute.HosRecap.route) {
            val vm: HosRecapViewModel = viewModel(
                factory = HosRecapViewModelFactory(db)
            )

            HosRecapScreen(
                days = vm.days.collectAsState().value,
                onBack = { navController.popBackStack() }
            )
        }

        /* ---------- SETTINGS ---------- */

        composable(AppRoute.Settings.route) {
            SettingsScreen(
                context = context,
                onBack = { navController.popBackStack() },
                onForceSync = {
                    if (!inspectionActive) {
                        WorkManager.getInstance(context)
                            .enqueue(
                                OneTimeWorkRequestBuilder<SyncWorker>().build()
                            )
                    }
                },
                onDotExport = {
                    if (!inspectionActive) {
                        navController.navigate("dot_export")
                    }
                }
            )
    }

        /* ---------- INSPECTION ---------- */

        composable(AppRoute.Inspect.route) {
            InspectionRoute(
                db = db,
                onBack = { navController.popBackStack() }
            )
        }

        composable("dot_export") {
            DotSubmissionScreen(
                db = db,
                onBack = { navController.popBackStack() }
            )
        }

    }
}

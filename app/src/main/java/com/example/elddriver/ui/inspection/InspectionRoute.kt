package com.example.elddriver.ui.inspection

import android.content.Intent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.FileProvider
import com.example.elddriver.camera.CameraCapture
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.eld.InspectionModeManager
import com.example.elddriver.session.SessionManager

@Composable
fun InspectionRoute(
    db: EldDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val inspectionVm: InspectionViewModel = viewModel(
        factory = InspectionViewModelFactory(db)
    )

    val exportVm: InspectionExportViewModel = viewModel(
        factory = InspectionExportViewModelFactory(db)
    )

    val session = SessionManager.getSession(context) ?: return

    val camera = remember {
        CameraCapture(context, lifecycleOwner)
    }

    /* 🔒 INSPECTION MODE LIFECYCLE (FIXED) */
    DisposableEffect(Unit) {
        InspectionModeManager.enterInspection()
        camera.start()

        onDispose {
            InspectionModeManager.exitInspection()
        }
    }

    InspectionScreen(
        summary = inspectionVm.summary.collectAsState().value,
        onBack = onBack,
        onCapturePhoto = {
            camera.capture { file ->
                inspectionVm.attachPhoto(file)
            }
        },
        onExport = {
            exportVm.exportPdf(context, session)
        }
    )

    /* ---------- EXPORT SIDE EFFECT ---------- */

    val exportFile by exportVm.exportFile.collectAsState()

    exportFile?.let { file ->
        LaunchedEffect(file) {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(
                Intent.createChooser(intent, "Share Inspection Export")
            )

            exportVm.clear()
        }
    }
}

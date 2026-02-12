package com.example.elddriver.ui.dot

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DotSubmissionScreen(
    db: EldDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val session = SessionManager.getSession(context)
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("DOT Submission") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "Export ELD records for DOT inspection.",
                style = MaterialTheme.typography.bodyMedium
            )

            Button(
                onClick = {
                    if (session == null) return@Button

                    scope.launch(Dispatchers.IO) {

                        val file = DotExportService.exportLogs(
                            context = context,
                            db = db,
                            session = session
                        )

                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.provider",
                            file
                        )

                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }

                        context.startActivity(
                            Intent.createChooser(
                                intent,
                                "Share DOT Export"
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = session != null
            ) {
                Text("Export DOT Logs")
            }
        }
    }
}

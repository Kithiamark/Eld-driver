package com.example.elddriver.eld.export

import android.content.Context
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.session.DriverSession
import com.google.gson.Gson
import java.io.File

class DotExportService(
    private val context: Context,
    private val db: EldDatabase
) {

    private val gson = Gson()

    suspend fun exportLast7DaysJson(
        session: DriverSession
    ): File {

        val export = DotExportBuilder(db)
            .buildLast7Days(session)

        val json = gson.toJson(export)

        val file = File(
            context.cacheDir,
            "dot_export_last_7_days.json"
        )

        file.writeText(json)
        return file
    }
}

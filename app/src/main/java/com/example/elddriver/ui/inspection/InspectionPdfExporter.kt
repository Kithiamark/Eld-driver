package com.example.elddriver.ui.inspection

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.session.DriverSession
import com.example.elddriver.eld.HosCalculator
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object InspectionPdfExporter {

    /**
     * DOT inspection PDF export
     * MUST be called from a background coroutine
     */
    suspend fun exportPdf(
        context: Context,
        db: EldDatabase,
        session: DriverSession
    ): File {

        val now = System.currentTimeMillis()
        val eightDaysAgo = now - (8L * 24 * 60 * 60 * 1000)

        val logs = db.eldLogDao()
            .getForInspection(
                start = eightDaysAgo,
                end = now
            )

        val document = PdfDocument()

        val paint = Paint()
        val titlePaint = Paint().apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
        }
        val normalPaint = Paint().apply { textSize = 12f }
        val monoPaint = Paint().apply {
            textSize = 10f
            typeface = Typeface.MONOSPACE
        }

        var pageNumber = 1
        var y = 40

        fun newPage(): PdfDocument.Page {
            val pageInfo =
                PdfDocument.PageInfo.Builder(595, 842, pageNumber++).create()
            val page = document.startPage(pageInfo)
            y = 40
            return page
        }

        /* ---------- PAGE 1: HEADER ---------- */

        var page = newPage()
        val canvas = page.canvas

        canvas.drawText("ELD INSPECTION REPORT", 40f, y.toFloat(), titlePaint)
        y += 30

        val date =
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                .format(Date(now))

        canvas.drawText("Generated: $date", 40f, y.toFloat(), normalPaint)
        y += 20

        canvas.drawText("Driver: ${session.fullName}", 40f, y.toFloat(), normalPaint)
        y += 16
        canvas.drawText("License: ${session.licenseNumber}", 40f, y.toFloat(), normalPaint)
        y += 16
        canvas.drawText("Vehicle: ${session.plateNumber}", 40f, y.toFloat(), normalPaint)
        y += 16
        canvas.drawText("VIN: ${session.vin}", 40f, y.toFloat(), normalPaint)
        y += 30

        canvas.drawLine(40f, y.toFloat(), 555f, y.toFloat(), paint)
        y += 20

        /* ---------- HOS SUMMARY ---------- */

        val hos = HosCalculator.calculate(logs, now)

        canvas.drawText("HOS SUMMARY", 40f, y.toFloat(), titlePaint)
        y += 20

        fun line(text: String) {
            canvas.drawText(text, 40f, y.toFloat(), normalPaint)
            y += 14
        }

        line("Break Remaining: ${hos.breakRemainingMin} min (8h)")
        line("Driving Remaining: ${hos.drivingRemainingMin} min (11h)")
        line("Duty Remaining: ${hos.dutyRemainingMin} min (14h)")
        line("Cycle Remaining: ${hos.cycleRemainingMin} min (70h)")
        y += 10

        if (hos.violated) {
            canvas.drawText(
                "⚠ HOURS OF SERVICE VIOLATION PRESENT",
                40f,
                y.toFloat(),
                Paint().apply {
                    color = Color.RED
                    textSize = 12f
                    typeface = Typeface.DEFAULT_BOLD
                }
            )
            y += 20
        }

        document.finishPage(page)

        /* ---------- LOG PAGES ---------- */

        page = newPage()
        var logCanvas = page.canvas

        logCanvas.drawText(
            "Time     Status     Lat        Lon        Speed",
            40f,
            y.toFloat(),
            monoPaint
        )
        y += 14

        val timeFmt = SimpleDateFormat("HH:mm", Locale.US)

        for (log in logs) {

            if (y > 800) {
                document.finishPage(page)
                page = newPage()
                logCanvas = page.canvas
            }

            val row = String.format(
                "%-8s %-10s %-9.4f %-9.4f %5.1f",
                timeFmt.format(Date(log.timestamp)),
                log.state.name,
                log.latitude,
                log.longitude,
                log.speedKmh
            )

            logCanvas.drawText(row, 40f, y.toFloat(), monoPaint)
            y += 12
        }

        document.finishPage(page)

        /* ---------- SIGNATURE PAGE ---------- */

        page = newPage()
        val signCanvas = page.canvas

        signCanvas.drawText("Driver Signature:", 40f, y.toFloat(), normalPaint)
        y += 30
        signCanvas.drawLine(40f, y.toFloat(), 400f, y.toFloat(), paint)
        y += 40

        signCanvas.drawText("Inspector Name:", 40f, y.toFloat(), normalPaint)
        y += 30
        signCanvas.drawLine(40f, y.toFloat(), 400f, y.toFloat(), paint)

        document.finishPage(page)

        val file = File(
            context.cacheDir,
            "eld_inspection_${System.currentTimeMillis()}.pdf"
        )

        document.writeTo(file.outputStream())
        document.close()

        return file
    }
}

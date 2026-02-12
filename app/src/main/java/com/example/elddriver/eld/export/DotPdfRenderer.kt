package com.example.elddriver.eld.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

class DotPdfRenderer(
    private val context: Context
) {

    fun render(
        export: DotExport
    ): File {

        val pdf = PdfDocument()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 14f
            isFakeBoldText = true
        }

        var pageNumber = 1

        /* ================= PAGE 1: DRIVER & VEHICLE ================= */

        var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber++).create()
        var page = pdf.startPage(pageInfo)
        var canvas = page.canvas

        var y = 40

        canvas.drawText("ELD RECORD OF DUTY STATUS", 40f, y.toFloat(), bold)
        y += 30

        paint.textSize = 12f
        canvas.drawText("Driver:", 40f, y.toFloat(), paint)
        canvas.drawText(export.driver.name ?: "-", 140f, y.toFloat(), paint)
        y += 20

        canvas.drawText("License:", 40f, y.toFloat(), paint)
        canvas.drawText(export.driver.licenseNumber ?: "-", 140f, y.toFloat(), paint)
        y += 20

        canvas.drawText("Vehicle:", 40f, y.toFloat(), paint)
        canvas.drawText(
            export.vehicle?.plateNumber ?: "No Vehicle",
            140f,
            y.toFloat(),
            paint
        )
        y += 20

        canvas.drawText("VIN:", 40f, y.toFloat(), paint)
        canvas.drawText(export.vehicle?.vin ?: "-", 140f, y.toFloat(), paint)
        y += 30

        canvas.drawText(
            "This document contains ELD records compliant with FMCSA 49 CFR §395.",
            40f,
            y.toFloat(),
            paint
        )

        pdf.finishPage(page)

        /* ================= DAILY LOG PAGES ================= */

        val dateFmt = DateTimeFormatter.ofPattern("MMM dd, yyyy")

        export.days.forEach { day ->

            pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber++).create()
            page = pdf.startPage(pageInfo)
            canvas = page.canvas

            y = 40

            canvas.drawText(
                "Date: ${day.date.format(dateFmt)}",
                40f,
                y.toFloat(),
                bold
            )
            y += 20

            canvas.drawText(
                "HOS — Drive: ${day.hosSummary.drivingRemainingMin}m | " +
                        "Duty: ${day.hosSummary.dutyRemainingMin}m | " +
                        "Cycle: ${day.hosSummary.cycleRemainingMin}m | " +
                        "Break: ${day.hosSummary.breakRemainingMin}m",
                40f,
                y.toFloat(),
                paint
            )

            y += 25

            if (day.hosSummary.violated) {
                canvas.drawText(
                    "⚠ HOS VIOLATION",
                    40f,
                    y.toFloat(),
                    bold
                )
                y += 20
            }

            /* ---------- TABLE HEADER ---------- */

            canvas.drawText("Time", 40f, y.toFloat(), bold)
            canvas.drawText("Status", 120f, y.toFloat(), bold)
            canvas.drawText("Location", 220f, y.toFloat(), bold)
            canvas.drawText("Speed", 420f, y.toFloat(), bold)
            y += 15

            /* ---------- LOG ROWS ---------- */

            day.logs.forEach { log ->

                if (y > 800) {
                    pdf.finishPage(page)
                    pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber++).create()
                    page = pdf.startPage(pageInfo)
                    canvas = page.canvas
                    y = 40
                }

                val time = java.time.Instant
                    .ofEpochMilli(log.timestamp)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalTime()
                    .toString()

                canvas.drawText(time, 40f, y.toFloat(), paint)
                canvas.drawText(log.state.name, 120f, y.toFloat(), paint)
                canvas.drawText(
                    "${log.latitude.roundToInt()}, ${log.longitude.roundToInt()}",
                    220f,
                    y.toFloat(),
                    paint
                )
                canvas.drawText("${log.speedKmh.roundToInt()} km/h", 420f, y.toFloat(), paint)

                y += 15
            }

            pdf.finishPage(page)
        }

        /* ================= SAVE FILE ================= */

        val file = File(
            context.cacheDir,
            "DOT_Inspection_${System.currentTimeMillis()}.pdf"
        )

        file.outputStream().use {
            pdf.writeTo(it)
        }

        pdf.close()
        return file
    }
}

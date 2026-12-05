package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.NegotiationEntity
import com.example.data.local.VehicleEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    fun generateVehiclePdf(context: Context, vehicle: VehicleEntity): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        drawHeader(canvas, "FICHE TECHNIQUE OFFICIELLE")

        val titlePaint = Paint().apply {
            color = Color.parseColor("#111116")
            textSize = 22f
            isFakeBoldText = true
        }
        val labelPaint = Paint().apply {
            color = Color.parseColor("#7A5C12")
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#222228")
            textSize = 13f
        }

        var y = 145f
        canvas.drawText(vehicle.displayTitle, 42f, y, titlePaint)
        y += 26f
        canvas.drawText("Référence : ${vehicle.reference}   •   Statut : ${availabilityLabelFr(vehicle.availability)}", 42f, y, labelPaint)
        y += 32f
        canvas.drawText("Prix Showroom : ${formatPriceFcfa(vehicle.priceFcfa)}", 42f, y, titlePaint)
        y += 34f

        val specs = buildList {
            add("Type" to vehicleTypeLabelFr(vehicle.vehicleType))
            add("Marque & Modèle" to "${vehicle.brand} ${vehicle.model}")
            add("Version" to vehicle.version)
            add("Année" to vehicle.year.toString())
            add("Kilométrage" to formatMileage(vehicle.mileageKm))
            add("Carburant / Énergie" to vehicle.fuel)
            add("Transmission" to vehicle.transmission)
            if (vehicle.engineOrBatterySpec.isNotBlank()) {
                add("Moteur / Batterie" to vehicle.engineOrBatterySpec)
            }
            if (vehicle.batteryRangeKm > 0) {
                add("Autonomie" to "${vehicle.batteryRangeKm} km")
            }
            if (vehicle.payloadKg > 0) {
                add("Charge utile" to "${vehicle.payloadKg} kg")
            }
            add("Couleur" to vehicle.color)
            add("État général" to vehicle.condition)
            add("Catégorie" to vehicle.category)
        }
        specs.forEach { (k, v) ->
            canvas.drawText("$k :", 42f, y, labelPaint)
            canvas.drawText(v, 220f, y, bodyPaint)
            y += 22f
        }

        y += 18f
        canvas.drawText("Description certifiée par NDAO'AUTO :", 42f, y, labelPaint)
        y += 22f
        drawWrappedText(canvas, vehicle.description, 42f, y, 510f, bodyPaint)

        drawFooter(canvas)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "NDAO_AUTO_${vehicle.reference}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun generateAgreementPdf(context: Context, neg: NegotiationEntity): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        drawHeader(canvas, "FICHE D'ACCORD COMMERCIAL")

        val titlePaint = Paint().apply {
            color = Color.parseColor("#111116")
            textSize = 20f
            isFakeBoldText = true
        }
        val labelPaint = Paint().apply {
            color = Color.parseColor("#7A5C12")
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#222228")
            textSize = 13f
        }

        var y = 150f
        canvas.drawText("Code d'accord : ${neg.agreementCode ?: "EN ATTENTE"}", 42f, y, titlePaint)
        y += 32f
        val rows = listOf(
            "Client" to neg.userName,
            "Véhicule" to "${neg.vehicleTitle} (${neg.vehicleRef})",
            "Prix initial affiché" to formatPriceFcfa(neg.initialPriceFcfa),
            "Montant convenu" to formatPriceFcfa(neg.counterPriceFcfa ?: neg.proposedPriceFcfa),
            "Statut" to neg.status,
            "Date de validation" to SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(neg.updatedAt))
        )
        rows.forEach { (k, v) ->
            canvas.drawText("$k :", 42f, y, labelPaint)
            canvas.drawText(v, 220f, y, bodyPaint)
            y += 26f
        }
        y += 20f
        canvas.drawText("Historique de négociation :", 42f, y, labelPaint)
        y += 22f
        neg.historyLog.lines().forEach { line ->
            canvas.drawText(line, 42f, y, bodyPaint)
            y += 20f
        }

        drawFooter(canvas)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "Accord_${neg.agreementCode ?: neg.id}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun sharePdfFile(context: Context, file: File, title: String) {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    private fun drawHeader(canvas: Canvas, subtitle: String) {
        val bgPaint = Paint().apply { color = Color.parseColor("#0B0B0D") }
        canvas.drawRect(0f, 0f, 595f, 105f, bgPaint)

        val goldPaint = Paint().apply {
            color = Color.parseColor("#D4AF37")
            textSize = 26f
            isFakeBoldText = true
        }
        val subPaint = Paint().apply {
            color = Color.parseColor("#F4F1E8")
            textSize = 12f
        }
        canvas.drawText("NDAO'AUTO", 42f, 52f, goldPaint)
        canvas.drawText(subtitle, 42f, 78f, subPaint)
    }

    private fun drawFooter(canvas: Canvas) {
        val linePaint = Paint().apply {
            color = Color.parseColor("#D4AF37")
            strokeWidth = 2f
        }
        canvas.drawLine(42f, 780f, 553f, 780f, linePaint)
        val footPaint = Paint().apply {
            color = Color.parseColor("#5D5D69")
            textSize = 10f
        }
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())
        canvas.drawText("Document officiel NDAO'AUTO • Généré le $dateStr • Direction Tél: 777308383", 42f, 804f, footPaint)
    }

    private fun drawWrappedText(canvas: Canvas, text: String, x: Float, startY: Float, maxWidth: Float, paint: Paint) {
        var y = startY
        var currentLine = ""
        text.split(" ").forEach { word ->
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
            } else {
                canvas.drawText(currentLine, x, y, paint)
                y += 18f
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, y, paint)
        }
    }
}

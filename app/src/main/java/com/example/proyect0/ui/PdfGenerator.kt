package com.example.proyect0.ui

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.proyect0.data.Carga
import com.example.proyect0.data.Usuario
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerador {

    private const val ANCHO = 595
    private const val ALTO = 842
    private const val MARGEN = 40f

    fun generar(cargas: List<Carga>, titulo: String, archivo: File) {
        val pdf = PdfDocument()
        val pTitulo = Paint().apply { textSize = 18f; isFakeBoldText = true }
        val pTexto = Paint().apply { textSize = 11f }
        val pNegrita = Paint().apply { textSize = 11f; isFakeBoldText = true }
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        var numPagina = 1
        var pagina = pdf.startPage(PdfDocument.PageInfo.Builder(ANCHO, ALTO, numPagina).create())
        var y = MARGEN + 10f

        fun dibujarEncabezadoTabla() {
            val c = pagina.canvas
            c.drawText("Fecha", 40f, y, pNegrita)
            c.drawText("Km", 170f, y, pNegrita)
            c.drawText("Litros", 250f, y, pNegrita)
//            c.drawText("Presupuesto", 330f, y, pNegrita)
            c.drawText("Costo", 450f, y, pNegrita)
            y += 18f
        }

        fun nuevaPaginaSiHaceFalta() {
            if (y > ALTO - MARGEN) {
                pdf.finishPage(pagina)
                numPagina++
                pagina = pdf.startPage(PdfDocument.PageInfo.Builder(ANCHO, ALTO, numPagina).create())
                y = MARGEN + 10f
                dibujarEncabezadoTabla()
            }
        }

        pagina.canvas.drawText(titulo, MARGEN, y, pTitulo)
        y += 30f
        dibujarEncabezadoTabla()

        var totalCosto = 0.0
        var totalLitros = 0.0

        for (carga in cargas) {
            nuevaPaginaSiHaceFalta()
            val c = pagina.canvas
            c.drawText(sdf.format(Date(carga.fecha)), 40f, y, pTexto)
            c.drawText("${carga.kilometraje}", 170f, y, pTexto)
            c.drawText("%.2f".format(carga.litros), 250f, y, pTexto)
//            c.drawText("\$%.2f".format(carga.presupuesto), 330f, y, pTexto)
            c.drawText("\$%.2f".format(carga.costo), 450f, y, pTexto)
            y += 16f
            totalCosto += carga.costo
            totalLitros += carga.litros
        }

        y += 14f
        nuevaPaginaSiHaceFalta()
        pagina.canvas.drawText(
            "Total: ${cargas.size} cargas, ${"%.2f".format(totalLitros)} L, \$${"%.2f".format(totalCosto)}",
            MARGEN, y, pNegrita
        )

        pdf.finishPage(pagina)
        archivo.outputStream().use { pdf.writeTo(it) }
        pdf.close()
    }
}

fun compartirPdf(context: Context, archivo: File) {
    val uri = FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", archivo
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir reporte"))
}


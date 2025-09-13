package com.example.inventorysystem.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.inventorysystem.data.InventoryItem
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.*

object ExportUtil {

    /**
     * Create a CSV file from the provided items and return the absolute path.
     * Writes a UTF-8 BOM so Excel detects UTF-8 properly.
     */
    fun createCsv(context: Context, items: List<InventoryItem>, fileName: String): String {
        val file = File(context.cacheDir, "$fileName.csv")
        FileOutputStream(file).use { fos ->
            // Write UTF-8 BOM
            fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            val header = listOf("ID","FileId","ItemName","DateOfImport","Seller","Quantity","CostPrice","SellingPrice","CGST","IGST","SGST")
            fos.write(header.joinToString(",").toByteArray(StandardCharsets.UTF_8))
            fos.write("\n".toByteArray(StandardCharsets.UTF_8))
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            for (item in items) {
                val dateStr = try { sdf.format(item.dateOfImport) } catch (_: Exception) { "" }
                val row = listOf(
                    item.id.toString(),
                    item.fileId.toString(),
                    escapeCsv(item.itemName),
                    escapeCsv(dateStr),
                    escapeCsv(item.seller),
                    item.quantity.toString(),
                    item.costPrice.toString(),
                    item.sellingPrice.toString(),
                    item.cgst.toString(),
                    item.igst.toString(),
                    item.sgst.toString()
                )
                fos.write(row.joinToString(",").toByteArray(StandardCharsets.UTF_8))
                fos.write("\n".toByteArray(StandardCharsets.UTF_8))
            }
            fos.flush()
        }
        return file.absolutePath
    }

    private fun escapeCsv(value: String): String {
        val needQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        val v = value.replace("\"", "\"\"")
        return if (needQuotes) "\"$v\"" else v
    }

    fun createPdf(context: Context, items: List<InventoryItem>, fileName: String): String {
        val pageWidth = 595 // A4 ~ 595x842 pts
        val pageHeight = 842
        val pdf = PdfDocument()
        val paint = Paint()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val rowsPerPage = 30
        val totalPages = (items.size + rowsPerPage - 1) / rowsPerPage
        for (pageIndex in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            var y = 40f
            paint.textSize = 14f
            canvas.drawText("Inventory Export", 20f, y, paint)
            y += 20f
            paint.textSize = 10f

            // header
            canvas.drawText("No", 20f, y, paint)
            canvas.drawText("Item", 60f, y, paint)
            canvas.drawText("Date", 260f, y, paint)
            canvas.drawText("Qty", 340f, y, paint)
            canvas.drawText("Cost", 380f, y, paint)
            canvas.drawText("Sell", 440f, y, paint)
            y += 12f

            // rows
            val start = pageIndex * rowsPerPage
            val end = minOf(items.size, start + rowsPerPage)
            for (i in start until end) {
                val item = items[i]
                canvas.drawText("${i + 1}", 20f, y, paint)
                canvas.drawText(item.itemName, 60f, y, paint)
                canvas.drawText(sdf.format(item.dateOfImport), 260f, y, paint)
                canvas.drawText("${item.quantity}", 340f, y, paint)
                canvas.drawText(
                    String.format(Locale.getDefault(), "%.2f", item.costPrice),
                    380f,
                    y,
                    paint
                )
                canvas.drawText(
                    String.format(Locale.getDefault(), "%.2f", item.sellingPrice),
                    440f,
                    y,
                    paint
                )
                y += 12f
            }
            pdf.finishPage(page)
        }

        val file = File(context.cacheDir, "$fileName.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file.absolutePath
    }

    

    /**
     * Create a simple HTML-based XLS file (works with Excel/Sheets) and return absolute path.
     * This is a lightweight alternative to generating native XLSX files.
     */
    fun createXls(context: Context, items: List<com.example.inventorysystem.data.InventoryItem>, fileName: String): String {
        val sb = StringBuilder()
        sb.append("<html><head><meta charset=\"UTF-8\"></head><body><table border=\"1\">")
        sb.append("<tr><th>No</th><th>Item Name</th><th>Date</th><th>Seller</th><th>Quantity</th><th>CostPrice</th><th>SellingPrice</th><th>CGST</th><th>IGST</th><th>SGST</th></tr>")
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        for ((i, it) in items.withIndex()) {
            sb.append("<tr>")
            sb.append("<td>${i + 1}</td>")
            sb.append("<td>${escapeHtml(it.itemName)}</td>")
            sb.append("<td>${sdf.format(it.dateOfImport)}</td>")
            sb.append("<td>${escapeHtml(it.seller)}</td>")
            sb.append("<td>${it.quantity}</td>")
            sb.append("<td>${it.costPrice}</td>")
            sb.append("<td>${it.sellingPrice}</td>")
            sb.append("<td>${it.cgst}</td>")
            sb.append("<td>${it.igst}</td>")
            sb.append("<td>${it.sgst}</td>")
            sb.append("</tr>")
        }
        sb.append("</table></body></html>")
        val file = File(context.cacheDir, "$fileName.xls")
        FileOutputStream(file).use { fos ->
            fos.write(sb.toString().toByteArray(StandardCharsets.UTF_8))
            fos.flush()
        }
        return file.absolutePath
    }

    private fun escapeHtml(s: String): String {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
    }

fun getUriForFile(context: Context, filePath: String): Uri =
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            File(filePath)
        )
}

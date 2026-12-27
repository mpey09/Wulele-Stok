package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.ProductEntity
import com.example.data.StockMovementEntity
import com.example.data.formatDateCsv
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun buildMovementsCsv(movements: List<StockMovementEntity>): String {
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for clean Excel opening
        sb.appendLine(
            listOf(
                "Tanggal",
                "SKU",
                "Nama Barang",
                "Tipe",
                "Kuantitas Input",
                "Satuan Input",
                "Isi per Karton",
                "Perubahan (Pcs)",
                "Stok Akhir (Pcs)",
                "Catatan",
            ).joinToString(",")
        )
        for (m in movements) {
            sb.appendLine(
                listOf(
                    escapeCsv(formatDateCsv(m.timestamp)),
                    escapeCsv(m.sku),
                    escapeCsv(m.productName),
                    escapeCsv(m.movementType.label),
                    m.inputQuantity.toString(),
                    escapeCsv(m.unit.label),
                    m.qtyPerCartonSnapshot.toString(),
                    m.deltaPcs.toString(),
                    m.stockAfterPcs.toString(),
                    escapeCsv(m.note),
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun buildInventoryCsv(products: List<ProductEntity>): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine(
            listOf(
                "SKU",
                "Nama Barang",
                "Merek",
                "Kategori",
                "Grade",
                "Model Kompatibel",
                "Rak",
                "Isi per Karton",
                "Stok (Pcs)",
                "Rincian Stok",
                "Batas Min (Pcs)",
                "Status",
                "Harga Beli / Pcs",
                "Harga Beli / Karton",
                "Harga Jual Ecer / Pcs",
                "Harga Jual Grosir / Karton",
                "Nilai Persediaan (IDR)",
            ).joinToString(",")
        )
        for (p in products) {
            sb.appendLine(
                listOf(
                    escapeCsv(p.sku),
                    escapeCsv(p.name),
                    escapeCsv(p.brand),
                    escapeCsv(p.category),
                    escapeCsv(p.grade),
                    escapeCsv(p.compatibleModels),
                    escapeCsv(p.rackLocation),
                    p.safeQtyPerCarton.toString(),
                    p.stockPcs.toString(),
                    escapeCsv(p.formatStockBreakdown()),
                    p.minStockPcs.toString(),
                    escapeCsv(p.status.label),
                    p.buyPricePerPcs.toString(),
                    p.buyPricePerCarton.toString(),
                    p.sellPriceRetailPcs.toString(),
                    p.sellPriceWholesaleCarton.toString(),
                    p.inventoryValueIdr.toString(),
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun defaultMovementsFilename(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "wulelephone_riwayat_stok_$stamp.csv"
    }

    fun defaultInventoryFilename(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "wulelephone_inventaris_$stamp.csv"
    }

    fun writeCsvToUri(context: Context, uri: Uri, content: String): Result<Unit> {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Gagal membuka file tujuan.")
        }
    }

    fun shareCsv(context: Context, fileName: String, content: String, subject: String): Result<Unit> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, fileName)
            file.writeText(content, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Bagikan File CSV")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }
}

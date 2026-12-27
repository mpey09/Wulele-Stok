package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

enum class PartCategory(val label: String) {
    LCD("LCD"),
    BATERAI("Baterai"),
    FLEKSIBEL("Fleksibel"),
    KONEKTOR_CAS("Konektor Cas"),
    KACA_TEMPERED("Kaca Tempered"),
    BACKDOOR("Backdoor"),
    ALAT("Alat");

    companion object {
        fun fromLabel(label: String): PartCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) || it.name.equals(label, ignoreCase = true) }
                ?: ALAT
    }
}

enum class PartBrand(val label: String) {
    SAMSUNG("Samsung"),
    IPHONE("iPhone"),
    XIAOMI("Xiaomi"),
    OPPO("Oppo"),
    VIVO("Vivo"),
    REALME("Realme"),
    UNIVERSAL("Universal");

    companion object {
        fun fromLabel(label: String): PartBrand =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: UNIVERSAL
    }
}

enum class PartGrade(val label: String) {
    ORIGINAL("Original"),
    OEM("OEM"),
    KW("KW");

    companion object {
        fun fromLabel(label: String): PartGrade =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: OEM
    }
}

enum class StockStatus(val label: String) {
    AMAN("Aman"),
    MENIPIS("Menipis"),
    HABIS("Habis")
}

enum class MovementType(val label: String, val isAddition: Boolean) {
    MASUK("Masuk", true),
    KELUAR("Keluar", false),
    RETUR("Retur", true),
    RUSAK("Rusak", false);

    companion object {
        fun fromName(value: String): MovementType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: MASUK
    }
}

enum class StockUnit(val label: String, val shortLabel: String) {
    PCS("Pcs", "Pcs"),
    KARTON("Karton", "Ktn");

    companion object {
        fun fromName(value: String): StockUnit =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: PCS
    }
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sku: String,
    val name: String,
    val brand: String,
    val compatibleModels: String, // Comma-separated tags
    val category: String,
    val grade: String,
    val rackLocation: String,
    val baseUnit: String = "PCS",
    val qtyPerCarton: Int,
    val stockPcs: Int,
    val buyPricePerPcs: Long,
    val buyPricePerCarton: Long,
    val sellPriceRetailPcs: Long,
    val sellPriceWholesaleCarton: Long,
    val minStockPcs: Int,
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val safeQtyPerCarton: Int get() = max(1, qtyPerCarton)

    val status: StockStatus
        get() = when {
            stockPcs <= 0 -> StockStatus.HABIS
            stockPcs <= minStockPcs -> StockStatus.MENIPIS
            else -> StockStatus.AMAN
        }

    val fullCartons: Int get() = stockPcs / safeQtyPerCarton
    val loosePcs: Int get() = stockPcs % safeQtyPerCarton
    val equivalentCartons: Double get() = stockPcs.toDouble() / safeQtyPerCarton.toDouble()
    val inventoryValueIdr: Long get() = stockPcs.toLong() * buyPricePerPcs

    val modelTags: List<String>
        get() = compatibleModels.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    /** Target stock buffer: at least 2x minStockPcs or 1 full carton, whichever is larger. */
    val restockTargetPcs: Int
        get() = max(minStockPcs * 2, safeQtyPerCarton)

    /** Total pcs recommended to order to reach a healthy buffer, rounded to clean cartons if possible. */
    val suggestedRestockCartons: Int
        get() {
            val deficit = max(0, restockTargetPcs - stockPcs)
            if (deficit == 0) return 0
            return ceil(deficit.toDouble() / safeQtyPerCarton.toDouble()).toInt()
        }

    val suggestedRestockPcs: Int
        get() = suggestedRestockCartons * safeQtyPerCarton

    val suggestedRestockCostIdr: Long
        get() = if (buyPricePerCarton > 0) {
            suggestedRestockCartons.toLong() * buyPricePerCarton
        } else {
            suggestedRestockPcs.toLong() * buyPricePerPcs
        }

    fun formatStockBreakdown(): String {
        val cartons = fullCartons
        val loose = loosePcs
        return when {
            stockPcs <= 0 -> "0 Pcs"
            cartons > 0 && loose > 0 -> "$cartons Ktn + $loose Pcs"
            cartons > 0 -> "$cartons Ktn"
            else -> "$loose Pcs"
        }
    }

    fun formatTotalPcs(): String = "${formatIntId(stockPcs)} Pcs"
}

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val sku: String,
    val productName: String,
    val type: String, // MovementType.name
    val inputQuantity: Int,
    val inputUnit: String, // StockUnit.name
    val qtyPerCartonSnapshot: Int,
    val deltaPcs: Int, // signed (+ for Masuk/Retur, - for Keluar/Rusak)
    val stockAfterPcs: Int,
    val note: String,
    val timestamp: Long = System.currentTimeMillis(),
) {
    val movementType: MovementType get() = MovementType.fromName(type)
    val unit: StockUnit get() = StockUnit.fromName(inputUnit)

    fun formatQuantityLabel(): String {
        val sign = if (deltaPcs >= 0) "+" else "-"
        val absDelta = kotlin.math.abs(deltaPcs)
        return when (unit) {
            StockUnit.KARTON -> "$sign${formatIntId(inputQuantity)} Karton (${formatIntId(absDelta)} Pcs)"
            StockUnit.PCS -> "$sign${formatIntId(inputQuantity)} Pcs"
        }
    }
}

private val idLocale: Locale = Locale.forLanguageTag("id-ID")

fun formatIdr(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(idLocale)
    return "Rp ${nf.format(amount)}"
}

fun formatIdrCompact(amount: Long): String {
    return when {
        amount >= 1_000_000_000L -> {
            val valM = amount / 1_000_000_000.0
            String.format(idLocale, "Rp %.2f M", valM)
        }
        amount >= 1_000_000L -> {
            val valJt = amount / 1_000_000.0
            String.format(idLocale, "Rp %.1f jt", valJt)
        }
        amount >= 1_000L -> {
            val valRb = amount / 1_000.0
            String.format(idLocale, "Rp %.0f rb", valRb)
        }
        else -> formatIdr(amount)
    }
}

fun formatIntId(value: Int): String = NumberFormat.getIntegerInstance(idLocale).format(value)

fun formatDoubleId(value: Double, decimals: Int = 1): String =
    String.format(idLocale, "%.${decimals}f", value)

fun formatDateTimeId(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy · HH:mm", idLocale)
    return sdf.format(Date(millis))
}

fun formatDateCsv(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    return sdf.format(Date(millis))
}

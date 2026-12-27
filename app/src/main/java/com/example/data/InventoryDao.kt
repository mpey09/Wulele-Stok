package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE UPPER(sku) = UPPER(:sku) LIMIT 1")
    suspend fun getProductBySku(sku: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>): List<Long>

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Long)

    @Query("SELECT * FROM stock_movements ORDER BY timestamp DESC")
    fun observeAllMovements(): Flow<List<StockMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: StockMovementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovements(movements: List<StockMovementEntity>)

    @Transaction
    suspend fun applyStockMovement(
        productId: Long,
        type: MovementType,
        inputQuantity: Int,
        inputUnit: StockUnit,
        note: String,
    ): Result<StockMovementEntity> {
        val product = getProductById(productId)
            ?: return Result.failure(IllegalArgumentException("Produk tidak ditemukan."))

        if (inputQuantity <= 0) {
            return Result.failure(IllegalArgumentException("Kuantitas harus lebih dari 0."))
        }

        val pcsChangeMagnitude = when (inputUnit) {
            StockUnit.KARTON -> inputQuantity * product.safeQtyPerCarton
            StockUnit.PCS -> inputQuantity
        }
        val signedDelta = if (type.isAddition) pcsChangeMagnitude else -pcsChangeMagnitude
        val newStock = product.stockPcs + signedDelta

        if (newStock < 0) {
            return Result.failure(
                IllegalArgumentException(
                    "Stok tidak cukup! Tersedia ${product.stockPcs} Pcs, dibutuhkan $pcsChangeMagnitude Pcs."
                )
            )
        }

        val now = System.currentTimeMillis()
        updateProduct(
            product.copy(
                stockPcs = newStock,
                updatedAt = now,
            )
        )

        val movement = StockMovementEntity(
            productId = product.id,
            sku = product.sku,
            productName = product.name,
            type = type.name,
            inputQuantity = inputQuantity,
            inputUnit = inputUnit.name,
            qtyPerCartonSnapshot = product.safeQtyPerCarton,
            deltaPcs = signedDelta,
            stockAfterPcs = newStock,
            note = note.trim().ifEmpty {
                when (type) {
                    MovementType.MASUK -> "Stok masuk"
                    MovementType.KELUAR -> "Pengambilan servis"
                    MovementType.RETUR -> "Retur barang"
                    MovementType.RUSAK -> "Barang cacat/rusak"
                }
            },
            timestamp = now,
        )
        val id = insertMovement(movement)
        return Result.success(movement.copy(id = id))
    }
}

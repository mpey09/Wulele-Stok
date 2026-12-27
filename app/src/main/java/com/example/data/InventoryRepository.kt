package com.example.data

import kotlinx.coroutines.flow.Flow

class InventoryRepository(private val dao: InventoryDao) {

    val products: Flow<List<ProductEntity>> = dao.observeAllProducts()
    val movements: Flow<List<StockMovementEntity>> = dao.observeAllMovements()

    suspend fun ensureSeeded() {
        if (dao.getProductCount() == 0) {
            val now = System.currentTimeMillis()
            val sampleProducts = SeedData.createSampleProducts(now)
            val ids = dao.insertProducts(sampleProducts)
            val insertedProducts = sampleProducts.zip(ids) { p, id -> p.copy(id = id) }
            dao.insertMovements(SeedData.createSampleMovements(insertedProducts, now))
        }
    }

    suspend fun saveProduct(product: ProductEntity): Result<Long> {
        val cleanSku = product.sku.trim().uppercase()
        if (cleanSku.isEmpty()) {
            return Result.failure(IllegalArgumentException("SKU / Kode Part wajib diisi."))
        }
        if (product.name.trim().isEmpty()) {
            return Result.failure(IllegalArgumentException("Nama barang wajib diisi."))
        }
        if (product.qtyPerCarton <= 0) {
            return Result.failure(IllegalArgumentException("Isi per karton minimal 1 Pcs."))
        }

        val existing = dao.getProductBySku(cleanSku)
        if (existing != null && existing.id != product.id) {
            return Result.failure(IllegalArgumentException("SKU \"$cleanSku\" sudah digunakan oleh ${existing.name}."))
        }

        val normalized = product.copy(
            sku = cleanSku,
            name = product.name.trim(),
            rackLocation = product.rackLocation.trim().ifEmpty { "Rak A-01" },
            qtyPerCarton = product.qtyPerCarton.coerceAtLeast(1),
            stockPcs = product.stockPcs.coerceAtLeast(0),
            minStockPcs = product.minStockPcs.coerceAtLeast(0),
            updatedAt = System.currentTimeMillis(),
        )

        return if (normalized.id == 0L) {
            val newId = dao.insertProduct(normalized)
            if (normalized.stockPcs > 0) {
                dao.insertMovement(
                    StockMovementEntity(
                        productId = newId,
                        sku = normalized.sku,
                        productName = normalized.name,
                        type = MovementType.MASUK.name,
                        inputQuantity = normalized.stockPcs,
                        inputUnit = StockUnit.PCS.name,
                        qtyPerCartonSnapshot = normalized.safeQtyPerCarton,
                        deltaPcs = normalized.stockPcs,
                        stockAfterPcs = normalized.stockPcs,
                        note = "Stok awal produk baru",
                        timestamp = System.currentTimeMillis(),
                    )
                )
            }
            Result.success(newId)
        } else {
            dao.updateProduct(normalized)
            Result.success(normalized.id)
        }
    }

    suspend fun deleteProduct(product: ProductEntity) {
        dao.deleteProduct(product)
    }

    suspend fun adjustStock(
        productId: Long,
        type: MovementType,
        inputQuantity: Int,
        inputUnit: StockUnit,
        note: String,
    ): Result<StockMovementEntity> {
        return dao.applyStockMovement(
            productId = productId,
            type = type,
            inputQuantity = inputQuantity,
            inputUnit = inputUnit,
            note = note,
        )
    }
}

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InventoryRepository
import com.example.data.MovementType
import com.example.data.ProductEntity
import com.example.data.StockMovementEntity
import com.example.data.StockStatus
import com.example.data.StockUnit
import com.example.data.WuleleDatabase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    DASBOR("Dasbor"),
    INVENTARIS("Inventaris"),
    ISI_ULANG("Isi Ulang"),
    RIWAYAT("Riwayat"),
}

enum class InventorySort(val label: String) {
    NAMA_ASC("Nama A–Z"),
    STOK_RENDAH("Stok Terendah"),
    STOK_TINGGI("Stok Tertinggi"),
    NILAI_TINGGI("Nilai Tertinggi"),
    SKU_ASC("SKU A–Z"),
}

data class DashboardKpi(
    val totalSku: Int = 0,
    val totalStockPcs: Int = 0,
    val totalEquivalentCartons: Double = 0.0,
    val lowStockCount: Int = 0,
    val outOfStockCount: Int = 0,
    val safeStockCount: Int = 0,
    val totalInventoryValueIdr: Long = 0L,
    val totalSuggestedRestockCostIdr: Long = 0L,
    val categoryCount: Int = 0,
    val brandCount: Int = 0,
)

data class InventoryUiState(
    val isLoading: Boolean = true,
    val allProducts: List<ProductEntity> = emptyList(),
    val filteredProducts: List<ProductEntity> = emptyList(),
    val lowStockProducts: List<ProductEntity> = emptyList(),
    val allMovements: List<StockMovementEntity> = emptyList(),
    val filteredMovements: List<StockMovementEntity> = emptyList(),
    val kpi: DashboardKpi = DashboardKpi(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedBrand: String? = null,
    val selectedStatus: StockStatus? = null,
    val sortMode: InventorySort = InventorySort.NAMA_ASC,
    val historySearchQuery: String = "",
    val selectedMovementType: MovementType? = null,
    val preferTableView: Boolean = false,
)

sealed interface UiMessage {
    data class Success(val text: String) : UiMessage
    data class Error(val text: String) : UiMessage
}

data class FilterState(
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedBrand: String? = null,
    val selectedStatus: StockStatus? = null,
    val sortMode: InventorySort = InventorySort.NAMA_ASC,
    val historySearchQuery: String = "",
    val selectedMovementType: MovementType? = null,
    val preferTableView: Boolean = false,
)

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = WuleleDatabase.getInstance(application)
    private val repository = InventoryRepository(database.inventoryDao())

    private val _selectedTab = MutableStateFlow(AppTab.DASBOR)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _filters = MutableStateFlow(FilterState())
    private val _isSeeded = MutableStateFlow(false)

    private val _darkThemeOverride = MutableStateFlow<Boolean?>(null)
    val darkThemeOverride: StateFlow<Boolean?> = _darkThemeOverride.asStateFlow()

    private val _quickStockTarget = MutableStateFlow<ProductEntity?>(null)
    val quickStockTarget: StateFlow<ProductEntity?> = _quickStockTarget.asStateFlow()

    private val _showQuickStockSheet = MutableStateFlow(false)
    val showQuickStockSheet: StateFlow<Boolean> = _showQuickStockSheet.asStateFlow()

    private val _editingProduct = MutableStateFlow<ProductEntity?>(null)
    val editingProduct: StateFlow<ProductEntity?> = _editingProduct.asStateFlow()

    private val _showProductForm = MutableStateFlow(false)
    val showProductForm: StateFlow<Boolean> = _showProductForm.asStateFlow()

    private val _detailProduct = MutableStateFlow<ProductEntity?>(null)
    val detailProduct: StateFlow<ProductEntity?> = _detailProduct.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    val uiState: StateFlow<InventoryUiState> = combine(
        repository.products,
        repository.movements,
        _filters,
        _isSeeded,
    ) { products, movements, filters, seeded ->
        val query = filters.searchQuery.trim().lowercase()
        val filteredProducts = products
            .filter { p ->
                val matchesQuery = query.isEmpty() ||
                    p.sku.lowercase().contains(query) ||
                    p.name.lowercase().contains(query) ||
                    p.compatibleModels.lowercase().contains(query) ||
                    p.rackLocation.lowercase().contains(query) ||
                    p.brand.lowercase().contains(query)
                val matchesCategory = filters.selectedCategory == null || p.category == filters.selectedCategory
                val matchesBrand = filters.selectedBrand == null || p.brand == filters.selectedBrand
                val matchesStatus = filters.selectedStatus == null || p.status == filters.selectedStatus
                matchesQuery && matchesCategory && matchesBrand && matchesStatus
            }
            .let { list ->
                when (filters.sortMode) {
                    InventorySort.NAMA_ASC -> list.sortedBy { it.name.lowercase() }
                    InventorySort.STOK_RENDAH -> list.sortedBy { it.stockPcs }
                    InventorySort.STOK_TINGGI -> list.sortedByDescending { it.stockPcs }
                    InventorySort.NILAI_TINGGI -> list.sortedByDescending { it.inventoryValueIdr }
                    InventorySort.SKU_ASC -> list.sortedBy { it.sku }
                }
            }

        val lowStockProducts = products
            .filter { it.stockPcs <= it.minStockPcs }
            .sortedWith(compareBy<ProductEntity> { if (it.stockPcs <= 0) 0 else 1 }.thenBy { it.stockPcs })

        val histQuery = filters.historySearchQuery.trim().lowercase()
        val filteredMovements = movements.filter { m ->
            val matchesQuery = histQuery.isEmpty() ||
                m.sku.lowercase().contains(histQuery) ||
                m.productName.lowercase().contains(histQuery) ||
                m.note.lowercase().contains(histQuery)
            val matchesType = filters.selectedMovementType == null || m.movementType == filters.selectedMovementType
            matchesQuery && matchesType
        }

        val safeCount = products.count { it.status == StockStatus.AMAN }
        val lowCount = products.count { it.status == StockStatus.MENIPIS }
        val outCount = products.count { it.status == StockStatus.HABIS }

        val kpi = DashboardKpi(
            totalSku = products.size,
            totalStockPcs = products.sumOf { it.stockPcs },
            totalEquivalentCartons = products.sumOf { it.equivalentCartons },
            lowStockCount = lowCount,
            outOfStockCount = outCount,
            safeStockCount = safeCount,
            totalInventoryValueIdr = products.sumOf { it.inventoryValueIdr },
            totalSuggestedRestockCostIdr = lowStockProducts.sumOf { it.suggestedRestockCostIdr },
            categoryCount = products.map { it.category }.distinct().size,
            brandCount = products.map { it.brand }.distinct().size,
        )

        InventoryUiState(
            isLoading = !seeded,
            allProducts = products,
            filteredProducts = filteredProducts,
            lowStockProducts = lowStockProducts,
            allMovements = movements,
            filteredMovements = filteredMovements,
            kpi = kpi,
            searchQuery = filters.searchQuery,
            selectedCategory = filters.selectedCategory,
            selectedBrand = filters.selectedBrand,
            selectedStatus = filters.selectedStatus,
            sortMode = filters.sortMode,
            historySearchQuery = filters.historySearchQuery,
            selectedMovementType = filters.selectedMovementType,
            preferTableView = filters.preferTableView,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InventoryUiState(isLoading = true),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun toggleDarkTheme(currentIsDark: Boolean) {
        _darkThemeOverride.value = !currentIsDark
    }

    fun updateSearchQuery(query: String) {
        _filters.value = _filters.value.copy(searchQuery = query)
    }

    fun toggleCategory(category: String?) {
        val current = _filters.value.selectedCategory
        _filters.value = _filters.value.copy(
            selectedCategory = if (current == category) null else category
        )
    }

    fun toggleBrand(brand: String?) {
        val current = _filters.value.selectedBrand
        _filters.value = _filters.value.copy(
            selectedBrand = if (current == brand) null else brand
        )
    }

    fun toggleStatusFilter(status: StockStatus?) {
        val current = _filters.value.selectedStatus
        _filters.value = _filters.value.copy(
            selectedStatus = if (current == status) null else status
        )
    }

    fun clearInventoryFilters() {
        _filters.value = _filters.value.copy(
            searchQuery = "",
            selectedCategory = null,
            selectedBrand = null,
            selectedStatus = null,
        )
    }

    fun setSortMode(sort: InventorySort) {
        _filters.value = _filters.value.copy(sortMode = sort)
    }

    fun toggleTableView() {
        _filters.value = _filters.value.copy(preferTableView = !_filters.value.preferTableView)
    }

    fun updateHistorySearch(query: String) {
        _filters.value = _filters.value.copy(historySearchQuery = query)
    }

    fun selectMovementType(type: MovementType?) {
        val current = _filters.value.selectedMovementType
        _filters.value = _filters.value.copy(
            selectedMovementType = if (current == type) null else type
        )
    }

    fun openQuickStock(product: ProductEntity? = null) {
        _quickStockTarget.value = product
        _showQuickStockSheet.value = true
    }

    fun closeQuickStock() {
        _showQuickStockSheet.value = false
    }

    fun openAddProduct() {
        _editingProduct.value = null
        _showProductForm.value = true
    }

    fun openEditProduct(product: ProductEntity) {
        _detailProduct.value = null
        _editingProduct.value = product
        _showProductForm.value = true
    }

    fun closeProductForm() {
        _showProductForm.value = false
        _editingProduct.value = null
    }

    fun openProductDetail(product: ProductEntity) {
        _detailProduct.value = product
    }

    fun closeProductDetail() {
        _detailProduct.value = null
    }

    fun submitStockMovement(
        productId: Long,
        type: MovementType,
        inputQuantity: Int,
        inputUnit: StockUnit,
        note: String,
    ) {
        viewModelScope.launch {
            val result = repository.adjustStock(
                productId = productId,
                type = type,
                inputQuantity = inputQuantity,
                inputUnit = inputUnit,
                note = note,
            )
            result.onSuccess { movement ->
                _showQuickStockSheet.value = false
                // Refresh detail sheet if open for this product
                val currentDetail = _detailProduct.value
                if (currentDetail != null && currentDetail.id == productId) {
                    _detailProduct.value = currentDetail.copy(stockPcs = movement.stockAfterPcs)
                }
                _messages.tryEmit(
                    UiMessage.Success(
                        "${movement.movementType.label} dicatat: ${movement.sku} ${movement.formatQuantityLabel()}"
                    )
                )
            }.onFailure { err ->
                _messages.tryEmit(UiMessage.Error(err.message ?: "Gagal memperbarui stok."))
            }
        }
    }

    fun quickRestockProduct(product: ProductEntity) {
        val cartons = product.suggestedRestockCartons
        if (cartons <= 0) return
        viewModelScope.launch {
            val result = repository.adjustStock(
                productId = product.id,
                type = MovementType.MASUK,
                inputQuantity = cartons,
                inputUnit = StockUnit.KARTON,
                note = "Isi ulang otomatis (Rekomendasi stok minimum)",
            )
            result.onSuccess { movement ->
                _messages.tryEmit(
                    UiMessage.Success(
                        "Berhasil isi ulang ${product.sku}: ${movement.formatQuantityLabel()}"
                    )
                )
            }.onFailure { err ->
                _messages.tryEmit(UiMessage.Error(err.message ?: "Gagal isi ulang stok."))
            }
        }
    }

    fun quickRestockAll(products: List<ProductEntity>) {
        if (products.isEmpty()) return
        viewModelScope.launch {
            var successCount = 0
            for (product in products) {
                val cartons = product.suggestedRestockCartons
                if (cartons <= 0) continue
                val result = repository.adjustStock(
                    productId = product.id,
                    type = MovementType.MASUK,
                    inputQuantity = cartons,
                    inputUnit = StockUnit.KARTON,
                    note = "Isi ulang massal otomatis",
                )
                if (result.isSuccess) successCount++
            }
            if (successCount > 0) {
                _messages.tryEmit(
                    UiMessage.Success("$successCount SKU berhasil diisi ulang sesuai rekomendasi Karton.")
                )
            }
        }
    }

    fun saveProduct(product: ProductEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.saveProduct(product)
            result.onSuccess {
                _showProductForm.value = false
                _editingProduct.value = null
                _messages.tryEmit(
                    UiMessage.Success(
                        if (product.id == 0L) "Produk ${product.sku.uppercase()} berhasil ditambahkan."
                        else "Perubahan ${product.sku.uppercase()} berhasil disimpan."
                    )
                )
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(UiMessage.Error(err.message ?: "Gagal menyimpan produk."))
            }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            _showProductForm.value = false
            _editingProduct.value = null
            _detailProduct.value = null
            _messages.tryEmit(UiMessage.Success("${product.sku} berhasil dihapus."))
        }
    }

    fun notifyMessage(message: UiMessage) {
        _messages.tryEmit(message)
    }

    fun navigateToLowStock() {
        _selectedTab.value = AppTab.ISI_ULANG
    }

    fun navigateToInventoryWithStatus(status: StockStatus?) {
        _filters.value = _filters.value.copy(selectedStatus = status)
        _selectedTab.value = AppTab.INVENTARIS
    }
}

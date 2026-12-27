package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PartBrand
import com.example.data.PartCategory
import com.example.data.ProductEntity
import com.example.data.StockStatus
import com.example.data.formatIdr
import com.example.data.formatIntId
import com.example.ui.InventorySort
import com.example.ui.InventoryUiState
import com.example.ui.components.CategoryIconBox
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GradeBadge
import com.example.ui.components.RackBadge
import com.example.ui.components.SkuChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoNumberMediumStyle
import com.example.ui.theme.WuleleTheme

@Composable
fun InventoryScreen(
    uiState: InventoryUiState,
    onSearchChange: (String) -> Unit,
    onToggleCategory: (String?) -> Unit,
    onToggleBrand: (String?) -> Unit,
    onToggleStatus: (StockStatus?) -> Unit,
    onClearFilters: () -> Unit,
    onSortChange: (InventorySort) -> Unit,
    onToggleTableView: () -> Unit,
    onOpenQuickStock: (ProductEntity) -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onAddProduct: () -> Unit,
    onOpenProductDetail: (ProductEntity) -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val hasActiveFilters = uiState.searchQuery.isNotBlank() ||
        uiState.selectedCategory != null ||
        uiState.selectedBrand != null ||
        uiState.selectedStatus != null

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val showTable = uiState.preferTableView || maxWidth >= 780.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Header & Search Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Inventaris Produk",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${uiState.filteredProducts.size} dari ${uiState.allProducts.size} SKU ditampilkan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onExportCsv,
                            modifier = Modifier.testTag("inventory_export_csv_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileDownload,
                                contentDescription = stringResource(R.string.cd_export_csv),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onToggleTableView,
                            modifier = Modifier.testTag("inventory_toggle_view_btn"),
                        ) {
                            Icon(
                                imageVector = if (showTable) Icons.Filled.ViewAgenda else Icons.Filled.TableRows,
                                contentDescription = stringResource(R.string.cd_toggle_view),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { sortMenuExpanded = true },
                                modifier = Modifier.testTag("inventory_sort_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = "Urutkan",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false },
                            ) {
                                InventorySort.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = mode.label,
                                                fontWeight = if (uiState.sortMode == mode) FontWeight.Bold else FontWeight.Normal,
                                                color = if (uiState.sortMode == mode) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurface,
                                            )
                                        },
                                        onClick = {
                                            sortMenuExpanded = false
                                            onSortChange(mode)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "Cari SKU, nama barang, model HP, atau rak...",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inventory_search_input"),
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Category filter chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { onToggleCategory(null) },
                            label = { Text("Semua Kategori") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                    items(PartCategory.entries) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat.label,
                            onClick = { onToggleCategory(cat.label) },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }

                // Brand + Status filter chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(StockStatus.entries) { status ->
                        FilterChip(
                            selected = uiState.selectedStatus == status,
                            onClick = { onToggleStatus(status) },
                            label = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (status) {
                                    StockStatus.AMAN -> WuleleTheme.semantic.safeContainer
                                    StockStatus.MENIPIS -> WuleleTheme.semantic.warningContainer
                                    StockStatus.HABIS -> WuleleTheme.semantic.dangerContainer
                                },
                                selectedLabelColor = when (status) {
                                    StockStatus.AMAN -> WuleleTheme.semantic.onSafeContainer
                                    StockStatus.MENIPIS -> WuleleTheme.semantic.onWarningContainer
                                    StockStatus.HABIS -> WuleleTheme.semantic.onDangerContainer
                                },
                            ),
                        )
                    }
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .width(1.dp)
                                .height(22.dp),
                        ) {}
                    }
                    items(PartBrand.entries) { brand ->
                        FilterChip(
                            selected = uiState.selectedBrand == brand.label,
                            onClick = { onToggleBrand(brand.label) },
                            label = { Text(brand.label) },
                        )
                    }
                    if (hasActiveFilters) {
                        item {
                            TextButton(onClick = onClearFilters) {
                                Text("Reset Filter")
                            }
                        }
                    }
                }
            }

            // Content Area: Empty, Table, or Cards
            if (uiState.filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    EmptyStateView(
                        title = "Suku Cadang Tidak Ditemukan",
                        subtitle = if (hasActiveFilters) {
                            "Coba ubah kata kunci pencarian atau reset filter kategori & merek."
                        } else {
                            "Belum ada produk tersimpan. Tambahkan SKU pertama Anda sekarang."
                        },
                        actionLabel = if (hasActiveFilters) "Reset Filter" else "Tambah Produk",
                        onAction = if (hasActiveFilters) onClearFilters else onAddProduct,
                    )
                }
            } else if (showTable) {
                InventoryDataTable(
                    products = uiState.filteredProducts,
                    onOpenDetail = onOpenProductDetail,
                    onQuickStock = onOpenQuickStock,
                    onEdit = onEditProduct,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("inventory_card_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(uiState.filteredProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onOpenProductDetail(product) },
                            onQuickStock = { onOpenQuickStock(product) },
                            onEdit = { onEditProduct(product) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductCard(
    product: ProductEntity,
    onClick: () -> Unit,
    onQuickStock: () -> Unit,
    onEdit: () -> Unit,
) {
    val semantic = WuleleTheme.semantic

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("product_card_${product.sku}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                CategoryIconBox(category = product.category, size = 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SkuChip(sku = product.sku)
                        GradeBadge(grade = product.grade)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        RackBadge(rackLocation = product.rackLocation)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "${product.brand} · ${product.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "1 Ktn = ${product.safeQtyPerCarton} Pcs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                StatusBadge(status = product.status)
            }

            if (product.modelTags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    product.modelTags.take(3).forEach { model ->
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(5.dp),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = model,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (product.modelTags.size > 3) {
                        Text(
                            text = "+${product.modelTags.size - 3} lainnya",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.formatStockBreakdown(),
                        style = MonoNumberMediumStyle,
                        color = when (product.status) {
                            StockStatus.AMAN -> MaterialTheme.colorScheme.onSurface
                            StockStatus.MENIPIS -> semantic.warning
                            StockStatus.HABIS -> semantic.danger
                        },
                    )
                    Text(
                        text = "Total ${product.formatTotalPcs()} · Min ${product.minStockPcs}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${formatIdr(product.sellPriceRetailPcs)}/pcs",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Grosir ${formatIdr(product.sellPriceWholesaleCarton)}/ktn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_btn_${product.sku}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.cd_edit_product),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                FilledTonalButton(
                    onClick = onQuickStock,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("quick_stock_btn_${product.sku}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapVert,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("± Stok", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun InventoryDataTable(
    products: List<ProductEntity>,
    onOpenDetail: (ProductEntity) -> Unit,
    onQuickStock: (ProductEntity) -> Unit,
    onEdit: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hScroll = rememberScrollState()
    val headerBg = MaterialTheme.colorScheme.surfaceVariant

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .padding(bottom = 84.dp)
            .testTag("inventory_data_table"),
    ) {
        Box(modifier = Modifier.horizontalScroll(hScroll)) {
            Column(modifier = Modifier.width(980.dp)) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    TableHeaderCell("SKU", 130)
                    TableHeaderCell("Nama Barang / Merek", 230)
                    TableHeaderCell("Rak", 90)
                    TableHeaderCell("Status", 92)
                    TableHeaderCell("Stok (Ktn + Pcs)", 135)
                    TableHeaderCell("Total Pcs", 85)
                    TableHeaderCell("Ecer / Grosir", 125)
                    TableHeaderCell("Aksi", 93)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(products, key = { "tbl_${it.id}" }) { p ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(p) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Box(modifier = Modifier.width(130.dp)) {
                                Text(
                                    text = p.sku,
                                    style = MonoCodeStyle,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Column(modifier = Modifier.width(230.dp).padding(end = 8.dp)) {
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${p.brand} · ${p.category} · ${p.grade} · 1:${p.safeQtyPerCarton}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(modifier = Modifier.width(90.dp)) {
                                RackBadge(rackLocation = p.rackLocation)
                            }
                            Box(modifier = Modifier.width(92.dp)) {
                                StatusBadge(status = p.status)
                            }
                            Text(
                                text = p.formatStockBreakdown(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(135.dp),
                            )
                            Text(
                                text = formatIntId(p.stockPcs),
                                style = MonoNumberMediumStyle,
                                color = when (p.status) {
                                    StockStatus.AMAN -> MaterialTheme.colorScheme.onSurface
                                    StockStatus.MENIPIS -> WuleleTheme.semantic.warning
                                    StockStatus.HABIS -> WuleleTheme.semantic.danger
                                },
                                modifier = Modifier.width(85.dp),
                            )
                            Column(modifier = Modifier.width(125.dp)) {
                                Text(
                                    text = formatIdr(p.sellPriceRetailPcs),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${formatIdr(p.sellPriceWholesaleCarton)}/ktn",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.width(93.dp),
                            ) {
                                IconButton(onClick = { onQuickStock(p) }) {
                                    Icon(
                                        imageVector = Icons.Filled.SwapVert,
                                        contentDescription = "Stok ${p.sku}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                                IconButton(onClick = { onEdit(p) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Edit ${p.sku}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, widthDp: Int) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.width(widthDp.dp),
    )
}

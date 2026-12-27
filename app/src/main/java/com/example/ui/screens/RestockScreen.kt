package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ProductEntity
import com.example.data.StockStatus
import com.example.data.formatIdr
import com.example.data.formatIntId
import com.example.ui.InventoryUiState
import com.example.ui.components.CategoryIconBox
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GradeBadge
import com.example.ui.components.RackBadge
import com.example.ui.components.SkuChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MonoNumberMediumStyle
import com.example.ui.theme.WuleleTheme

@Composable
fun RestockScreen(
    uiState: InventoryUiState,
    onQuickRestock: (ProductEntity) -> Unit,
    onQuickRestockAll: (List<ProductEntity>) -> Unit,
    onOpenQuickStock: (ProductEntity) -> Unit,
    onOpenProductDetail: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lowItems = uiState.lowStockProducts
    val totalEstCost = uiState.kpi.totalSuggestedRestockCostIdr
    val outCount = uiState.kpi.outOfStockCount
    val lowCount = uiState.kpi.lowStockCount
    var showConfirmBulk by remember { mutableStateOf(false) }

    if (showConfirmBulk) {
        AlertDialog(
            onDismissRequest = { showConfirmBulk = false },
            title = { Text("Isi Ulang Semua SKU?") },
            text = {
                Text(
                    "Sistem akan menambahkan stok sesuai rekomendasi Karton untuk ${lowItems.size} barang " +
                        "dengan estimasi total pembelian ${formatIdr(totalEstCost)}. Semua transaksi dicatat ke riwayat."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmBulk = false
                        onQuickRestockAll(lowItems)
                    }
                ) {
                    Text("Ya, Isi Ulang Semua")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmBulk = false }) {
                    Text("Batal")
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("restock_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Stok Rendah & Isi Ulang",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Daftar barang dengan stok ≤ batas minimum dan saran pemesanan karton.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (lowItems.isNotEmpty()) {
            item {
                val semantic = WuleleTheme.semantic
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (outCount > 0) semantic.dangerContainer else semantic.warningContainer,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (outCount > 0) semantic.danger.copy(alpha = 0.35f) else semantic.warning.copy(alpha = 0.35f),
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lowItems.size} SKU Perlu Isi Ulang",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (outCount > 0) semantic.onDangerContainer else semantic.onWarningContainer,
                                )
                                Text(
                                    text = "$outCount Habis · $lowCount Menipis",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = (if (outCount > 0) semantic.onDangerContainer else semantic.onWarningContainer)
                                        .copy(alpha = 0.85f),
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Estimasi Modal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = (if (outCount > 0) semantic.onDangerContainer else semantic.onWarningContainer)
                                        .copy(alpha = 0.8f),
                                )
                                Text(
                                    text = formatIdr(totalEstCost),
                                    style = MonoNumberMediumStyle,
                                    color = if (outCount > 0) semantic.onDangerContainer else semantic.onWarningContainer,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showConfirmBulk = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("restock_all_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Isi Ulang Semua (${lowItems.size} SKU)")
                        }
                    }
                }
            }

            items(lowItems, key = { "restock_${it.id}" }) { product ->
                RestockItemCard(
                    product = product,
                    onClick = { onOpenProductDetail(product) },
                    onQuickRestock = { onQuickRestock(product) },
                    onCustomAdjust = { onOpenQuickStock(product) },
                )
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    EmptyStateView(
                        title = "Semua Stok Aman!",
                        subtitle = "Tidak ada suku cadang yang berada di bawah atau sama dengan batas stok minimum saat ini.",
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun RestockItemCard(
    product: ProductEntity,
    onClick: () -> Unit,
    onQuickRestock: () -> Unit,
    onCustomAdjust: () -> Unit,
) {
    val semantic = WuleleTheme.semantic
    val isOut = product.status == StockStatus.HABIS
    val progress = if (product.minStockPcs > 0) {
        (product.stockPcs.toFloat() / product.minStockPcs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isOut) semantic.danger.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                CategoryIconBox(category = product.category, size = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SkuChip(sku = product.sku)
                        StatusBadge(status = product.status)
                        GradeBadge(grade = product.grade)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RackBadge(rackLocation = product.rackLocation)
                        Text(
                            text = "1 Ktn = ${product.safeQtyPerCarton} Pcs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Stok: ${product.formatStockBreakdown()} (${formatIntId(product.stockPcs)} Pcs)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isOut) semantic.danger else semantic.warning,
                )
                Text(
                    text = "Min: ${formatIntId(product.minStockPcs)} Pcs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = if (isOut) semantic.danger else semantic.warning,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
            )

            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Rekomendasi Order",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${product.suggestedRestockCartons} Karton (${formatIntId(product.suggestedRestockPcs)} Pcs)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Estimasi Biaya",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatIdr(product.suggestedRestockCostIdr),
                            style = MonoNumberMediumStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCustomAdjust,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapVert,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Atur Manual")
                }
                Button(
                    onClick = onQuickRestock,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("restock_btn_${product.sku}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Isi Ulang +${product.suggestedRestockCartons} Ktn")
                }
            }
        }
    }
}

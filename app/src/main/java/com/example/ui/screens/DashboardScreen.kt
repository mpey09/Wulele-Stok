package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ProductEntity
import com.example.data.StockMovementEntity
import com.example.data.StockStatus
import com.example.data.formatDateTimeId
import com.example.data.formatDoubleId
import com.example.data.formatIdr
import com.example.data.formatIdrCompact
import com.example.data.formatIntId
import com.example.ui.InventoryUiState
import com.example.ui.components.CategoryIconBox
import com.example.ui.components.MovementTypeBadge
import com.example.ui.components.RackBadge
import com.example.ui.components.SkuChip
import com.example.ui.components.StatusBadge
import com.example.ui.components.StockHealthBar
import com.example.ui.theme.HeroCyan
import com.example.ui.theme.HeroEmerald
import com.example.ui.theme.HeroNavy
import com.example.ui.theme.HeroWhite
import com.example.ui.theme.MonoNumberLargeStyle
import com.example.ui.theme.MonoNumberMediumStyle
import com.example.ui.theme.WuleleTheme

@Composable
fun DashboardScreen(
    uiState: InventoryUiState,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onAddProduct: () -> Unit,
    onQuickStock: (ProductEntity?) -> Unit,
    onOpenProductDetail: (ProductEntity) -> Unit,
    onQuickRestock: (ProductEntity) -> Unit,
    onNavigateToLowStock: () -> Unit,
    onNavigateToStatus: (StockStatus?) -> Unit,
    onNavigateToHistory: () -> Unit,
    onExportInventoryCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val kpi = uiState.kpi
    val previewLowStock = uiState.lowStockProducts.take(4)
    val recentMovements = uiState.allMovements.take(5)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Header Banner
        item {
            DashboardHeroBanner(
                totalSku = kpi.totalSku,
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                onAddProduct = onAddProduct,
                onQuickStock = { onQuickStock(null) },
                onExportCsv = onExportInventoryCsv,
            )
        }

        // KPI Grid (2x2 compact, 4x1 wide)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 680.dp
                val semantic = WuleleTheme.semantic

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        KpiCard(
                            title = "Total SKU",
                            value = formatIntId(kpi.totalSku),
                            subtitle = "${kpi.categoryCount} kategori · ${kpi.brandCount} merek",
                            icon = Icons.Filled.Inventory2,
                            accentColor = MaterialTheme.colorScheme.primary,
                            accentContainer = MaterialTheme.colorScheme.primaryContainer,
                            onClick = { onNavigateToStatus(null) },
                            modifier = Modifier.weight(1f).testTag("kpi_total_sku"),
                        )
                        KpiCard(
                            title = "Total Stok",
                            value = "${formatIntId(kpi.totalStockPcs)} Pcs",
                            subtitle = "≈ ${formatDoubleId(kpi.totalEquivalentCartons)} Karton setara",
                            icon = Icons.Filled.Layers,
                            accentColor = semantic.violet,
                            accentContainer = semantic.violetContainer,
                            onClick = { onNavigateToStatus(null) },
                            modifier = Modifier.weight(1f).testTag("kpi_total_stock"),
                        )
                        KpiCard(
                            title = "Peringatan Stok",
                            value = formatIntId(kpi.lowStockCount + kpi.outOfStockCount),
                            subtitle = "${kpi.outOfStockCount} habis · ${kpi.lowStockCount} menipis",
                            icon = Icons.Filled.WarningAmber,
                            accentColor = if (kpi.outOfStockCount > 0) semantic.danger else semantic.warning,
                            accentContainer = if (kpi.outOfStockCount > 0) semantic.dangerContainer else semantic.warningContainer,
                            onClick = onNavigateToLowStock,
                            modifier = Modifier.weight(1f).testTag("kpi_low_stock"),
                        )
                        KpiCard(
                            title = "Nilai Persediaan",
                            value = formatIdrCompact(kpi.totalInventoryValueIdr),
                            subtitle = formatIdr(kpi.totalInventoryValueIdr),
                            icon = Icons.Filled.Payments,
                            accentColor = semantic.safe,
                            accentContainer = semantic.safeContainer,
                            onClick = null,
                            modifier = Modifier.weight(1f).testTag("kpi_total_value"),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiCard(
                                title = "Total SKU",
                                value = formatIntId(kpi.totalSku),
                                subtitle = "${kpi.categoryCount} kat · ${kpi.brandCount} merek",
                                icon = Icons.Filled.Inventory2,
                                accentColor = MaterialTheme.colorScheme.primary,
                                accentContainer = MaterialTheme.colorScheme.primaryContainer,
                                onClick = { onNavigateToStatus(null) },
                                modifier = Modifier.weight(1f).testTag("kpi_total_sku"),
                            )
                            KpiCard(
                                title = "Total Stok",
                                value = "${formatIntId(kpi.totalStockPcs)} Pcs",
                                subtitle = "≈ ${formatDoubleId(kpi.totalEquivalentCartons)} Ktn",
                                icon = Icons.Filled.Layers,
                                accentColor = semantic.violet,
                                accentContainer = semantic.violetContainer,
                                onClick = { onNavigateToStatus(null) },
                                modifier = Modifier.weight(1f).testTag("kpi_total_stock"),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiCard(
                                title = "Stok Rendah",
                                value = formatIntId(kpi.lowStockCount + kpi.outOfStockCount),
                                subtitle = "${kpi.outOfStockCount} habis · ${kpi.lowStockCount} menipis",
                                icon = Icons.Filled.WarningAmber,
                                accentColor = if (kpi.outOfStockCount > 0) semantic.danger else semantic.warning,
                                accentContainer = if (kpi.outOfStockCount > 0) semantic.dangerContainer else semantic.warningContainer,
                                onClick = onNavigateToLowStock,
                                modifier = Modifier.weight(1f).testTag("kpi_low_stock"),
                            )
                            KpiCard(
                                title = "Nilai Persediaan",
                                value = formatIdrCompact(kpi.totalInventoryValueIdr),
                                subtitle = formatIdr(kpi.totalInventoryValueIdr),
                                icon = Icons.Filled.Payments,
                                accentColor = semantic.safe,
                                accentContainer = semantic.safeContainer,
                                onClick = null,
                                modifier = Modifier.weight(1f).testTag("kpi_total_value"),
                            )
                        }
                    }
                }
            }
        }

        // Stock Health Distribution Bar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Kesehatan Stok Gudang",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val healthPct = if (kpi.totalSku > 0) {
                            ((kpi.safeStockCount.toFloat() / kpi.totalSku) * 100).toInt()
                        } else 0
                        Text(
                            text = "$healthPct% Aman",
                            style = MaterialTheme.typography.labelLarge,
                            color = WuleleTheme.semantic.safe,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    StockHealthBar(
                        safeCount = kpi.safeStockCount,
                        lowCount = kpi.lowStockCount,
                        outCount = kpi.outOfStockCount,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        HealthLegendPill(
                            label = "Aman",
                            count = kpi.safeStockCount,
                            color = WuleleTheme.semantic.safe,
                            onClick = { onNavigateToStatus(StockStatus.AMAN) },
                        )
                        HealthLegendPill(
                            label = "Menipis",
                            count = kpi.lowStockCount,
                            color = WuleleTheme.semantic.warning,
                            onClick = { onNavigateToStatus(StockStatus.MENIPIS) },
                        )
                        HealthLegendPill(
                            label = "Habis",
                            count = kpi.outOfStockCount,
                            color = WuleleTheme.semantic.danger,
                            onClick = { onNavigateToStatus(StockStatus.HABIS) },
                        )
                    }
                }
            }
        }

        // Low Stock Alerts Preview
        if (previewLowStock.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Perlu Segera Diisi Ulang",
                    actionLabel = "Lihat Semua (${uiState.lowStockProducts.size})",
                    onAction = onNavigateToLowStock,
                )
            }
            items(previewLowStock, key = { "dash_low_${it.id}" }) { product ->
                DashboardLowStockRow(
                    product = product,
                    onClick = { onOpenProductDetail(product) },
                    onRestock = { onQuickRestock(product) },
                )
            }
        }

        // Recent Movements Timeline
        item {
            SectionHeader(
                title = "Aktivitas Stok Terbaru",
                actionLabel = "Buka Riwayat",
                onAction = onNavigateToHistory,
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column {
                    if (recentMovements.isEmpty()) {
                        Text(
                            text = "Belum ada riwayat pergerakan stok.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp),
                        )
                    } else {
                        recentMovements.forEachIndexed { idx, movement ->
                            DashboardMovementRow(movement = movement)
                            if (idx < recentMovements.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun DashboardHeroBanner(
    totalSku: Int,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onAddProduct: () -> Unit,
    onQuickStock: () -> Unit,
    onExportCsv: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner_1798355920967)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HeroNavy)
    ) {
        AsyncImage(
            model = R.drawable.img_hero_banner_1798355920967,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            HeroNavy.copy(alpha = 0.88f),
                            HeroNavy.copy(alpha = 0.45f),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = HeroEmerald.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(99.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(HeroEmerald)
                            )
                            Text(
                                text = "Data Lokal Aktif · $totalSku SKU",
                                style = MaterialTheme.typography.labelSmall,
                                color = HeroEmerald,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "WulelePhone Stocklist",
                        style = MaterialTheme.typography.headlineMedium,
                        color = HeroWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pantau stok suku cadang Pcs & Karton secara akurat dan cepat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = HeroWhite.copy(alpha = 0.82f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onExportCsv,
                        modifier = Modifier.testTag("dashboard_export_csv_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = stringResource(R.string.cd_export_csv),
                            tint = HeroCyan,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_btn"),
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = stringResource(R.string.cd_theme_toggle),
                            tint = HeroWhite,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onQuickStock,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HeroCyan,
                        contentColor = HeroNavy,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("hero_quick_stock_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapVert,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Masuk / Keluar",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                FilledTonalButton(
                    onClick = onAddProduct,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.White.copy(alpha = 0.14f),
                        contentColor = HeroWhite,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("hero_add_product_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tambah SKU",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    accentContainer: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentContainer),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MonoNumberLargeStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HealthLegendPill(
    label: String,
    count: Int,
    color: Color,
    onClick: () -> Unit,
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = count.toString(),
                style = MonoNumberMediumStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun DashboardLowStockRow(
    product: ProductEntity,
    onClick: () -> Unit,
    onRestock: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            CategoryIconBox(category = product.category, size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SkuChip(sku = product.sku)
                    StatusBadge(status = product.status)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Sisa ${product.stockPcs} / min ${product.minStockPcs} Pcs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    RackBadge(rackLocation = product.rackLocation)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onRestock,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AddShoppingCart,
                    contentDescription = "Isi ulang ${product.sku}",
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "+${product.suggestedRestockCartons} Ktn",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun DashboardMovementRow(movement: StockMovementEntity) {
    val semantic = WuleleTheme.semantic
    val qtyColor = if (movement.deltaPcs >= 0) semantic.safe else semantic.danger

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MovementTypeBadge(type = movement.movementType)
                SkuChip(sku = movement.sku)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = movement.productName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${formatDateTimeId(movement.timestamp)} · ${movement.note}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = movement.formatQuantityLabel(),
                style = MaterialTheme.typography.labelLarge,
                color = qtyColor,
            )
            Text(
                text = "Akhir: ${formatIntId(movement.stockAfterPcs)} Pcs",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

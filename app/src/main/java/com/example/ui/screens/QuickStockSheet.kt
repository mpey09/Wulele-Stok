package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MovementType
import com.example.data.ProductEntity
import com.example.data.StockUnit
import com.example.data.formatIntId
import com.example.ui.components.RackBadge
import com.example.ui.components.SkuChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MonoNumberMediumStyle
import com.example.ui.theme.WuleleTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickStockSheet(
    allProducts: List<ProductEntity>,
    initialProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onSubmit: (productId: Long, type: MovementType, qty: Int, unit: StockUnit, note: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedProductId by remember(initialProduct) {
        mutableStateOf(initialProduct?.id ?: allProducts.firstOrNull()?.id)
    }
    val product = allProducts.firstOrNull { it.id == selectedProductId }

    var productDropdownExpanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(MovementType.MASUK) }
    var selectedUnit by remember { mutableStateOf(StockUnit.PCS) }
    var qtyText by remember { mutableStateOf("1") }
    var noteText by remember { mutableStateOf("") }

    val qty = qtyText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val qtyPerCarton = product?.safeQtyPerCarton ?: 1
    val pcsMagnitude = if (selectedUnit == StockUnit.KARTON) qty * qtyPerCarton else qty
    val signedDelta = if (selectedType.isAddition) pcsMagnitude else -pcsMagnitude
    val currentStock = product?.stockPcs ?: 0
    val projectedStock = currentStock + signedDelta
    val isInsufficient = projectedStock < 0
    val isValid = product != null && qty > 0 && !isInsufficient

    val quickNotes = when (selectedType) {
        MovementType.MASUK -> listOf("CV Surya Jaya Glodok", "Distributor Roxy Mas", "Restok mingguan")
        MovementType.KELUAR -> listOf("Teknisi Andi", "Teknisi Budi", "Order grosir konter")
        MovementType.RETUR -> listOf("Batal pasang pelanggan", "Salah tipe dari teknisi")
        MovementType.RUSAK -> listOf("Pecah saat QC", "Cacat pabrik / klaim")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Masuk / Keluar Stok Cepat",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Dukung input satuan Pcs atau Karton otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            // Product Picker
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedCard(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { productDropdownExpanded = true }
                        .testTag("quick_stock_product_picker"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (product != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    SkuChip(sku = product.sku)
                                    StatusBadge(status = product.status)
                                    RackBadge(rackLocation = product.rackLocation)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Stok saat ini: ${product.formatStockBreakdown()} (${formatIntId(product.stockPcs)} Pcs) · 1 Ktn = ${product.safeQtyPerCarton} Pcs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Text(
                                    text = "Pilih suku cadang...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Pilih produk",
                        )
                    }
                }
                DropdownMenu(
                    expanded = productDropdownExpanded,
                    onDismissRequest = { productDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.88f),
                ) {
                    allProducts.forEach { p ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = "${p.sku} · ${p.name}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Stok: ${p.formatStockBreakdown()} (${p.stockPcs} Pcs) · 1 Ktn = ${p.safeQtyPerCarton} Pcs",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                            onClick = {
                                selectedProductId = p.id
                                productDropdownExpanded = false
                            },
                        )
                    }
                }
            }

            // Movement Type Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tipe Pergerakan",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MovementType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (type) {
                                    MovementType.MASUK -> WuleleTheme.semantic.safeContainer
                                    MovementType.KELUAR -> WuleleTheme.semantic.infoContainer
                                    MovementType.RETUR -> WuleleTheme.semantic.violetContainer
                                    MovementType.RUSAK -> WuleleTheme.semantic.dangerContainer
                                },
                                selectedLabelColor = when (type) {
                                    MovementType.MASUK -> WuleleTheme.semantic.onSafeContainer
                                    MovementType.KELUAR -> WuleleTheme.semantic.onInfoContainer
                                    MovementType.RETUR -> WuleleTheme.semantic.onVioletContainer
                                    MovementType.RUSAK -> WuleleTheme.semantic.onDangerContainer
                                },
                            ),
                            modifier = Modifier.testTag("movement_type_${type.name}"),
                        )
                    }
                }
            }

            // Unit Toggle (Pcs vs Karton)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pilih Satuan Input",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    StockUnit.entries.forEachIndexed { index, unit ->
                        val label = if (unit == StockUnit.KARTON && product != null) {
                            "Karton (×${product.safeQtyPerCarton})"
                        } else {
                            unit.label
                        }
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = StockUnit.entries.size),
                            selected = selectedUnit == unit,
                            onClick = { selectedUnit = unit },
                            modifier = Modifier.testTag("unit_toggle_${unit.name}"),
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            // Quantity Input + Stepper
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kuantitas (${selectedUnit.label})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        IconButton(
                            onClick = {
                                val next = (qty - 1).coerceAtLeast(1)
                                qtyText = next.toString()
                            },
                            modifier = Modifier.testTag("qty_minus_btn"),
                        ) {
                            Icon(imageVector = Icons.Filled.Remove, contentDescription = "Kurangi kuantitas")
                        }
                    }
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }
                            qtyText = digits.take(6)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        textStyle = MonoNumberMediumStyle.copy(textAlign = TextAlign.Center),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_stock_qty_input"),
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        IconButton(
                            onClick = {
                                val next = qty + 1
                                qtyText = next.toString()
                            },
                            modifier = Modifier.testTag("qty_plus_btn"),
                        ) {
                            Icon(imageVector = Icons.Filled.Add, contentDescription = "Tambah kuantitas")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 5, 10).forEach { preset ->
                        SuggestionChip(
                            onClick = { qtyText = preset.toString() },
                            label = { Text("$preset ${selectedUnit.shortLabel}") },
                        )
                    }
                }
            }

            // Live Conversion Preview Card
            if (product != null) {
                val semantic = WuleleTheme.semantic
                val previewBg = when {
                    isInsufficient -> semantic.dangerContainer
                    selectedType.isAddition -> semantic.safeContainer
                    else -> semantic.infoContainer
                }
                val previewFg = when {
                    isInsufficient -> semantic.onDangerContainer
                    selectedType.isAddition -> semantic.onSafeContainer
                    else -> semantic.onInfoContainer
                }
                val afterCartons = projectedStock.coerceAtLeast(0) / qtyPerCarton
                val afterLoose = projectedStock.coerceAtLeast(0) % qtyPerCarton
                val afterBreakdown = when {
                    projectedStock <= 0 -> "0 Pcs"
                    afterCartons > 0 && afterLoose > 0 -> "$afterCartons Ktn + $afterLoose Pcs"
                    afterCartons > 0 -> "$afterCartons Ktn"
                    else -> "$afterLoose Pcs"
                }

                Surface(
                    color = previewBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        val sign = if (selectedType.isAddition) "+" else "-"
                        Text(
                            text = if (selectedUnit == StockUnit.KARTON) {
                                "Konversi: $qty Karton × $qtyPerCarton Pcs = $sign${formatIntId(pcsMagnitude)} Pcs"
                            } else {
                                "Perubahan Stok: $sign${formatIntId(pcsMagnitude)} Pcs"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = previewFg,
                        )
                        Text(
                            text = if (isInsufficient) {
                                "Stok tidak mencukupi! Tersedia ${formatIntId(currentStock)} Pcs."
                            } else {
                                "Stok akhir: ${formatIntId(projectedStock)} Pcs ($afterBreakdown)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = previewFg.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            // Note Field + Quick Presets
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Catatan (Teknisi / Pemasok / No. Nota)") },
                    placeholder = { Text("Opsional") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_stock_note_input"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    quickNotes.forEach { preset ->
                        SuggestionChip(
                            onClick = { noteText = preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            // Submit Button
            Button(
                onClick = {
                    if (product != null && isValid) {
                        onSubmit(product.id, selectedType, qty, selectedUnit, noteText)
                    }
                },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quick_stock_submit_btn"),
            ) {
                Text(
                    text = if (selectedType.isAddition) "Simpan ${selectedType.label} Stok"
                    else "Konfirmasi ${selectedType.label} Stok",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}

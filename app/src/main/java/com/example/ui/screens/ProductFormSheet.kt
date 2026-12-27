package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PartBrand
import com.example.data.PartCategory
import com.example.data.PartGrade
import com.example.data.ProductEntity

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductFormSheet(
    existingProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit,
    onDelete: (ProductEntity) -> Unit,
) {
    val isEdit = existingProduct != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var sku by remember(existingProduct) { mutableStateOf(existingProduct?.sku ?: "") }
    var name by remember(existingProduct) { mutableStateOf(existingProduct?.name ?: "") }
    var brand by remember(existingProduct) { mutableStateOf(existingProduct?.brand ?: PartBrand.IPHONE.label) }
    var category by remember(existingProduct) { mutableStateOf(existingProduct?.category ?: PartCategory.LCD.label) }
    var grade by remember(existingProduct) { mutableStateOf(existingProduct?.grade ?: PartGrade.OEM.label) }
    var rackLocation by remember(existingProduct) { mutableStateOf(existingProduct?.rackLocation ?: "Rak A-01") }
    var qtyPerCarton by remember(existingProduct) { mutableStateOf((existingProduct?.qtyPerCarton ?: 10).toString()) }
    var stockPcs by remember(existingProduct) { mutableStateOf((existingProduct?.stockPcs ?: 0).toString()) }
    var minStockPcs by remember(existingProduct) { mutableStateOf((existingProduct?.minStockPcs ?: 10).toString()) }
    var buyPerPcs by remember(existingProduct) { mutableStateOf(existingProduct?.buyPricePerPcs?.toString() ?: "") }
    var buyPerCarton by remember(existingProduct) { mutableStateOf(existingProduct?.buyPricePerCarton?.toString() ?: "") }
    var sellRetailPcs by remember(existingProduct) { mutableStateOf(existingProduct?.sellPriceRetailPcs?.toString() ?: "") }
    var sellWholesaleCarton by remember(existingProduct) { mutableStateOf(existingProduct?.sellPriceWholesaleCarton?.toString() ?: "") }

    val modelTags = remember(existingProduct) {
        mutableStateListOf<String>().apply {
            existingProduct?.modelTags?.forEach { add(it) }
        }
    }
    var modelInput by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun addModelTag() {
        val cleaned = modelInput.trim()
        if (cleaned.isNotEmpty() && modelTags.none { it.equals(cleaned, ignoreCase = true) }) {
            modelTags.add(cleaned)
        }
        modelInput = ""
    }

    if (showDeleteConfirm && existingProduct != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus SKU?") },
            text = { Text("Anda yakin ingin menghapus ${existingProduct.sku} (${existingProduct.name}) dari inventaris lokal?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingProduct)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            },
        )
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
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isEdit) "Edit Produk" else "Tambah Produk Baru",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            // Identity section
            Text(
                text = "Identitas Suku Cadang",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            OutlinedTextField(
                value = sku,
                onValueChange = { sku = it.uppercase() },
                label = { Text("SKU / Kode Part *") },
                placeholder = { Text("cth. LCD-IP11-ORI") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_sku_input"),
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Barang *") },
                placeholder = { Text("cth. LCD iPhone 11 Fullset Original") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("form_name_input"),
            )

            // Category chips
            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PartCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat.label,
                        onClick = { category = cat.label },
                        label = { Text(cat.label) },
                    )
                }
            }

            // Brand chips
            Text("Merek HP", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PartBrand.entries.forEach { b ->
                    FilterChip(
                        selected = brand == b.label,
                        onClick = { brand = b.label },
                        label = { Text(b.label) },
                    )
                }
            }

            // Grade + Rack
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1.3f)) {
                    Text("Kualitas / Grade", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PartGrade.entries.forEach { g ->
                            FilterChip(
                                selected = grade == g.label,
                                onClick = { grade = g.label },
                                label = { Text(g.label) },
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = rackLocation,
                onValueChange = { rackLocation = it },
                label = { Text("Lokasi Rak / Bin") },
                placeholder = { Text("cth. Rak A-02") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Compatible model tags
            Text("Model Kompatibel (Tag)", style = MaterialTheme.typography.labelLarge)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = modelInput,
                    onValueChange = { modelInput = it },
                    placeholder = { Text("Tambah tipe HP, cth. A52s") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addModelTag() }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = { addModelTag() },
                    modifier = Modifier.height(52.dp),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah tag", modifier = Modifier.size(18.dp))
                }
            }
            if (modelTags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    modelTags.forEach { tag ->
                        InputChip(
                            selected = true,
                            onClick = { modelTags.remove(tag) },
                            label = { Text(tag) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Hapus $tag",
                                    modifier = Modifier.size(14.dp),
                                )
                            },
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Units & stock
            Text(
                text = "Konversi Multi-Unit & Batas Stok",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = qtyPerCarton,
                    onValueChange = { qtyPerCarton = it.filter(Char::isDigit).take(4) },
                    label = { Text("Isi / Karton (Pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("form_qty_per_carton_input"),
                )
                OutlinedTextField(
                    value = minStockPcs,
                    onValueChange = { minStockPcs = it.filter(Char::isDigit).take(5) },
                    label = { Text("Batas Min (Pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = "PCS",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Satuan Dasar") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.8f),
                )
                OutlinedTextField(
                    value = stockPcs,
                    onValueChange = { stockPcs = it.filter(Char::isDigit).take(6) },
                    label = { Text(if (isEdit) "Stok Saat Ini (Pcs)" else "Stok Awal (Pcs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("form_stock_pcs_input"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Pricing section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Harga Beli & Jual (IDR)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                TextButton(
                    onClick = {
                        val mult = qtyPerCarton.toLongOrNull()?.coerceAtLeast(1) ?: 1L
                        val bp = buyPerPcs.toLongOrNull() ?: 0L
                        val sp = sellRetailPcs.toLongOrNull() ?: 0L
                        if (bp > 0) buyPerCarton = (bp * mult).toString()
                        if (sp > 0) sellWholesaleCarton = (sp * mult).toString()
                    }
                ) {
                    Text("Hitung Otomatis Karton")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = buyPerPcs,
                    onValueChange = { buyPerPcs = it.filter(Char::isDigit).take(10) },
                    label = { Text("Beli / Pcs") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = buyPerCarton,
                    onValueChange = { buyPerCarton = it.filter(Char::isDigit).take(11) },
                    label = { Text("Beli / Karton") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = sellRetailPcs,
                    onValueChange = { sellRetailPcs = it.filter(Char::isDigit).take(10) },
                    label = { Text("Jual Ecer / Pcs") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = sellWholesaleCarton,
                    onValueChange = { sellWholesaleCarton = it.filter(Char::isDigit).take(11) },
                    label = { Text("Grosir / Karton") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val canSave = sku.isNotBlank() && name.isNotBlank()
            Button(
                onClick = {
                    val mult = qtyPerCarton.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val bp = buyPerPcs.toLongOrNull() ?: 0L
                    val bc = buyPerCarton.toLongOrNull() ?: (bp * mult)
                    val sr = sellRetailPcs.toLongOrNull() ?: 0L
                    val sw = sellWholesaleCarton.toLongOrNull() ?: (sr * mult)
                    val finalTags = if (modelInput.isNotBlank()) {
                        modelTags + modelInput.trim()
                    } else modelTags.toList()

                    onSave(
                        ProductEntity(
                            id = existingProduct?.id ?: 0L,
                            sku = sku.trim().uppercase(),
                            name = name.trim(),
                            brand = brand,
                            compatibleModels = finalTags.joinToString(", "),
                            category = category,
                            grade = grade,
                            rackLocation = rackLocation.trim().ifEmpty { "Rak A-01" },
                            baseUnit = "PCS",
                            qtyPerCarton = mult,
                            stockPcs = stockPcs.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                            buyPricePerPcs = bp,
                            buyPricePerCarton = bc,
                            sellPriceRetailPcs = sr,
                            sellPriceWholesaleCarton = sw,
                            minStockPcs = minStockPcs.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        )
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("form_save_product_btn"),
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan Produk Baru")
            }

            if (isEdit && existingProduct != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("form_delete_product_btn"),
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus Produk")
                }
            }
        }
    }
}

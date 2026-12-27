package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.InventoryViewModel
import com.example.ui.UiMessage
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.ProductDetailSheet
import com.example.ui.screens.ProductFormSheet
import com.example.ui.screens.QuickStockSheet
import com.example.ui.screens.RestockScreen
import com.example.ui.theme.WulelePhoneTheme
import com.example.ui.theme.WuleleTheme
import com.example.util.CsvExporter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: InventoryViewModel = viewModel()
            val systemDark = isSystemInDarkTheme()
            val darkOverride by vm.darkThemeOverride.collectAsStateWithLifecycle()
            val isDark = darkOverride ?: systemDark

            WulelePhoneTheme(darkTheme = isDark) {
                WulelePhoneApp(viewModel = vm, isDark = isDark)
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navItems = listOf(
    NavItem(AppTab.DASBOR, R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavItem(AppTab.INVENTARIS, R.string.nav_inventory, Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    NavItem(AppTab.ISI_ULANG, R.string.nav_restock, Icons.Filled.WarningAmber, Icons.Outlined.WarningAmber),
    NavItem(AppTab.RIWAYAT, R.string.nav_history, Icons.Filled.History, Icons.Outlined.History),
)

@Composable
private fun WulelePhoneApp(
    viewModel: InventoryViewModel,
    isDark: Boolean,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val showQuickStock by viewModel.showQuickStockSheet.collectAsStateWithLifecycle()
    val quickStockTarget by viewModel.quickStockTarget.collectAsStateWithLifecycle()
    val showProductForm by viewModel.showProductForm.collectAsStateWithLifecycle()
    val editingProduct by viewModel.editingProduct.collectAsStateWithLifecycle()
    val detailProduct by viewModel.detailProduct.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastMessageIsError by remember { mutableStateOf(false) }

    // Pending CSV content for Storage Access Framework CreateDocument launcher
    var pendingCsvContent by remember { mutableStateOf("") }
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null && pendingCsvContent.isNotEmpty()) {
            CsvExporter.writeCsvToUri(context, uri, pendingCsvContent)
                .onSuccess {
                    viewModel.notifyMessage(UiMessage.Success("File CSV berhasil disimpan."))
                }
                .onFailure {
                    viewModel.notifyMessage(UiMessage.Error("Gagal menyimpan file CSV."))
                }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            lastMessageIsError = msg is UiMessage.Error
            val text = when (msg) {
                is UiMessage.Success -> msg.text
                is UiMessage.Error -> msg.text
            }
            snackbarHostState.showSnackbar(
                message = text,
                duration = SnackbarDuration.Short,
            )
        }
    }

    // Back handler returns to Dasbor from secondary tabs
    BackHandler(enabled = selectedTab != AppTab.DASBOR) {
        viewModel.selectTab(AppTab.DASBOR)
    }

    val lowAlertCount = uiState.kpi.lowStockCount + uiState.kpi.outOfStockCount

    val exportMovementsSave = {
        pendingCsvContent = CsvExporter.buildMovementsCsv(uiState.filteredMovements)
        createCsvLauncher.launch(CsvExporter.defaultMovementsFilename())
    }
    val exportMovementsShare = {
        val csv = CsvExporter.buildMovementsCsv(uiState.filteredMovements)
        CsvExporter.shareCsv(
            context = context,
            fileName = CsvExporter.defaultMovementsFilename(),
            content = csv,
            subject = "Riwayat Pergerakan Stok — WulelePhone Stocklist",
        ).onFailure {
            viewModel.notifyMessage(UiMessage.Error("Tidak dapat membagikan file CSV."))
        }
    }
    val exportInventorySave = {
        pendingCsvContent = CsvExporter.buildInventoryCsv(uiState.allProducts)
        createCsvLauncher.launch(CsvExporter.defaultInventoryFilename())
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (lastMessageIsError) WuleleTheme.semantic.danger
                        else MaterialTheme.colorScheme.inverseSurface,
                        contentColor = if (lastMessageIsError) MaterialTheme.colorScheme.onError
                        else MaterialTheme.colorScheme.inverseOnSurface,
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    NavTabIcon(
                                        item = item,
                                        selected = selected,
                                        lowAlertCount = lowAlertCount,
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (selectedTab) {
                    AppTab.INVENTARIS -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openAddProduct() },
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            text = { Text("Tambah SKU") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_product"),
                        )
                    }
                    AppTab.DASBOR, AppTab.RIWAYAT -> {
                        FloatingActionButton(
                            onClick = { viewModel.openQuickStock(null) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_quick_stock"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapVert,
                                contentDescription = stringResource(R.string.cd_quick_stock),
                            )
                        }
                    }
                    AppTab.ISI_ULANG -> {}
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Spacer(modifier = Modifier.size(12.dp))
                            FloatingActionButton(
                                onClick = { viewModel.openAddProduct() },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_add_product),
                                )
                            }
                            Spacer(modifier = Modifier.size(12.dp))
                        },
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    NavTabIcon(
                                        item = item,
                                        selected = selected,
                                        lowAlertCount = lowAlertCount,
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}"),
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else {
                        Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.DASBOR -> DashboardScreen(
                                    uiState = uiState,
                                    isDark = isDark,
                                    onToggleTheme = { viewModel.toggleDarkTheme(isDark) },
                                    onAddProduct = { viewModel.openAddProduct() },
                                    onQuickStock = { viewModel.openQuickStock(it) },
                                    onOpenProductDetail = { viewModel.openProductDetail(it) },
                                    onQuickRestock = { viewModel.quickRestockProduct(it) },
                                    onNavigateToLowStock = { viewModel.navigateToLowStock() },
                                    onNavigateToStatus = { viewModel.navigateToInventoryWithStatus(it) },
                                    onNavigateToHistory = { viewModel.selectTab(AppTab.RIWAYAT) },
                                    onExportInventoryCsv = exportInventorySave,
                                )
                                AppTab.INVENTARIS -> InventoryScreen(
                                    uiState = uiState,
                                    onSearchChange = { viewModel.updateSearchQuery(it) },
                                    onToggleCategory = { viewModel.toggleCategory(it) },
                                    onToggleBrand = { viewModel.toggleBrand(it) },
                                    onToggleStatus = { viewModel.toggleStatusFilter(it) },
                                    onClearFilters = { viewModel.clearInventoryFilters() },
                                    onSortChange = { viewModel.setSortMode(it) },
                                    onToggleTableView = { viewModel.toggleTableView() },
                                    onOpenQuickStock = { viewModel.openQuickStock(it) },
                                    onEditProduct = { viewModel.openEditProduct(it) },
                                    onAddProduct = { viewModel.openAddProduct() },
                                    onOpenProductDetail = { viewModel.openProductDetail(it) },
                                    onExportCsv = exportInventorySave,
                                )
                                AppTab.ISI_ULANG -> RestockScreen(
                                    uiState = uiState,
                                    onQuickRestock = { viewModel.quickRestockProduct(it) },
                                    onQuickRestockAll = { viewModel.quickRestockAll(it) },
                                    onOpenQuickStock = { viewModel.openQuickStock(it) },
                                    onOpenProductDetail = { viewModel.openProductDetail(it) },
                                )
                                AppTab.RIWAYAT -> HistoryScreen(
                                    uiState = uiState,
                                    onSearchChange = { viewModel.updateHistorySearch(it) },
                                    onSelectType = { viewModel.selectMovementType(it) },
                                    onSaveCsv = exportMovementsSave,
                                    onShareCsv = { exportMovementsShare() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheets
    if (showQuickStock) {
        QuickStockSheet(
            allProducts = uiState.allProducts,
            initialProduct = quickStockTarget,
            onDismiss = { viewModel.closeQuickStock() },
            onSubmit = { productId, type, qty, unit, note ->
                viewModel.submitStockMovement(productId, type, qty, unit, note)
            },
        )
    }

    if (showProductForm) {
        ProductFormSheet(
            existingProduct = editingProduct,
            onDismiss = { viewModel.closeProductForm() },
            onSave = { viewModel.saveProduct(it) },
            onDelete = { viewModel.deleteProduct(it) },
        )
    }

    detailProduct?.let { product ->
        val skuMovements = uiState.allMovements.filter { it.productId == product.id || it.sku == product.sku }
        ProductDetailSheet(
            product = product,
            recentMovements = skuMovements,
            onDismiss = { viewModel.closeProductDetail() },
            onQuickStock = { p ->
                viewModel.closeProductDetail()
                viewModel.openQuickStock(p)
            },
            onEdit = { p -> viewModel.openEditProduct(p) },
            onDelete = { p -> viewModel.deleteProduct(p) },
        )
    }
}

@Composable
private fun NavTabIcon(
    item: NavItem,
    selected: Boolean,
    lowAlertCount: Int,
) {
    val icon = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.tab == AppTab.ISI_ULANG && lowAlertCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = WuleleTheme.semantic.danger,
                    contentColor = MaterialTheme.colorScheme.onError,
                ) {
                    Text(if (lowAlertCount > 99) "99+" else lowAlertCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = stringResource(item.labelRes))
        }
    } else {
        Icon(imageVector = icon, contentDescription = stringResource(item.labelRes))
    }
}

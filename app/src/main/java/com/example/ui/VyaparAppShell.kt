package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.signOut
import com.example.data.AppLanguage
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.data.VyaparParty
import com.example.data.VyaparTransaction
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen
import com.example.ui.theme.WarmAmber
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VyaparAppShell(
    viewModel: VyaparViewModel,
    uiState: VyaparUiState,
    controls: VyaparControlsState
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    var showTxSheet by remember { mutableStateOf(false) }
    var txSheetType by remember { mutableStateOf(TransactionType.SALE) }
    var txSheetParty by remember { mutableStateOf<VyaparParty?>(null) }
    var showPlusMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    var viewingTx by remember { mutableStateOf<VyaparTransaction?>(null) }
    var deletingTx by remember { mutableStateOf<VyaparTransaction?>(null) }
    var pinActionPending by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showCalculatorDialog by remember { mutableStateOf(false) }
    var shellAuditReport by remember { mutableStateOf<com.example.data.DataAuditReport?>(null) }
    var shellImportMode by remember { mutableStateOf<String?>(null) }
    var shellImportText by remember { mutableStateOf("") }
    var showBulkTaxDialog by remember { mutableStateOf(false) }
    var showCloseFyDialog by remember { mutableStateOf(false) }
    var pendingReportId by remember { mutableStateOf<VyaparReportId?>(null) }

    var saleExpanded by remember { mutableStateOf(false) }
    var purchaseExpanded by remember { mutableStateOf(false) }
    var cashBankExpanded by remember { mutableStateOf(false) }
    var backupExpanded by remember { mutableStateOf(false) }
    var utilitiesExpanded by remember { mutableStateOf(false) }
    var helpExpanded by remember { mutableStateOf(false) }

    val successState = uiState as? VyaparUiState.Success
    val lang = successState?.lang ?: AppLanguage.EN
    val s = stringsFor(lang)
    val businessName = successState?.effectiveBusinessName ?: "RJ Mera Vyapar"

    LaunchedEffect(controls.snackbarMessage) {
        val msg = controls.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (controls.activeDestination != VyaparDestination.HOME && controls.selectedPartyForDetail == null) {
        BackHandler { viewModel.navigateTo(VyaparDestination.HOME) }
    }

    val openTxComposer: (TransactionType, VyaparParty?) -> Unit = { type, party ->
        txSheetType = type
        txSheetParty = party
        showTxSheet = true
    }

    val requestDeleteTx: (VyaparTransaction) -> Unit = { tx ->
        val settings = successState?.settings
        if (settings?.passcodeForEditDelete == true && settings.passcodePin.isNotBlank()) {
            pinActionPending = { deletingTx = tx }
        } else {
            deletingTx = tx
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                val extraCfg = successState?.extra
                val companyName = successState?.effectiveBusinessName ?: "My Company"
                val companyPhone = successState?.settings?.phone ?: "3214158501"
                val companyEmail = successState?.settings?.email ?: ""

                fun navigateDrawer(dest: VyaparDestination) {
                    scope.launch { drawerState.close() }
                    viewModel.navigateTo(dest)
                }

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header matching screenshot 1 using current app theme color
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navigateDrawer(VyaparDestination.COMPANIES) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Storefront,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = companyName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = companyPhone.ifBlank { companyEmail.ifBlank { "3214158501" } },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Change Company",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Change Company",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Exact Order: Parties, Items, Business Dashboard, Reports, Sale, Purchase, Expense, Cash & Bank, My Online Store
                    VyaparDrawerRow(
                        icon = Icons.Rounded.People,
                        label = "Parties",
                        selected = controls.activeDestination == VyaparDestination.PARTIES,
                        testTag = "drawer_parties",
                        onClick = { navigateDrawer(VyaparDestination.PARTIES) }
                    )
                    VyaparDrawerRow(
                        icon = Icons.Rounded.Inventory2,
                        label = "Items",
                        selected = controls.activeDestination == VyaparDestination.ITEMS,
                        testTag = "drawer_items",
                        onClick = { navigateDrawer(VyaparDestination.ITEMS) }
                    )
                    VyaparDrawerRow(
                        icon = Icons.Outlined.GridView,
                        label = "Business Dashboard",
                        selected = controls.activeDestination == VyaparDestination.BUSINESS_DASHBOARD,
                        testTag = "drawer_dashboard",
                        onClick = { navigateDrawer(VyaparDestination.BUSINESS_DASHBOARD) }
                    )
                    VyaparDrawerRow(
                        icon = Icons.AutoMirrored.Outlined.ShowChart,
                        label = "Reports",
                        selected = controls.activeDestination == VyaparDestination.REPORTS,
                        testTag = "drawer_reports",
                        onClick = {
                            pendingReportId = null
                            navigateDrawer(VyaparDestination.REPORTS)
                        }
                    )

                    VyaparDrawerRow(
                        icon = Icons.Outlined.ReceiptLong,
                        label = "Sale",
                        selected = controls.activeDestination == VyaparDestination.SALE,
                        expanded = saleExpanded,
                        testTag = "drawer_sale",
                        onClick = { saleExpanded = !saleExpanded }
                    )
                    if (saleExpanded) {
                        VyaparDrawerSubItem("Sale Invoices") { navigateDrawer(VyaparDestination.SALE) }
                        if (extraCfg?.estimateEnabled != false) {
                            VyaparDrawerSubItem("Estimate / Quotation") { navigateDrawer(VyaparDestination.ORDERS_ESTIMATES) }
                        }
                        if (extraCfg?.salePurchaseOrderEnabled != false) {
                            VyaparDrawerSubItem("Sale Order") { navigateDrawer(VyaparDestination.ORDERS_ESTIMATES) }
                        }
                        if (extraCfg?.deliveryChallanEnabled != false) {
                            VyaparDrawerSubItem("Delivery Challan") { navigateDrawer(VyaparDestination.CHALLAN_RETURNS) }
                        }
                        VyaparDrawerSubItem("Sale Return / Credit Note") { navigateDrawer(VyaparDestination.CHALLAN_RETURNS) }
                    }

                    VyaparDrawerRow(
                        icon = Icons.Outlined.ShoppingCart,
                        label = "Purchase",
                        selected = controls.activeDestination == VyaparDestination.PURCHASE,
                        expanded = purchaseExpanded,
                        testTag = "drawer_purchase",
                        onClick = { purchaseExpanded = !purchaseExpanded }
                    )
                    if (purchaseExpanded) {
                        VyaparDrawerSubItem("Purchase Bills") { navigateDrawer(VyaparDestination.PURCHASE) }
                        if (extraCfg?.salePurchaseOrderEnabled != false) {
                            VyaparDrawerSubItem("Purchase Order") { navigateDrawer(VyaparDestination.ORDERS_ESTIMATES) }
                        }
                        VyaparDrawerSubItem("Purchase Return / Debit Note") { navigateDrawer(VyaparDestination.CHALLAN_RETURNS) }
                    }

                    VyaparDrawerRow(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        label = "Expense",
                        selected = controls.activeDestination == VyaparDestination.EXPENSES,
                        testTag = "drawer_expenses",
                        trailingAction = {
                            IconButton(
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    openTxComposer(TransactionType.EXPENSE, null)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddCircleOutline,
                                    contentDescription = "Quick Add Expense",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        },
                        onClick = { navigateDrawer(VyaparDestination.EXPENSES) }
                    )

                    VyaparDrawerRow(
                        icon = Icons.Outlined.AccountBalance,
                        label = "Cash & Bank",
                        selected = controls.activeDestination == VyaparDestination.CASH_BANK ||
                            controls.activeDestination == VyaparDestination.FIXED_ASSETS ||
                            controls.activeDestination == VyaparDestination.STOCK_TRANSFER,
                        expanded = cashBankExpanded,
                        testTag = "drawer_cash_bank",
                        onClick = { cashBankExpanded = !cashBankExpanded }
                    )
                    if (cashBankExpanded) {
                        VyaparDrawerSubItem("Cash & Bank Summary") { navigateDrawer(VyaparDestination.CASH_BANK) }
                        VyaparDrawerSubItem("Adjust Cash") {
                            scope.launch { drawerState.close() }
                            openTxComposer(TransactionType.CASH_ADJUST, null)
                        }
                        VyaparDrawerSubItem("Adjust Bank") {
                            scope.launch { drawerState.close() }
                            openTxComposer(TransactionType.BANK_ADJUST, null)
                        }
                        if (extraCfg?.fixedAssetsEnabled != false) {
                            VyaparDrawerSubItem("Fixed Assets") { navigateDrawer(VyaparDestination.FIXED_ASSETS) }
                        }
                        if (extraCfg?.storeTransferEnabled != false) {
                            VyaparDrawerSubItem("Stock Transfer") { navigateDrawer(VyaparDestination.STOCK_TRANSFER) }
                        }
                    }

                    VyaparDrawerRow(
                        icon = Icons.Outlined.Storefront,
                        label = "My Online Store",
                        selected = controls.activeDestination == VyaparDestination.ONLINE_STORE,
                        showNewBadge = true,
                        testTag = "drawer_online_store",
                        onClick = { navigateDrawer(VyaparDestination.ONLINE_STORE) }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )

                    VyaparDrawerRow(
                        icon = Icons.Rounded.Sync,
                        label = "Sync & Share",
                        selected = controls.activeDestination == VyaparDestination.SYNC_DESKTOP,
                        testTag = "drawer_sync_desktop",
                        onClick = { navigateDrawer(VyaparDestination.SYNC_DESKTOP) }
                    )
                    VyaparDrawerRow(
                        icon = Icons.Rounded.Settings,
                        label = "Settings",
                        selected = controls.activeDestination == VyaparDestination.SETTINGS,
                        showNewBadge = true,
                        testTag = "drawer_settings",
                        onClick = { navigateDrawer(VyaparDestination.SETTINGS) }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )

                    VyaparDrawerRow(
                        icon = Icons.Rounded.History,
                        label = "Backup/Restore",
                        subtitle = "Auto backup not enabled.",
                        selected = controls.activeDestination == VyaparDestination.BACKUP_RESTORE,
                        expanded = backupExpanded,
                        testTag = "drawer_backup_restore",
                        onClick = { backupExpanded = !backupExpanded }
                    )
                    if (backupExpanded) {
                        VyaparDrawerSubItem("Backup / Restore") { navigateDrawer(VyaparDestination.BACKUP_RESTORE) }
                        VyaparDrawerSubItem("User Management") { navigateDrawer(VyaparDestination.USER_MANAGEMENT) }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )

                    VyaparDrawerRow(
                        icon = Icons.Rounded.Share,
                        label = "Share on WhatsApp",
                        selected = false,
                        iconTint = Color(0xFF25D366),
                        testTag = "drawer_share_whatsapp",
                        onClick = {
                            scope.launch { drawerState.close() }
                            val phoneNote = successState?.settings?.phone?.takeIf { it.isNotBlank() }?.let { "\nContact: $it" } ?: ""
                            shareOnWhatsApp(
                                context = context,
                                subject = businessName,
                                body = "Manage billing, stock, and khata with *$businessName* on RJ Mera Vyapar.$phoneNote"
                            )
                        }
                    )

                    VyaparDrawerRow(
                        icon = Icons.Outlined.WorkOutline,
                        label = "Utilities",
                        selected = controls.activeDestination == VyaparDestination.UTILITIES,
                        expanded = utilitiesExpanded,
                        testTag = "drawer_utilities",
                        onClick = { utilitiesExpanded = !utilitiesExpanded }
                    )
                    if (utilitiesExpanded) {
                        VyaparDrawerSubItem("Verify my data") {
                            scope.launch { drawerState.close() }
                            shellAuditReport = if (successState != null) {
                                com.example.data.VyaparDataTools.verifyBusinessData(
                                    successState.parties,
                                    successState.items,
                                    successState.transactions
                                )
                            } else null
                        }
                        VyaparDrawerSubItem("Open Calculator") {
                            scope.launch { drawerState.close() }
                            showCalculatorDialog = true
                        }
                        VyaparDrawerSubItem("Import Items") {
                            scope.launch { drawerState.close() }
                            shellImportText = ""
                            shellImportMode = "ITEMS"
                        }
                        VyaparDrawerSubItem("Import from BillBook") {
                            scope.launch { drawerState.close() }
                            shellImportText = ""
                            shellImportMode = "BILLBOOK"
                        }
                        VyaparDrawerSubItem("Bulk Update Tax Slab") {
                            scope.launch { drawerState.close() }
                            showBulkTaxDialog = true
                        }
                        VyaparDrawerSubItem("Export Items") {
                            scope.launch { drawerState.close() }
                            if (successState != null) {
                                val csv = com.example.data.VyaparDataTools.exportItemsToCsv(successState.items)
                                sharePlainText(context, "${successState.effectiveBusinessName} Items CSV", csv)
                            }
                        }
                        VyaparDrawerSubItem("Import Parties") {
                            scope.launch { drawerState.close() }
                            shellImportText = ""
                            shellImportMode = "PARTIES"
                        }
                        VyaparDrawerSubItem("Recycle Bin") {
                            navigateDrawer(VyaparDestination.RECYCLE_BIN)
                        }
                        VyaparDrawerSubItem("Close Financial Year") {
                            scope.launch { drawerState.close() }
                            showCloseFyDialog = true
                        }
                    }

                    VyaparDrawerRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        label = "Help & Support",
                        selected = false,
                        expanded = helpExpanded,
                        testTag = "drawer_help_support",
                        onClick = { helpExpanded = !helpExpanded }
                    )
                    if (helpExpanded) {
                        VyaparDrawerSubItem("Quick Help & Support") {
                            scope.launch { drawerState.close() }
                            showHelpDialog = true
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Version : 34.0.1",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 58.dp, vertical = 6.dp)
                    )
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                                scope.launch { drawerState.close() }
                                showPrivacyDialog = true
                            }
                            .padding(horizontal = 58.dp)
                    ) {
                        Text(
                            text = "Privacy Policy",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    ) {
        val activeExtra = successState?.extra
        val homeStyle = activeExtra?.resolvedHomeStyle() ?: "SKY_LEDGER"
        val isHomeOrDashboard = controls.activeDestination == VyaparDestination.HOME ||
            controls.activeDestination == VyaparDestination.BUSINESS_DASHBOARD
        val isClassicHome = controls.activeDestination == VyaparDestination.HOME && homeStyle != "DASHBOARD"
        val themeManager = remember { com.example.ui.theme.ThemeManager.getInstance(context) }
        val currentAppTheme = themeManager.current
        val hasAppTheme = currentAppTheme != null
        val isSkyTheme = isClassicHome && homeStyle == "SKY_LEDGER" && !hasAppTheme
        val hasWallpaper = isHomeOrDashboard && activeExtra != null && isWallpaperRenderable(activeExtra)
        val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
        val skyGradientBrush = if (isLightSurface) {
            Brush.verticalGradient(listOf(Color(0xFFBBE0FF), Color(0xFFC8E5FF), Color(0xFFD5ECFF)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFF0E2036), Color(0xFF132A45), Color(0xFF183454)))
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isSkyTheme && !hasWallpaper) Modifier.background(skyGradientBrush) else Modifier)
        ) {
            if (hasWallpaper && activeExtra != null) {
                HomeWallpaperBackground(
                    wallpaperType = activeExtra.homeWallpaperType,
                    galleryPath = activeExtra.homeWallpaperGalleryPath,
                    isLightSurface = isLightSurface,
                    modifier = Modifier.fillMaxSize()
                )
            }
            val useRail = maxWidth >= 720.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = if (hasWallpaper || isSkyTheme) Color.Transparent else MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    if (controls.activeDestination == VyaparDestination.SETTINGS ||
                        controls.activeDestination == VyaparDestination.REPORTS ||
                        controls.activeDestination == VyaparDestination.BUSINESS_DASHBOARD
                    ) {
                        Unit
                    } else if (isClassicHome) {
                        val isDefaultName = businessName.isBlank() ||
                            businessName == "RJ Mera Vyapar" ||
                            businessName == "My Company"
                        val titleLabel = if (isDefaultName) s.enterBusinessName else businessName
                        val titleColor = when {
                            hasAppTheme -> MaterialTheme.colorScheme.onPrimary
                            isSkyTheme -> if (isLightSurface) Color(0xFF0E4DFD) else Color(0xFF60A5FA)
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val topBarSurfaceColor = when {
                            hasWallpaper -> Color.Transparent
                            hasAppTheme -> MaterialTheme.colorScheme.primary
                            isSkyTheme -> Color.Transparent
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val iconTint = if (hasAppTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

                        Surface(
                            color = topBarSurfaceColor,
                            shadowElevation = if (hasWallpaper || isSkyTheme) 0.dp else if (hasAppTheme) 2.dp else 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .statusBarsPadding()
                                        .heightIn(min = 58.dp)
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("menu_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Menu,
                                            contentDescription = "Open Menu",
                                            tint = iconTint
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clickable { showRenameDialog = true }
                                            .padding(horizontal = 4.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Row(verticalAlignment = Alignment.Top) {
                                            if (isDefaultName && !isSkyTheme) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(PayRed)
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                            }
                                            Text(
                                                text = titleLabel,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = titleColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (!isSkyTheme) {
                                        IconButton(
                                            onClick = { viewModel.navigateTo(VyaparDestination.BUSINESS_DASHBOARD) },
                                            modifier = Modifier.testTag("topbar_dashboard_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.WorkspacePremium,
                                                contentDescription = "Open Business Dashboard",
                                                tint = if (hasAppTheme) Color(0xFFFFD700) else PayRed
                                            )
                                        }
                                        IconButton(
                                            onClick = { showAlertsDialog = true },
                                            modifier = Modifier.testTag("topbar_alerts_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Notifications,
                                                contentDescription = "Business Alerts",
                                                tint = if (hasAppTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val phoneNote = successState?.settings?.phone?.takeIf { it.isNotBlank() }?.let { "\nPh: $it" } ?: ""
                                            shareOnWhatsApp(
                                                context = context,
                                                subject = businessName,
                                                body = "*$businessName* — Billing, Stock & Khata on RJ Mera Vyapar.$phoneNote"
                                            )
                                        },
                                        modifier = Modifier.testTag("topbar_share_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Redo,
                                            contentDescription = "Share Business",
                                            tint = if (hasAppTheme) MaterialTheme.colorScheme.onPrimary else PayRed
                                        )
                                    }
                                }
                                if (!isSkyTheme) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                }
                            }
                        }
                    } else {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                                actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("menu_button")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "Open Menu")
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = businessName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = controls.activeDestination.displayLabel(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                }
                            },
                            actions = {
                                if (controls.activeDestination == VyaparDestination.BUSINESS_DASHBOARD) {
                                    IconButton(
                                        onClick = { viewModel.navigateTo(VyaparDestination.HOME) },
                                        modifier = Modifier.testTag("topbar_home_button")
                                    ) {
                                        Icon(Icons.Rounded.Home, contentDescription = "Home (Parties / Tx / Items)")
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val next = if (lang == AppLanguage.EN) AppLanguage.UR else AppLanguage.EN
                                        viewModel.switchLanguage(next)
                                    },
                                    modifier = Modifier.testTag("topbar_lang_button")
                                ) {
                                    Icon(Icons.Rounded.Translate, contentDescription = "Switch Language")
                                }
                                IconButton(
                                    onClick = { viewModel.navigateTo(VyaparDestination.SETTINGS) },
                                    modifier = Modifier.testTag("topbar_settings_button")
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && controls.activeDestination != VyaparDestination.SETTINGS && controls.activeDestination != VyaparDestination.REPORTS) {
                        if (isClassicHome) {
                            ClassicVyaparBottomBar(
                                strings = s,
                                isSkyTheme = isSkyTheme,
                                hasAppTheme = hasAppTheme,
                                onTakePaymentClick = { openTxComposer(TransactionType.PAYMENT_IN, null) },
                                onPlusClick = { showPlusMenu = true },
                                onAddSaleClick = { openTxComposer(TransactionType.SALE, null) }
                            )
                        } else {
                            VyaparBottomActionBar(
                                strings = s,
                                onSaleClick = { openTxComposer(TransactionType.SALE, null) },
                                onPayInClick = { openTxComposer(TransactionType.PAYMENT_IN, null) },
                                onPlusClick = { showPlusMenu = true },
                                onPurchaseClick = { openTxComposer(TransactionType.PURCHASE, null) },
                                onPayOutClick = { openTxComposer(TransactionType.PAYMENT_OUT, null) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        val railItems = listOf(
                            VyaparDestination.HOME to Icons.Rounded.Home,
                            VyaparDestination.PARTIES to Icons.Rounded.People,
                            VyaparDestination.ITEMS to Icons.Rounded.Inventory2,
                            VyaparDestination.SALE to Icons.Rounded.PointOfSale,
                            VyaparDestination.REPORTS to Icons.Rounded.Assessment,
                            VyaparDestination.UTILITIES to Icons.Rounded.Build
                        )
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            railItems.forEach { (dest, icon) ->
                                NavigationRailItem(
                                    selected = controls.activeDestination == dest,
                                    onClick = { viewModel.navigateTo(dest) },
                                    icon = { Icon(icon, contentDescription = dest.label) },
                                    label = { Text(dest.displayLabel(lang)) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 780.dp)
                                .align(Alignment.TopCenter)
                        ) {
                            when (uiState) {
                                is VyaparUiState.Loading -> {
                                    SplashScreen(progress = 0.65f)
                                }
                                is VyaparUiState.Error -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize().padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(
                                                    Icons.Rounded.ErrorOutline,
                                                    contentDescription = "Error",
                                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                                    modifier = Modifier.size(30.dp)
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(uiState.message, color = MaterialTheme.colorScheme.onErrorContainer)
                                            }
                                        }
                                    }
                                }
                                is VyaparUiState.Success -> {
                                    when (controls.activeDestination) {
                                        VyaparDestination.HOME -> {
                                            val resolvedHome = uiState.extra.resolvedHomeStyle()
                                            if (resolvedHome == "DASHBOARD") {
                                                HomeDashboardScreen(
                                                    state = uiState,
                                                    onQuickTransaction = { type -> openTxComposer(type, null) },
                                                    onNavigate = viewModel::navigateTo,
                                                    onEditBusinessName = { showRenameDialog = true },
                                                    onViewTransaction = { viewingTx = it },
                                                    onDeleteTransaction = requestDeleteTx
                                                )
                                            } else {
                                                ClassicVyaparHomeScreen(
                                                    state = uiState,
                                                    isSaving = controls.isSaving,
                                                    onQuickTransaction = { type -> openTxComposer(type, null) },
                                                    onSelectParty = { party ->
                                                        viewModel.navigateTo(VyaparDestination.PARTIES)
                                                        viewModel.openPartyDetail(party)
                                                    },
                                                    onSaveParty = viewModel::saveParty,
                                                    onSaveItem = viewModel::saveItem,
                                                    onAdjustStock = viewModel::adjustItemStock,
                                                    onDeleteItem = viewModel::trashItem,
                                                    onViewTransaction = { viewingTx = it },
                                                    onDeleteTransaction = requestDeleteTx,
                                                    hasWallpaper = hasWallpaper
                                                )
                                            }
                                        }
                                        VyaparDestination.BUSINESS_DASHBOARD -> BusinessDashboardScreen(
                                            state = uiState,
                                            hasWallpaper = hasWallpaper,
                                            showStandaloneTopBar = true,
                                            onOpenMenu = { scope.launch { drawerState.open() } },
                                            onBack = { viewModel.navigateTo(VyaparDestination.HOME) },
                                            onOpenReport = { reportId ->
                                                pendingReportId = reportId
                                                viewModel.navigateTo(VyaparDestination.REPORTS)
                                            },
                                            onSeeAllReports = {
                                                pendingReportId = null
                                                viewModel.navigateTo(VyaparDestination.REPORTS)
                                            }
                                        )
                                        VyaparDestination.PARTIES -> PartiesScreen(
                                            state = uiState,
                                            selectedParty = controls.selectedPartyForDetail,
                                            isSaving = controls.isSaving,
                                            onSelectParty = viewModel::openPartyDetail,
                                            onSaveParty = viewModel::saveParty,
                                            onDeleteParty = viewModel::trashParty,
                                            onStartTransactionForParty = { type, party -> openTxComposer(type, party) },
                                            onViewTransaction = { viewingTx = it },
                                            onDeleteTransaction = requestDeleteTx
                                        )
                                        VyaparDestination.ITEMS -> ItemsScreen(
                                            state = uiState,
                                            isSaving = controls.isSaving,
                                            onSaveItem = viewModel::saveItem,
                                            onAdjustStock = viewModel::adjustItemStock,
                                            onDeleteItem = viewModel::trashItem
                                        )
                                        VyaparDestination.SALE -> FilteredTransactionsScreen(
                                            title = s.saleList,
                                            primaryType = TransactionType.SALE,
                                            includedTypes = setOf(TransactionType.SALE),
                                            ctaLabel = s.addSale,
                                            state = uiState,
                                            onAddClick = { openTxComposer(it, null) },
                                            onViewTransaction = { viewingTx = it },
                                            onDeleteTransaction = requestDeleteTx
                                        )
                                        VyaparDestination.PURCHASE -> FilteredTransactionsScreen(
                                            title = s.purchaseList,
                                            primaryType = TransactionType.PURCHASE,
                                            includedTypes = setOf(TransactionType.PURCHASE),
                                            ctaLabel = s.addPurchase,
                                            state = uiState,
                                            onAddClick = { openTxComposer(it, null) },
                                            onViewTransaction = { viewingTx = it },
                                            onDeleteTransaction = requestDeleteTx
                                        )
                                        VyaparDestination.ORDERS_ESTIMATES -> FilteredTransactionsScreen(
                                            title = s.ordersEstimates,
                                            primaryType = TransactionType.ESTIMATE,
                                            includedTypes = setOf(
                                                TransactionType.ESTIMATE,
                                                TransactionType.SALE_ORDER,
                                                TransactionType.PURCHASE_ORDER
                                            ),
                                            ctaLabel = "+ Estimate",
                                            secondaryCta = "+ Order" to TransactionType.SALE_ORDER,
                                            state = uiState,
                                            onAddClick = { openTxComposer(it, null) },
                                            onViewTransaction = { viewingTx = it },
                                            onDeleteTransaction = requestDeleteTx
                                        )
                                        VyaparDestination.CHALLAN_RETURNS -> FilteredTransactionsScreen(
                                            title = "${s.deliveryChallan} & ${s.goodsReturn}",
                                            primaryType = TransactionType.DELIVERY_CHALLAN,
                                            includedTypes = setOf(
                                                TransactionType.DELIVERY_CHALLAN,
                                                TransactionType.SALE_RETURN,
                                                TransactionType.PURCHASE_RETURN
                                            ),
                                            ctaLabel = "+ Challan",
                                            secondaryCta = "+ Return" to TransactionType.SALE_RETURN,
                                            state = uiState,
                                            onAddClick = { openTxComposer(it, null) },
                                            onViewTransaction = { viewingTx = it },
                                            onDeleteTransaction = requestDeleteTx
                                        )
                                        VyaparDestination.EXPENSES -> FilteredTransactionsScreen(
                                            title = "${s.expenses} & ${s.otherIncome}",
                                            primaryType = TransactionType.EXPENSE,
                                            includedTypes = setOf(TransactionType.EXPENSE, TransactionType.OTHER_INCOME),
                                            ctaLabel = "+ Expense",
                                            secondaryCta = "+ Income" to TransactionType.OTHER_INCOME,
                                            state = uiState,
                                            onAddClick = { openTxComposer(it, null) },
                                            onViewTransaction = { viewingTx = it },
                                            onDeleteTransaction = requestDeleteTx
                                        )
                                        VyaparDestination.CASH_BANK -> CashAndBankScreen(
                                            state = uiState,
                                            onAdjustCashClick = { openTxComposer(TransactionType.CASH_ADJUST, null) },
                                            onAdjustBankClick = { openTxComposer(TransactionType.BANK_ADJUST, null) },
                                            onViewTransaction = { viewingTx = it },
                                            onDeleteTransaction = requestDeleteTx
                                        )
                                        VyaparDestination.FIXED_ASSETS -> FixedAssetsScreen(
                                            state = uiState,
                                            isSaving = controls.isSaving,
                                            onSaveAsset = viewModel::saveFixedAsset,
                                            onDeleteAsset = viewModel::deleteFixedAsset
                                        )
                                        VyaparDestination.STOCK_TRANSFER -> StockTransferScreen(
                                            state = uiState,
                                            isSaving = controls.isSaving,
                                            onTransfer = viewModel::transferStock
                                        )
                                        VyaparDestination.COMPANIES -> ManageCompaniesScreen(
                                            state = uiState,
                                            isSaving = controls.isSaving,
                                            onSwitchCompany = viewModel::switchCompany,
                                            onSaveCompany = { cid, n, ph, em, gs, addr, tag, profile, done ->
                                                val shouldSwitch = cid == null || cid == uiState.activeCompanyId
                                                viewModel.saveCompany(cid, n, ph, em, gs, addr, tag, shouldSwitch, profile, done)
                                            }
                                        )
                                        VyaparDestination.ONLINE_STORE -> OnlineStoreScreen(
                                            state = uiState,
                                            onToggleOnlineStore = { enabled ->
                                                val updated = uiState.extra.copy(onlineStoreEnabled = enabled)
                                                viewModel.saveBusinessSettings(uiState.settings.copy(configJson = updated.toJsonString()))
                                            }
                                        )
                                        VyaparDestination.SYNC_DESKTOP -> SyncAndDesktopScreen(
                                            state = uiState,
                                            onToggleEnhancedSync = { enabled ->
                                                val updated = uiState.extra.copy(enhancedSyncEnabled = enabled)
                                                viewModel.saveBusinessSettings(uiState.settings.copy(configJson = updated.toJsonString()))
                                            }
                                        )
                                        VyaparDestination.BACKUP_RESTORE -> BackupRestoreScreen(
                                            state = uiState,
                                            isSaving = controls.isSaving,
                                            onBackupNow = viewModel::markBackupCompleted,
                                            onRestoreJson = viewModel::restoreBackup,
                                            onRestoreParsedBackup = viewModel::restoreParsedBackup,
                                            onShowMessage = viewModel::showMessage,
                                            onUpdateAutoBackup = { auto, freq ->
                                                val updated = uiState.extra.copy(autoBackupEnabled = auto, backupFrequency = freq)
                                                viewModel.saveBusinessSettings(uiState.settings.copy(configJson = updated.toJsonString()))
                                            }
                                        )
                                        VyaparDestination.USER_MANAGEMENT -> UserManagementScreen(
                                            state = uiState,
                                            isSaving = controls.isSaving,
                                            onSaveMember = viewModel::saveUserRole,
                                            onDeleteMember = viewModel::deleteUserRole
                                        )
                                        VyaparDestination.UTILITIES -> UtilitiesScreen(
                                            state = uiState,
                                            isSaving = controls.isSaving,
                                            onImportItems = viewModel::importItems,
                                            onImportParties = viewModel::importParties,
                                            onRestoreParty = viewModel::restoreParty,
                                            onDeletePartyPermanent = viewModel::deletePartyPermanently,
                                            onRestoreItem = viewModel::restoreItem,
                                            onDeleteItemPermanent = viewModel::deleteItemPermanently,
                                            onRestoreTransaction = viewModel::restoreTransaction,
                                            onDeleteTxPermanent = viewModel::deleteTransactionPermanently,
                                            onBulkUpdateTax = viewModel::bulkUpdateItemTaxRate,
                                            onOpenRecycleBin = { viewModel.navigateTo(VyaparDestination.RECYCLE_BIN) }
                                        )
                                        VyaparDestination.RECYCLE_BIN -> RecycleBinScreen(
                                            state = uiState,
                                            onRestoreTransaction = viewModel::restoreTransaction,
                                            onDeleteTxPermanent = viewModel::deleteTransactionPermanently,
                                            onBack = { viewModel.navigateTo(VyaparDestination.HOME) }
                                        )
                                        VyaparDestination.REPORTS -> ReportsScreen(
                                            state = uiState,
                                            initialReport = pendingReportId,
                                            onBack = {
                                                pendingReportId = null
                                                viewModel.navigateTo(VyaparDestination.HOME)
                                            }
                                        )
                                        VyaparDestination.SETTINGS -> SettingsScreen(
                                            settings = uiState.settings,
                                            isSaving = controls.isSaving,
                                            onQuickThemeChange = viewModel::quickUpdateTheme,
                                            onSwitchLanguage = viewModel::switchLanguage,
                                            onSaveSettings = { viewModel.saveBusinessSettings(it) },
                                            onOpenUserManagement = { viewModel.navigateTo(VyaparDestination.USER_MANAGEMENT) },
                                            onOpenBackupRestore = { viewModel.navigateTo(VyaparDestination.BACKUP_RESTORE) },
                                            onOpenStockTransfer = { viewModel.navigateTo(VyaparDestination.STOCK_TRANSFER) },
                                            onBack = { viewModel.navigateTo(VyaparDestination.HOME) },
                                            onSignOutClick = { showSignOutDialog = true }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTxSheet && successState != null) {
        TransactionEntrySheet(
            initialType = txSheetType,
            preselectedParty = txSheetParty,
            state = successState,
            isSaving = controls.isSaving,
            onDismiss = { showTxSheet = false },
            onSubmit = { type, inv, partyId, partyName, dateKey, dueDate, terms, mode, acc, po, trans, addF, linkedId, printChallan, sub, disc, tax, charges, total, paid, notes, items ->
                viewModel.createTransaction(
                    type, inv, partyId, partyName, dateKey, dueDate, terms, mode, acc, po,
                    trans, addF, linkedId, printChallan, sub, disc, tax, charges, total, paid, notes, items
                ) { createdTx ->
                    showTxSheet = false
                    if (createdTx != null && successState.extra.invoicePreviewEnabled && type.isItemDocument()) {
                        viewingTx = createdTx
                    }
                }
            }
        )
    }

    if (showPlusMenu) {
        ModalBottomSheet(
            onDismissRequest = { showPlusMenu = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Create New Entry", style = MaterialTheme.typography.titleLarge)
                val extraCfg = successState?.extra
                listOf(
                    TransactionType.SALE,
                    TransactionType.PURCHASE,
                    TransactionType.PAYMENT_IN,
                    TransactionType.PAYMENT_OUT,
                    TransactionType.EXPENSE,
                    TransactionType.OTHER_INCOME,
                    TransactionType.ESTIMATE,
                    TransactionType.SALE_ORDER,
                    TransactionType.PURCHASE_ORDER,
                    TransactionType.DELIVERY_CHALLAN,
                    TransactionType.SALE_RETURN,
                    TransactionType.PURCHASE_RETURN
                ).filter { t ->
                    if (extraCfg == null) true else when (t) {
                        TransactionType.OTHER_INCOME -> extraCfg.otherIncomeEnabled
                        TransactionType.ESTIMATE -> extraCfg.estimateEnabled
                        TransactionType.SALE_ORDER, TransactionType.PURCHASE_ORDER -> extraCfg.salePurchaseOrderEnabled
                        TransactionType.DELIVERY_CHALLAN -> extraCfg.deliveryChallanEnabled
                        else -> true
                    }
                }.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { t ->
                            OutlinedButton(
                                onClick = {
                                    showPlusMenu = false
                                    openTxComposer(t, null)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text(t.displayShort(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog && successState != null) {
        var newName by remember(successState.effectiveBusinessName) {
            mutableStateOf(successState.effectiveBusinessName)
        }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(s.enterBusinessName) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(80) },
                    label = { Text("Shop / Business Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            viewModel.saveBusinessSettings(
                                successState.settings.copy(businessName = newName.trim()),
                                successMsg = "Business name updated"
                            ) { showRenameDialog = false }
                        }
                    }
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text(s.cancel) }
            }
        )
    }

    viewingTx?.let { tx ->
        val settings = successState?.settings
        if (settings != null) {
            InvoicePrintPreviewDialog(
                tx = tx,
                settings = settings,
                onDismiss = { viewingTx = null },
                onConvertToBill = { src -> viewModel.convertToFinalInvoice(src) }
            )
        }
    }

    deletingTx?.let { tx ->
        val sym = successState?.settings?.currencySymbol ?: "Rs"
        AlertDialog(
            onDismissRequest = { deletingTx = null },
            title = { Text("Move ${tx.resolvedType().shortLabel} to Recycle Bin?") },
            text = {
                Text("Move ${tx.invoiceNumber} (${VyaparFormatters.formatAmount(tx.totalAmount, sym)}) to Recycle Bin? Party balance and stock will be reverted safely.")
            },
            confirmButton = {
                TextButton(onClick = { deletingTx = null; viewModel.trashTransaction(tx) }) {
                    Text("Move to Bin", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTx = null }) { Text(s.cancel) }
            }
        )
    }

    pinActionPending?.let { action ->
        val expectedPin = successState?.settings?.passcodePin.orEmpty()
        PasscodePromptDialog(
            expectedPin = expectedPin,
            title = "Passcode Required",
            onDismiss = { pinActionPending = null },
            onVerified = {
                pinActionPending = null
                action()
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("${s.signOut}?") },
            text = { Text("Sign out of your RJ Mera Vyapar account?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                ) { Text(s.signOut) }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text(s.cancel) }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy") },
            text = {
                Text("Your business records, parties, items, invoices, and backups are tied strictly to your signed-in Google account and synced securely. Only you and authorized team roles can access your company data.")
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Help & Support") },
            text = {
                Text("• Use + or Sale/Payment buttons at the bottom for fast billing.\n• Use Backup/Restore in the menu to export JSON or restore .vyp/.zip backups.\n• Switch between Classic Display and Business Dashboard anytime from the menu or Settings -> General -> Change RJ Vyapar Theme.")
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Got It") }
            }
        )
    }

    if (showAlertsDialog && successState != null) {
        val lowCount = successState.lowStockItems.size
        val dueParties = successState.parties.filter { it.balance > 0.01 }
        val sym = successState.settings.currencySymbol
        AlertDialog(
            onDismissRequest = { showAlertsDialog = false },
            title = { Text("Business Alerts") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (lowCount > 0) "$lowCount item(s) are low on stock." else "All stock levels look healthy.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (dueParties.isNotEmpty()) {
                            "${dueParties.size} customer(s) owe ${VyaparFormatters.formatAmount(successState.totalToReceive, sym, successState.settings.decimalPlaces)}."
                        } else {
                            "No pending customer receivables."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAlertsDialog = false
                    viewModel.navigateTo(VyaparDestination.BUSINESS_DASHBOARD)
                }) { Text("Dashboard") }
            },
            dismissButton = {
                TextButton(onClick = { showAlertsDialog = false }) { Text("Close") }
            }
        )
    }

    if (showCalculatorDialog) {
        VyaparCalculatorDialog(onDismiss = { showCalculatorDialog = false })
    }

    shellAuditReport?.let { report ->
        AlertDialog(
            onDismissRequest = { shellAuditReport = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (report.isHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (report.isHealthy) ReceiveGreen else WarmAmber
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (report.isHealthy) "Data is Healthy!" else "Audit Warnings (${report.issues.size})")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Checked ${report.checkedParties} parties, ${report.checkedItems} items, ${report.checkedTransactions} bills.")
                    if (report.issues.isEmpty()) {
                        Text("No duplicate bills, negative stock, or overpaid invoices detected.", color = ReceiveGreen)
                    } else {
                        report.issues.take(8).forEach { issue ->
                            Text("• $issue", style = MaterialTheme.typography.bodySmall, color = PayRed)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { shellAuditReport = null }) { Text("OK") } }
        )
    }

    shellImportMode?.let { mode ->
        val title = when (mode) {
            "BILLBOOK" -> "Import from BillBook (NEW)"
            "PARTIES" -> "Import Parties (CSV/JSON)"
            else -> "Import Items (CSV/JSON)"
        }
        val hint = when (mode) {
            "PARTIES" -> "Ali Traders,03001234567,CUSTOMER,1500,Main Market"
            "BILLBOOK" -> "{\"items\":[{\"itemName\":\"Sugar 1kg\",\"selling_price\":150,\"purchase_price\":130,\"opening_stock\":40}]}"
            else -> "Basmati Rice,Kg,320,270,50,5"
        }

        val filePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
            contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        val text = inputStream.bufferedReader().use { it.readText() }
                        if (text.isNotBlank()) {
                            shellImportText = text
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("VyaparAppShell", "Failed to read file", e)
                }
            }
        }

        AlertDialog(
            onDismissRequest = { shellImportMode = null },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { filePickerLauncher.launch(arrayOf("text/*", "application/json", "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Choose CSV / Excel / JSON File")
                    }
                    Text(
                        text = if (mode == "PARTIES") "Or paste Party data (Name,Phone,Type,Balance,Address):" else "Or paste rows (CSV or JSON):",
                        style = MaterialTheme.typography.labelMedium
                    )
                    OutlinedTextField(
                        value = shellImportText,
                        onValueChange = { shellImportText = it },
                        placeholder = { Text(hint, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val input = shellImportText
                        if (input.isNotBlank()) {
                            if (mode == "PARTIES") {
                                val parties = com.example.data.VyaparDataTools.parsePartiesImport(input)
                                viewModel.importParties(parties) {
                                    shellImportMode = null
                                    shellImportText = ""
                                }
                            } else {
                                val items = com.example.data.VyaparDataTools.parseItemsImport(input)
                                val src = if (mode == "BILLBOOK") "Imported from BillBook" else "Imported CSV Items"
                                viewModel.importItems(items, src) {
                                    shellImportMode = null
                                    shellImportText = ""
                                }
                            }
                        }
                    }
                ) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { shellImportMode = null }) { Text("Cancel") }
            }
        )
    }

    if (showBulkTaxDialog && successState != null) {
        BulkUpdateTaxDialog(
            categories = listOf("All Categories") + successState.items.map { it.category.ifBlank { "General" } }.distinct(),
            onDismiss = { showBulkTaxDialog = false },
            onConfirm = { rate, cat ->
                viewModel.bulkUpdateItemTaxRate(rate, cat)
                showBulkTaxDialog = false
            }
        )
    }

    if (showCloseFyDialog && successState != null) {
        val sym = successState.settings.currencySymbol
        val dec = successState.settings.decimalPlaces
        AlertDialog(
            onDismissRequest = { showCloseFyDialog = false },
            title = { Text("Close Financial Year Summary") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Business: ${successState.effectiveBusinessName}", fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Text("Total Sales: ${VyaparFormatters.formatAmount(successState.totalSaleAll, sym, dec)}")
                    Text("Total Purchases: ${VyaparFormatters.formatAmount(successState.totalPurchaseAll, sym, dec)}")
                    Text("Total Expenses: ${VyaparFormatters.formatAmount(successState.totalExpenseAll, sym, dec)}")
                    Text("Net Profit: ${VyaparFormatters.formatAmount(successState.netProfitAll, sym, dec)}", color = ReceiveGreen, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Text("Carry-Forward Stock Value: ${VyaparFormatters.formatAmount(successState.totalStockValue, sym, dec)}")
                    Text("Carry-Forward Receivables: ${VyaparFormatters.formatAmount(successState.totalToReceive, sym, dec)}")
                    Text("Carry-Forward Payables: ${VyaparFormatters.formatAmount(successState.totalToPay, sym, dec)}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val json = com.example.data.VyaparDataTools.exportBackupJson(
                            successState.allCompanies, successState.parties, successState.items, successState.transactions, successState.fixedAssets, successState.settings
                        )
                        sharePlainText(context, "FY Closing Archive - ${successState.effectiveBusinessName}", json)
                        showCloseFyDialog = false
                    }
                ) { Text("Export Year-End Archive") }
            },
            dismissButton = { TextButton(onClick = { showCloseFyDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun VyaparDrawerRow(
    icon: ImageVector,
    label: String,
    subtitle: String? = null,
    selected: Boolean,
    showNewBadge: Boolean = false,
    showRedDot: Boolean = false,
    expanded: Boolean? = null,
    iconTint: Color? = null,
    leadingBadge: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .background(
                if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .heightIn(min = 50.dp)
            .padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
    ) {
        if (leadingBadge != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(24.dp)
            ) {
                leadingBadge()
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint ?: if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (showRedDot) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(PayRed)
                    )
                }
                if (showNewBadge) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        color = PayRed,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "NEW",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingAction != null) {
            trailingAction()
        } else if (expanded != null) {
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse $label" else "Expand $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun VyaparDrawerSubItem(
    label: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(start = 58.dp, end = 16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ClassicVyaparBottomBar(
    strings: AppStrings,
    isSkyTheme: Boolean = false,
    hasAppTheme: Boolean = false,
    onTakePaymentClick: () -> Unit,
    onPlusClick: () -> Unit,
    onAddSaleClick: () -> Unit
) {
    val actionBlue = Color(0xFF0077D4)
    val saleRed = Color(0xFFE01E37)
    val plusBg = when {
        hasAppTheme -> MaterialTheme.colorScheme.primary
        isSkyTheme -> Color.White
        else -> Color(0xFFF0F7FF)
    }
    val plusBorder = if (hasAppTheme) MaterialTheme.colorScheme.primary else actionBlue
    val plusTint = if (hasAppTheme) MaterialTheme.colorScheme.onPrimary else actionBlue
    Surface(
        color = if (isSkyTheme) Color.Transparent else MaterialTheme.colorScheme.surface,
        shadowElevation = if (isSkyTheme) 0.dp else 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Button(
                onClick = onTakePaymentClick,
                shape = RoundedCornerShape(50),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = actionBlue,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("bottom_take_payment_button")
            ) {
                Text(
                    text = if (strings.isUrdu) "پیمنٹ لیں" else "Take Payment",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(plusBg)
                    .border(1.8.dp, plusBorder, CircleShape)
                    .clickable(onClick = onPlusClick)
                    .testTag("bottom_plus_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "New Entry",
                    tint = plusTint,
                    modifier = Modifier.size(28.dp)
                )
            }

            Button(
                onClick = onAddSaleClick,
                shape = RoundedCornerShape(50),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = saleRed,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("bottom_add_sale_button")
            ) {
                Text(
                    text = if (strings.isUrdu) "سیل شامل کریں" else "Add Sale",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun VyaparBottomActionBar(
    strings: AppStrings,
    onSaleClick: () -> Unit,
    onPayInClick: () -> Unit,
    onPlusClick: () -> Unit,
    onPurchaseClick: () -> Unit,
    onPayOutClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomSlotButton(Icons.Rounded.PointOfSale, strings.sale, onSaleClick, Modifier.weight(1f))
            BottomSlotButton(Icons.Rounded.ArrowDownward, strings.payIn, onPayInClick, Modifier.weight(1f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onPlusClick)
                    .testTag("bottom_plus_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "New Entry",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            BottomSlotButton(Icons.Rounded.ShoppingBag, strings.purchase, onPurchaseClick, Modifier.weight(1f))
            BottomSlotButton(Icons.Rounded.ArrowUpward, strings.payOut, onPayOutClick, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BottomSlotButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
@Composable
private fun ClassicVyaparHomeScreen(
    state: VyaparUiState.Success,
    isSaving: Boolean,
    onQuickTransaction: (TransactionType) -> Unit,
    onSelectParty: (VyaparParty) -> Unit,
    onSaveParty: Any,
    onSaveItem: Any,
    onAdjustStock: Any,
    onDeleteItem: Any,
    onViewTransaction: (VyaparTransaction) -> Unit,
    onDeleteTransaction: (VyaparTransaction) -> Unit
) {
    HomeDashboardScreen(
        state = state,
        onQuickTransaction = onQuickTransaction,
        onNavigate = {},
        onEditBusinessName = {},
        onViewTransaction = onViewTransaction,
        onDeleteTransaction = onDeleteTransaction
    )
}

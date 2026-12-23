package com.example.ui

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val TxBarBlue = Color(0xFF1565C0)
private val TxPdfRed = Color(0xFFD32F2F)
private val TxXlsGreen = Color(0xFF16A34A)
private val TxEmptySkyBg = Color(0xFFEBF5FF)
private val TxChipBorder = Color(0xFFCBD5E1)
private val TxTabRed = Color(0xFFD32F2F)

private fun formatDateRangeUpper(filter: OrderDateFilter): String {
    val range = computeDateRange(filter)
    return range.displayText.replace(" to ", " TO ")
}

private fun formatMonthLabelTitleCase(filter: OrderDateFilter): String = when (filter) {
    OrderDateFilter.THIS_MONTH -> "This Month"
    OrderDateFilter.TODAY -> "Today"
    OrderDateFilter.THIS_YEAR -> "This Year"
    OrderDateFilter.ALL_TIME -> "All Time"
}

@Composable
private fun TxReportBlueDateRow(
    selectedFilter: OrderDateFilter,
    showCalendarIcon: Boolean,
    uppercaseTo: Boolean = true,
    lowercaseMonth: Boolean = false,
    onSelectFilter: (OrderDateFilter) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val dateText = if (uppercaseTo) formatDateRangeUpper(selectedFilter) else computeDateRange(selectedFilter).displayText
    val labelText = if (lowercaseMonth) selectedFilter.label else formatMonthLabelTitleCase(selectedFilter)

    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { expanded = true }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111827)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Select period",
                            tint = TxBarBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        OrderDateFilter.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(formatMonthLabelTitleCase(option)) },
                                onClick = {
                                    expanded = false
                                    onSelectFilter(option)
                                }
                            )
                        }
                    }
                }
                if (showCalendarIcon) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Date range",
                        tint = TxBarBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1F2937),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
        }
    }
}

@Composable
private fun FiltersAppliedSection(
    chips: List<String>,
    onFiltersClick: () -> Unit
) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filters Applied:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF374151)
                )
                Surface(
                    color = Color(0xFFEFF6FF),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onFiltersClick)
                        .testTag("report_filters_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = "Filters",
                            tint = TxBarBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Filters",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TxBarBlue
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chips.forEach { label ->
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.9.dp, TxChipBorder)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
    HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
}

@Composable
private fun NoDataAvailablePane(
    showSubtitle: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(TxEmptySkyBg)
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PapersIllustration(modifier = Modifier.size(116.dp))
            Text(
                text = "No Data Available",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937),
                textAlign = TextAlign.Center
            )
            if (showSubtitle) {
                Text(
                    text = "No data is available for this report. Please try again after making relevant changes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun PapersIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Back tilted paper
        drawRoundRect(
            color = Color(0xFFDBEAFE),
            topLeft = Offset(w * 0.18f, h * 0.12f),
            size = Size(w * 0.54f, h * 0.70f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF93C5FD),
            topLeft = Offset(w * 0.18f, h * 0.12f),
            size = Size(w * 0.54f, h * 0.70f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Front white paper
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.28f, h * 0.20f),
            size = Size(w * 0.54f, h * 0.68f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF60A5FA),
            topLeft = Offset(w * 0.28f, h * 0.20f),
            size = Size(w * 0.54f, h * 0.68f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        // Lines on front paper
        val lineColor = Color(0xFF93C5FD)
        val startX = w * 0.36f
        val endX = w * 0.74f
        drawLine(lineColor, Offset(startX, h * 0.34f), Offset(endX, h * 0.34f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        drawLine(lineColor, Offset(startX, h * 0.45f), Offset(endX - w * 0.08f, h * 0.45f), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(lineColor, Offset(startX, h * 0.56f), Offset(endX, h * 0.56f), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(lineColor, Offset(startX, h * 0.67f), Offset(endX - w * 0.14f, h * 0.67f), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
    }
}

// 1. Sale Report
@Composable
fun SaleReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    SalePurchaseReportDialogImpl(
        title = "Sale Report",
        defaultTypeChip = "Sale & Cr. Note",
        isSale = true,
        state = state,
        onDismiss = onDismiss
    )
}

// 2. Purchase Report
@Composable
fun PurchaseReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    SalePurchaseReportDialogImpl(
        title = "Purchase Report",
        defaultTypeChip = "Purchase & Dr. Note",
        isSale = false,
        state = state,
        onDismiss = onDismiss
    )
}

@Composable
private fun SalePurchaseReportDialogImpl(
    title: String,
    defaultTypeChip: String,
    isSale: Boolean,
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var selectedParty by remember { mutableStateOf("All Party") }
    var showFilterDialog by remember { mutableStateOf(false) }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    val matchingTx = remember(state.transactions, range, selectedParty, isSale) {
        state.transactions.filter { tx ->
            if (!tx.activeRecord()) return@filter false
            val t = tx.resolvedType()
            val typeOk = if (isSale) {
                t == TransactionType.SALE || t == TransactionType.SALE_RETURN
            } else {
                t == TransactionType.PURCHASE || t == TransactionType.PURCHASE_RETURN
            }
            val dateOk = tx.dateKey.isBlank() || (tx.dateKey >= range.startKey && tx.dateKey <= range.endKey)
            val partyOk = selectedParty == "All Party" || tx.partyName.equals(selectedParty, ignoreCase = true)
            typeOk && dateOk && partyOk
        }
    }
    val totalAmt = remember(matchingTx) { matchingTx.sumOf { it.totalAmount } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = title,
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = matchingTx.map {
                            "${it.invoiceNumber} | ${it.partyName} | ${VyaparFormatters.formatAmount(it.totalAmount, sym, dec)}"
                        }
                        shareReportPdf(context, title, formatDateRangeUpper(dateFilter), lines, "Total: ${VyaparFormatters.formatAmount(totalAmt, sym, dec)}")
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Invoice,Party,Date,Amount")
                        matchingTx.forEach { rows.add("\"${it.invoiceNumber}\",\"${it.partyName}\",\"${it.dateKey}\",${it.totalAmount}") }
                        rows.add("Total,,,$totalAmt")
                        shareReportSpreadsheet(context, title, rows)
                    }
                )
                TxReportBlueDateRow(
                    selectedFilter = dateFilter,
                    showCalendarIcon = false,
                    uppercaseTo = true,
                    onSelectFilter = { dateFilter = it }
                )
                FiltersAppliedSection(
                    chips = listOf("Txns Type - $defaultTypeChip", "Party - $selectedParty"),
                    onFiltersClick = { showFilterDialog = true }
                )
                if (matchingTx.isEmpty()) {
                    NoDataAvailablePane(
                        showSubtitle = isSale,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        items(matchingTx, key = { it.id.ifBlank { "${it.invoiceNumber}_${it.dateKey}" } }) { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.partyName.ifBlank { "Cash Party" }, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                                    Text("${tx.invoiceNumber} • ${VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                                }
                                Text(VyaparFormatters.formatAmount(tx.totalAmount, sym, dec), fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            }
                            HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                        }
                    }
                }
            }
        }
    }

    if (showFilterDialog) {
        val parties = remember(state.parties) { listOf("All Party") + state.parties.map { it.name }.distinct().sorted() }
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { Text("Filter $title") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Party", style = MaterialTheme.typography.labelLarge)
                    parties.take(12).forEach { partyName ->
                        FilterChip(
                            selected = selectedParty == partyName,
                            onClick = { selectedParty = partyName },
                            label = { Text(partyName) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFilterDialog = false }) { Text("Apply") } }
        )
    }
}

// 3. Day Book (single date selector, NO This Month, NO Filters)
@Composable
fun DayBookReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    val keyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val dispFmt = remember { SimpleDateFormat("dd/MM/yyyy", Locale.US) }

    var selectedDateKey by remember { mutableStateOf(VyaparFormatters.todayDateKey()) }
    val displayDate = remember(selectedDateKey) {
        try {
            val d = keyFmt.parse(selectedDateKey)
            if (d != null) dispFmt.format(d) else selectedDateKey
        } catch (_: Exception) {
            selectedDateKey
        }
    }

    val dayTx = remember(state.transactions, selectedDateKey) {
        state.transactions.filter { it.activeRecord() && it.dateKey == selectedDateKey }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Day Book",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = dayTx.map { "${it.resolvedType().shortLabel} | ${it.partyName} | ${VyaparFormatters.formatAmount(it.totalAmount, sym, dec)}" }
                        shareReportPdf(context, "Day Book", "Date: $displayDate", lines, "Entries: ${dayTx.size}")
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Type,Party,Invoice,Amount")
                        dayTx.forEach { rows.add("${it.resolvedType().shortLabel},\"${it.partyName}\",\"${it.invoiceNumber}\",${it.totalAmount}") }
                        shareReportSpreadsheet(context, "Day Book", rows)
                    }
                )
                // Single date picker row
                Surface(
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val cal = Calendar.getInstance()
                            try {
                                keyFmt.parse(selectedDateKey)?.let { cal.time = it }
                            } catch (_: Exception) {}
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val c = Calendar.getInstance().apply { set(y, m, d) }
                                    selectedDateKey = keyFmt.format(c.time)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Select Date", tint = TxBarBlue, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Select Date: $displayDate",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111827)
                            )
                        }
                        HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                    }
                }

                if (dayTx.isEmpty()) {
                    NoDataAvailablePane(showSubtitle = false, modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        items(dayTx, key = { it.id.ifBlank { "${it.invoiceNumber}_${it.txTime}" } }) { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.partyName.ifBlank { tx.resolvedType().shortLabel }, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                                    Text("${tx.resolvedType().shortLabel} • ${tx.invoiceNumber}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                                }
                                Text(VyaparFormatters.formatAmount(tx.totalAmount, sym, dec), fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            }
                            HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                        }
                    }
                }
            }
        }
    }
}

// 4. All Transactions (pure blank white empty space, NO No Data Available image)
@Composable
fun AllTransactionsReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var selectedType by remember { mutableStateOf<TransactionType?>(null) }
    var typeMenuOpen by remember { mutableStateOf(false) }
    var selectedParty by remember { mutableStateOf("All parties") }
    var partyMenuOpen by remember { mutableStateOf(false) }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    val partyOptions = remember(state.parties) { listOf("All parties") + state.parties.map { it.name }.distinct().sorted() }
    val matching = remember(state.transactions, range, selectedType, selectedParty) {
        state.transactions.filter { tx ->
            if (!tx.activeRecord()) return@filter false
            val dateOk = tx.dateKey.isBlank() || (tx.dateKey >= range.startKey && tx.dateKey <= range.endKey)
            val typeOk = selectedType == null || tx.resolvedType() == selectedType
            val partyOk = selectedParty == "All parties" || tx.partyName.equals(selectedParty, ignoreCase = true)
            dateOk && typeOk && partyOk
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "All Transactions",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = matching.map { "${it.resolvedType().shortLabel} | ${it.partyName} | ${VyaparFormatters.formatAmount(it.totalAmount, sym, dec)}" }
                        shareReportPdf(context, "All Transactions", range.displayText, lines, "Count: ${matching.size}")
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Type,Party,Date,Amount")
                        matching.forEach { rows.add("${it.resolvedType().shortLabel},\"${it.partyName}\",\"${it.dateKey}\",${it.totalAmount}") }
                        shareReportSpreadsheet(context, "All Transactions", rows)
                    }
                )
                // Line 1: This month, arrow, blue calendar icon, 01/12/2026 to 31/12/2026
                TxReportBlueDateRow(
                    selectedFilter = dateFilter,
                    showCalendarIcon = true,
                    uppercaseTo = false,
                    lowercaseMonth = true,
                    onSelectFilter = { dateFilter = it }
                )
                // Line 2: All Transactions + small down arrow
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { typeMenuOpen = true }.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedType?.label ?: "All Transactions", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select Type", tint = Color(0xFF374151))
                    }
                    DropdownMenu(expanded = typeMenuOpen, onDismissRequest = { typeMenuOpen = false }) {
                        DropdownMenuItem(text = { Text("All Transactions") }, onClick = { selectedType = null; typeMenuOpen = false })
                        listOf(TransactionType.SALE, TransactionType.PURCHASE, TransactionType.PAYMENT_IN, TransactionType.PAYMENT_OUT, TransactionType.EXPENSE).forEach { t ->
                            DropdownMenuItem(text = { Text(t.label) }, onClick = { selectedType = t; typeMenuOpen = false })
                        }
                    }
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                // Line 3: Party Name All parties, right down arrow
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { partyMenuOpen = true }.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Party Name   $selectedParty", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF111827))
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select Party", tint = Color(0xFF374151))
                    }
                    DropdownMenu(expanded = partyMenuOpen, onDismissRequest = { partyMenuOpen = false }) {
                        partyOptions.forEach { p ->
                            DropdownMenuItem(text = { Text(p) }, onClick = { selectedParty = p; partyMenuOpen = false })
                        }
                    }
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)

                // Pure blank white space when empty (NO No Data Available image)
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
                    if (matching.isNotEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(matching, key = { it.id.ifBlank { "${it.invoiceNumber}_${it.dateKey}" } }) { tx ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.partyName.ifBlank { tx.resolvedType().shortLabel }, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                                        Text("${tx.resolvedType().shortLabel} • ${VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                                    }
                                    Text(VyaparFormatters.formatAmount(tx.totalAmount, sym, dec), fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. Bill Wise Profit (NO Filters)
@Composable
fun BillWiseProfitReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    val range = remember(dateFilter) { computeDateRange(dateFilter) }

    val bills = remember(state.transactions, range) {
        state.transactions.filter { tx ->
            tx.activeRecord() &&
                tx.resolvedType() == TransactionType.SALE &&
                (tx.dateKey.isBlank() || (tx.dateKey >= range.startKey && tx.dateKey <= range.endKey))
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Bill Wise Profit",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = bills.map { tx ->
                            val cost = tx.lineItems.sumOf { it.purchaseCost * it.qty }
                            val profit = tx.totalAmount - cost
                            "${tx.invoiceNumber} | ${tx.partyName} | Profit: ${VyaparFormatters.formatAmount(profit, sym, dec)}"
                        }
                        shareReportPdf(context, "Bill Wise Profit", formatDateRangeUpper(dateFilter), lines, "Bills: ${bills.size}")
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Invoice,Party,Sale,Profit")
                        bills.forEach { tx ->
                            val cost = tx.lineItems.sumOf { it.purchaseCost * it.qty }
                            rows.add("\"${tx.invoiceNumber}\",\"${tx.partyName}\",${tx.totalAmount},${tx.totalAmount - cost}")
                        }
                        shareReportSpreadsheet(context, "Bill Wise Profit", rows)
                    }
                )
                TxReportBlueDateRow(
                    selectedFilter = dateFilter,
                    showCalendarIcon = true,
                    uppercaseTo = true,
                    onSelectFilter = { dateFilter = it }
                )
                if (bills.isEmpty()) {
                    NoDataAvailablePane(showSubtitle = false, modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        items(bills, key = { it.id.ifBlank { it.invoiceNumber } }) { tx ->
                            val cost = tx.lineItems.sumOf { it.purchaseCost * it.qty }
                            val profit = tx.totalAmount - cost
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${tx.invoiceNumber} • ${tx.partyName}", fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                                    Text("Sale: ${VyaparFormatters.formatAmount(tx.totalAmount, sym, dec)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                                }
                                Text(
                                    VyaparFormatters.formatAmount(profit, sym, dec),
                                    fontWeight = FontWeight.Bold,
                                    color = if (profit >= 0) TxXlsGreen else TxPdfRed
                                )
                            }
                            HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                        }
                    }
                }
            }
        }
    }
}

// 6. Profit & Loss Report
@Composable
fun ProfitAndLossReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    val range = remember(dateFilter) { computeDateRange(dateFilter) }

    val inRange = remember(state.transactions, range) {
        state.transactions.filter { tx ->
            tx.activeRecord() && (tx.dateKey.isBlank() || (tx.dateKey >= range.startKey && tx.dateKey <= range.endKey))
        }
    }
    val saleAmt = inRange.filter { it.resolvedType() == TransactionType.SALE }.sumOf { it.totalAmount }
    val saleFaAmt = 0.0
    val crNoteAmt = inRange.filter { it.resolvedType() == TransactionType.SALE_RETURN }.sumOf { it.totalAmount }
    val purchaseAmt = inRange.filter { it.resolvedType() == TransactionType.PURCHASE }.sumOf { it.totalAmount }
    val purchaseFaAmt = 0.0
    val drNoteAmt = inRange.filter { it.resolvedType() == TransactionType.PURCHASE_RETURN }.sumOf { it.totalAmount }
    val payOutDiscount = inRange.filter { it.resolvedType() == TransactionType.PAYMENT_OUT }.sumOf { it.discountAmount }
    val openingStock = 0.0
    val closingStock = state.totalStockValue
    val openingFaStock = 0.0
    val closingFaStock = state.totalFixedAssetValue
    val otherDirectExpense = inRange.filter { it.resolvedType() == TransactionType.EXPENSE }.sumOf { it.totalAmount }
    val payInDiscount = inRange.filter { it.resolvedType() == TransactionType.PAYMENT_IN }.sumOf { it.discountAmount }
    val taxPayable = (inRange.filter { it.resolvedType() == TransactionType.SALE }.sumOf { it.taxAmount } -
        inRange.filter { it.resolvedType() == TransactionType.PURCHASE }.sumOf { it.taxAmount }).coerceAtLeast(0.0)

    val grossProfit = (saleAmt + saleFaAmt - crNoteAmt) - (purchaseAmt + purchaseFaAmt - drNoteAmt) + payOutDiscount + (closingStock - openingStock)
    val netProfit = grossProfit - otherDirectExpense - payInDiscount - taxPayable

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = TxEmptySkyBg, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Profit And Loss Report",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = listOf(
                            "Sale (+): ${VyaparFormatters.formatAmount(saleAmt, sym, dec)}",
                            "Purchase (-): ${VyaparFormatters.formatAmount(purchaseAmt, sym, dec)}",
                            "Other Direct Expense: ${VyaparFormatters.formatAmount(otherDirectExpense, sym, dec)}",
                            "Gross Profit: ${VyaparFormatters.formatAmount(grossProfit, sym, dec)}",
                            "Net Profit: ${VyaparFormatters.formatAmount(netProfit, sym, dec)}"
                        )
                        shareReportPdf(context, "Profit And Loss Report", formatDateRangeUpper(dateFilter), lines, "Net Profit: ${VyaparFormatters.formatAmount(netProfit, sym, dec)}")
                    },
                    onXlsClick = {
                        val rows = listOf(
                            "Particulars,Amount",
                            "Sale (+),$saleAmt",
                            "Sale FA (+),$saleFaAmt",
                            "Cr. Note/Sale Return (-),$crNoteAmt",
                            "Purchase (-),$purchaseAmt",
                            "Purchase FA (-),$purchaseFaAmt",
                            "Dr. Note/Purchase Return (+),$drNoteAmt",
                            "Payment Out Discount (+),$payOutDiscount",
                            "Opening Stock (-),$openingStock",
                            "Closing Stock (+),$closingStock",
                            "Opening FA Stock (-),$openingFaStock",
                            "Closing FA Stock (+),$closingFaStock",
                            "Other Direct Expense,$otherDirectExpense",
                            "Payment In Discount,$payInDiscount",
                            "Tax Payable (-),$taxPayable",
                            "Gross Profit,$grossProfit",
                            "Net Profit,$netProfit"
                        )
                        shareReportSpreadsheet(context, "Profit And Loss Report", rows)
                    }
                )
                TxReportBlueDateRow(
                    selectedFilter = dateFilter,
                    showCalendarIcon = true,
                    uppercaseTo = true,
                    onSelectFilter = { dateFilter = it }
                )
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Two white summary cards: Gross Profit & Net Profit
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Gross Profit", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        VyaparFormatters.formatAmount(grossProfit, sym, dec),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111827)
                                    )
                                }
                            }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Net Profit", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        VyaparFormatters.formatAmount(netProfit, sym, dec),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111827)
                                    )
                                }
                            }
                        }
                    }

                    // Big white Particulars / Amount card
                    item {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Particulars", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                    Text("Amount", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                }
                                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                                StatementRow("Sale (+)", VyaparFormatters.formatAmount(saleAmt, sym, dec))
                                StatementRow("Sale FA (+)", VyaparFormatters.formatAmount(saleFaAmt, sym, dec))
                                StatementRow("Cr. Note/Sale Return (-)", VyaparFormatters.formatAmount(crNoteAmt, sym, dec))
                                StatementRow("Purchase (-)", VyaparFormatters.formatAmount(purchaseAmt, sym, dec))
                                StatementRow("Purchase FA (-)", VyaparFormatters.formatAmount(purchaseFaAmt, sym, dec))
                                StatementRow("Dr. Note/Purchase Return (+)", VyaparFormatters.formatAmount(drNoteAmt, sym, dec))
                                StatementRow("Payment Out Discount (+)", VyaparFormatters.formatAmount(payOutDiscount, sym, dec))
                                StatementSectionLabel("Stocks")
                                StatementRow("Opening Stock (-)", VyaparFormatters.formatAmount(openingStock, sym, dec))
                                StatementRow("Closing Stock (+)", VyaparFormatters.formatAmount(closingStock, sym, dec))
                                StatementRow("Opening FA Stock (-)", VyaparFormatters.formatAmount(openingFaStock, sym, dec))
                                StatementRow("Closing FA Stock (+)", VyaparFormatters.formatAmount(closingFaStock, sym, dec))
                                StatementSectionLabel("Direct Expenses (-)")
                                StatementRow("Other Direct Expense", VyaparFormatters.formatAmount(otherDirectExpense, sym, dec))
                                StatementRow("Payment In Discount", VyaparFormatters.formatAmount(payInDiscount, sym, dec))
                                StatementRow("Tax Payable (-)", VyaparFormatters.formatAmount(taxPayable, sym, dec), showDivider = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 7. Cashflow Report (search icon + red Pdf + green xls)
@Composable
fun CashflowReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showZeroTxns by remember { mutableStateOf(true) }
    var considerOpeningCash by remember { mutableStateOf(true) }
    var showFilterDialog by remember { mutableStateOf(false) }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    val matching = remember(state.transactions, range, searchQuery, showZeroTxns) {
        state.transactions.filter { tx ->
            if (!tx.activeRecord()) return@filter false
            val dateOk = tx.dateKey.isBlank() || (tx.dateKey >= range.startKey && tx.dateKey <= range.endKey)
            val zeroOk = showZeroTxns || tx.paidAmount > 0.005 || tx.totalAmount > 0.005
            val q = searchQuery.trim()
            val qOk = q.isEmpty() || tx.partyName.contains(q, ignoreCase = true) || tx.invoiceNumber.contains(q, ignoreCase = true)
            val cashTypes = tx.resolvedType() == TransactionType.PAYMENT_IN ||
                tx.resolvedType() == TransactionType.PAYMENT_OUT ||
                tx.resolvedType() == TransactionType.CASH_ADJUST ||
                tx.resolvedType() == TransactionType.EXPENSE
            dateOk && zeroOk && qOk && cashTypes
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Custom blue top bar with Search + red Pdf + green xls
                Surface(color = TxBarBlue, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 58.dp).padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text(
                            text = "Cashflow Report",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { searchOpen = !searchOpen }, modifier = Modifier.size(48.dp)) {
                            Icon(if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search, contentDescription = "Search", tint = Color.White)
                        }
                        Surface(
                            color = TxPdfRed,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                                val lines = matching.map { "${it.resolvedType().shortLabel} | ${it.partyName} | ${VyaparFormatters.formatAmount(it.totalAmount, sym, dec)}" }
                                shareReportPdf(context, "Cashflow Report", formatDateRangeUpper(dateFilter), lines, "Entries: ${matching.size}")
                            }
                        ) {
                            Text("Pdf", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = TxXlsGreen,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                                val rows = mutableListOf("Type,Party,Date,Amount")
                                matching.forEach { rows.add("${it.resolvedType().shortLabel},\"${it.partyName}\",\"${it.dateKey}\",${it.totalAmount}") }
                                shareReportSpreadsheet(context, "Cashflow Report", rows)
                            }
                        ) {
                            Text("xls", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                }
                if (searchOpen) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search cashflow...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                TxReportBlueDateRow(
                    selectedFilter = dateFilter,
                    showCalendarIcon = true,
                    uppercaseTo = true,
                    onSelectFilter = { dateFilter = it }
                )
                FiltersAppliedSection(
                    chips = listOf(
                        "0 Value Txns - ${if (showZeroTxns) "Show" else "Hide"}",
                        "Opening/Closing Cash - ${if (considerOpeningCash) "Consider" else "Ignore"}"
                    ),
                    onFiltersClick = { showFilterDialog = true }
                )
                if (matching.isEmpty()) {
                    NoDataAvailablePane(showSubtitle = false, modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        items(matching, key = { it.id.ifBlank { "${it.invoiceNumber}_${it.dateKey}" } }) { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.partyName.ifBlank { tx.resolvedType().shortLabel }, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                                    Text("${tx.resolvedType().shortLabel} • ${VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                                }
                                Text(VyaparFormatters.formatAmount(tx.totalAmount, sym, dec), fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            }
                            HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                        }
                    }
                }
            }
        }
    }

    if (showFilterDialog) {
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = { Text("Cashflow Filters") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = showZeroTxns, onClick = { showZeroTxns = !showZeroTxns }, label = { Text("Show 0 Value Txns") }, modifier = Modifier.heightIn(min = 48.dp))
                    FilterChip(selected = considerOpeningCash, onClick = { considerOpeningCash = !considerOpeningCash }, label = { Text("Consider Opening/Closing Cash") }, modifier = Modifier.heightIn(min = 48.dp))
                }
            },
            confirmButton = { TextButton(onClick = { showFilterDialog = false }) { Text("Done") } }
        )
    }
}

// 8. Balance Sheet
@Composable
fun BalanceSheetReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Liabilities, 1 = Assets

    val totalAssets = (state.cashInHand.coerceAtLeast(0.0) +
        state.bankBalance.coerceAtLeast(0.0) +
        state.totalToReceive +
        state.totalStockValue +
        state.totalFixedAssetValue)
    val sundryCreditors = state.totalToPay
    val saleTax = state.transactions.filter { it.activeRecord() && it.resolvedType() == TransactionType.SALE }.sumOf { it.taxAmount }
    val purTax = state.transactions.filter { it.activeRecord() && it.resolvedType() == TransactionType.PURCHASE }.sumOf { it.taxAmount }
    val outwardDutiesTaxes = (saleTax - purTax).coerceAtLeast(0.0)
    val otherCurrentLiabilities = 0.0
    val currentLiabilities = sundryCreditors + outwardDutiesTaxes + otherCurrentLiabilities
    val loanAccounts = 0.0
    val longTermLiabilities = loanAccounts
    val reservesSurplus = 0.0
    val ownersEquity = (totalAssets - currentLiabilities - longTermLiabilities - reservesSurplus).coerceAtLeast(0.0)
    val equityCapital = ownersEquity + reservesSurplus
    val totalLiabilities = equityCapital + longTermLiabilities + currentLiabilities

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = TxEmptySkyBg, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Balance Sheet",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = listOf(
                            "Owner's Equity: ${VyaparFormatters.formatAmount(ownersEquity, sym, dec)}",
                            "Equity/Capital: ${VyaparFormatters.formatAmount(equityCapital, sym, dec)}",
                            "Long Term Liabilities: ${VyaparFormatters.formatAmount(longTermLiabilities, sym, dec)}",
                            "Sundry Creditors: ${VyaparFormatters.formatAmount(sundryCreditors, sym, dec)}",
                            "Outward Duties & Taxes: ${VyaparFormatters.formatAmount(outwardDutiesTaxes, sym, dec)}",
                            "Current Liabilities: ${VyaparFormatters.formatAmount(currentLiabilities, sym, dec)}"
                        )
                        shareReportPdf(context, "Balance Sheet", formatDateRangeUpper(dateFilter), lines, "Total Liabilities: ${VyaparFormatters.formatAmount(totalLiabilities, sym, dec)}")
                    },
                    onXlsClick = {
                        val rows = listOf(
                            "Particulars,Amount",
                            "Owner's Equity,$ownersEquity",
                            "Reserves & Surplus,$reservesSurplus",
                            "Equity/Capital,$equityCapital",
                            "Loan Accounts,$loanAccounts",
                            "Long Term Liabilities,$longTermLiabilities",
                            "Sundry Creditors,$sundryCreditors",
                            "Outward Duties & Taxes,$outwardDutiesTaxes",
                            "Other Current Liabilities,$otherCurrentLiabilities",
                            "Current Liabilities,$currentLiabilities",
                            "Total Liabilities,$totalLiabilities"
                        )
                        shareReportSpreadsheet(context, "Balance Sheet", rows)
                    }
                )
                TxReportBlueDateRow(
                    selectedFilter = dateFilter,
                    showCalendarIcon = true,
                    uppercaseTo = true,
                    onSelectFilter = { dateFilter = it }
                )

                // Tabs: Liabilities (selected with red underline) | Assets
                Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 0 }
                        ) {
                            Text(
                                text = "Liabilities",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 0) TxTabRed else Color(0xFF4B5563),
                                modifier = Modifier.padding(vertical = 13.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (selectedTab == 0) TxTabRed else Color.Transparent)
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 1 }
                        ) {
                            Text(
                                text = "Assets",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 1) TxTabRed else Color(0xFF4B5563),
                                modifier = Modifier.padding(vertical = 13.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (selectedTab == 1) TxTabRed else Color.Transparent)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedTab == 0) {
                        // Box 1: Total Liabilities
                        item {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Total Liabilities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                                        Text(VyaparFormatters.formatAmount(totalLiabilities, sym, dec), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Equity/Capital + Long Term Liabilities + Current Liabilities + Other Liabilities",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF6B7280)
                                    )
                                }
                            }
                        }
                        // Box 2: Equity/Capital
                        item {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Particulars", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                        Text("Amount", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                    }
                                    HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                                    StatementRow("Owner's Equity", VyaparFormatters.formatAmount(ownersEquity, sym, dec))
                                    StatementRow("Reserves & Surplus", VyaparFormatters.formatAmount(reservesSurplus, sym, dec))
                                    StatementRow("Equity/Capital", VyaparFormatters.formatAmount(equityCapital, sym, dec), bold = true, showDivider = false)
                                }
                            }
                        }
                        // Box 3: Long Term Liabilities
                        item {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    StatementRow("Loan Accounts", VyaparFormatters.formatAmount(loanAccounts, sym, dec))
                                    StatementRow("Long Term Liabilities", VyaparFormatters.formatAmount(longTermLiabilities, sym, dec), bold = true, showDivider = false)
                                }
                            }
                        }
                        // Box 4: Current Liabilities
                        item {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    StatementRow("Sundry Creditors", VyaparFormatters.formatAmount(sundryCreditors, sym, dec))
                                    StatementRow("Outward Duties & Taxes", VyaparFormatters.formatAmount(outwardDutiesTaxes, sym, dec))
                                    StatementRow("Other Current Liabilities", VyaparFormatters.formatAmount(otherCurrentLiabilities, sym, dec))
                                    StatementRow("Current Liabilities", VyaparFormatters.formatAmount(currentLiabilities, sym, dec), bold = true, showDivider = false)
                                }
                            }
                        }
                    } else {
                        item {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Assets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                                    Text(VyaparFormatters.formatAmount(totalAssets, sym, dec), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                                }
                            }
                        }
                        item {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    StatementRow("Cash in Hand", VyaparFormatters.formatAmount(state.cashInHand.coerceAtLeast(0.0), sym, dec))
                                    StatementRow("Bank Balance", VyaparFormatters.formatAmount(state.bankBalance.coerceAtLeast(0.0), sym, dec))
                                    StatementRow("Sundry Debtors", VyaparFormatters.formatAmount(state.totalToReceive, sym, dec))
                                    StatementRow("Stock Value", VyaparFormatters.formatAmount(state.totalStockValue, sym, dec))
                                    StatementRow("Fixed Assets", VyaparFormatters.formatAmount(state.totalFixedAssetValue, sym, dec), showDivider = false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatementSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = TxBarBlue,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0F7FF))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
    HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
}

@Composable
private fun StatementRow(
    label: String,
    amount: String,
    bold: Boolean = false,
    showDivider: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = Color(0xFF111827),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = Color(0xFF111827)
        )
    }
    if (showDivider) {
        HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
    }
}

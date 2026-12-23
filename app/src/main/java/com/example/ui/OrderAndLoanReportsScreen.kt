package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
import androidx.core.content.FileProvider
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val ReportBarBlue = Color(0xFF1565C0)
private val ReportPdfRed = Color(0xFFD32F2F)
private val ReportXlsGreen = Color(0xFF16A34A)
private val ReportBorderLightBlue = Color(0xFFBBDEFB)
internal val ReportDividerGray = Color(0xFFE5E7EB)

internal enum class OrderDateFilter(val label: String) {
    THIS_MONTH("This month"),
    TODAY("Today"),
    THIS_YEAR("This year"),
    ALL_TIME("All time")
}

private enum class OrderTypeFilter(val label: String) {
    SALE_ORDERS("Sale Orders"),
    PURCHASE_ORDERS("Purchase Orders"),
    ALL_ORDERS("All Orders")
}

private enum class OrderStatusFilter(val label: String) {
    OPEN_ORDERS("Open orders"),
    CLOSED_ORDERS("Closed orders"),
    ALL_ORDERS("All orders")
}

internal data class OrderDateRange(
    val startKey: String,
    val endKey: String,
    val displayText: String
)

internal fun computeDateRange(filter: OrderDateFilter): OrderDateRange {
    val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dispFmt = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    val cal = Calendar.getInstance()

    return when (filter) {
        OrderDateFilter.THIS_MONTH -> {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val start = cal.time
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
            val end = cal.time
            OrderDateRange(
                startKey = keyFmt.format(start),
                endKey = keyFmt.format(end),
                displayText = "${dispFmt.format(start)} to ${dispFmt.format(end)}"
            )
        }
        OrderDateFilter.TODAY -> {
            val today = cal.time
            OrderDateRange(
                startKey = keyFmt.format(today),
                endKey = keyFmt.format(today),
                displayText = "${dispFmt.format(today)} to ${dispFmt.format(today)}"
            )
        }
        OrderDateFilter.THIS_YEAR -> {
            cal.set(Calendar.MONTH, Calendar.JANUARY)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val start = cal.time
            cal.set(Calendar.MONTH, Calendar.DECEMBER)
            cal.set(Calendar.DAY_OF_MONTH, 31)
            val end = cal.time
            OrderDateRange(
                startKey = keyFmt.format(start),
                endKey = keyFmt.format(end),
                displayText = "${dispFmt.format(start)} to ${dispFmt.format(end)}"
            )
        }
        OrderDateFilter.ALL_TIME -> OrderDateRange(
            startKey = "0000-01-01",
            endKey = "9999-12-31",
            displayText = "All dates"
        )
    }
}

internal fun shareReportPdf(
    context: Context,
    title: String,
    subtitle: String,
    lines: List<String>,
    footerText: String
) {
    try {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val file = File(dir, "${title.lowercase(Locale.US).replace(" ", "_")}.pdf")
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = AndroidColor.parseColor("#1565C0")
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = AndroidColor.parseColor("#374151")
            textSize = 12f
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = AndroidColor.BLACK
            textSize = 11f
            isAntiAlias = true
        }
        val footerPaint = Paint().apply {
            color = AndroidColor.BLACK
            textSize = 13f
            isFakeBoldText = true
            isAntiAlias = true
        }

        var y = 48f
        canvas.drawText(title, 36f, y, titlePaint)
        y += 22f
        canvas.drawText(subtitle, 36f, y, subPaint)
        y += 28f
        lines.take(36).forEach { line ->
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 18f
        }
        y = (y + 18f).coerceAtMost(800f)
        canvas.drawText(footerText, 36f, y, footerPaint)

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share $title PDF"))
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to export PDF", Toast.LENGTH_SHORT).show()
    }
}

internal fun shareReportSpreadsheet(
    context: Context,
    title: String,
    csvRows: List<String>
) {
    try {
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val file = File(dir, "${title.lowercase(Locale.US).replace(" ", "_")}.csv")
        file.writeText(csvRows.joinToString("\n"))

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share $title Excel/CSV"))
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to export spreadsheet", Toast.LENGTH_SHORT).show()
    }
}

private fun formatOrderQtyOneDecimal(value: Double): String =
    DecimalFormat("0.0").format(value)

@Composable
fun OrderTransactionReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var orderTypeFilter by remember { mutableStateOf(OrderTypeFilter.SALE_ORDERS) }
    var selectedParty by remember { mutableStateOf("All parties") }
    var statusFilter by remember { mutableStateOf(OrderStatusFilter.OPEN_ORDERS) }

    val dateRange = remember(dateFilter) { computeDateRange(dateFilter) }
    val partyOptions = remember(state.parties) {
        listOf("All parties") + state.parties.map { it.name }.distinct().sorted()
    }

    val filteredOrders = remember(state.transactions, dateRange, orderTypeFilter, selectedParty, statusFilter) {
        state.transactions.filter { tx ->
            if (!tx.activeRecord()) return@filter false
            val typeMatch = when (orderTypeFilter) {
                OrderTypeFilter.SALE_ORDERS -> tx.resolvedType() == TransactionType.SALE_ORDER
                OrderTypeFilter.PURCHASE_ORDERS -> tx.resolvedType() == TransactionType.PURCHASE_ORDER
                OrderTypeFilter.ALL_ORDERS -> tx.resolvedType() == TransactionType.SALE_ORDER ||
                    tx.resolvedType() == TransactionType.PURCHASE_ORDER
            }
            val dateMatch = tx.dateKey.isBlank() ||
                (tx.dateKey >= dateRange.startKey && tx.dateKey <= dateRange.endKey)
            val partyMatch = selectedParty == "All parties" ||
                tx.partyName.equals(selectedParty, ignoreCase = true)
            val isOpen = tx.balanceAmount > 0.01 || tx.paidAmount < tx.totalAmount - 0.01
            val statusMatch = when (statusFilter) {
                OrderStatusFilter.OPEN_ORDERS -> isOpen
                OrderStatusFilter.CLOSED_ORDERS -> !isOpen
                OrderStatusFilter.ALL_ORDERS -> true
            }
            typeMatch && dateMatch && partyMatch && statusMatch
        }
    }

    val totalAmount = remember(filteredOrders) { filteredOrders.sumOf { it.totalAmount } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Order Transaction Report",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = filteredOrders.map { tx ->
                            "${tx.invoiceNumber.ifBlank { "ORD" }} | ${tx.partyName} | ${VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat)} | ${VyaparFormatters.formatAmount(tx.totalAmount, sym, dec)}"
                        }
                        shareReportPdf(
                            context = context,
                            title = "Order Transaction Report",
                            subtitle = "${dateRange.displayText} • ${orderTypeFilter.label} • $selectedParty • ${statusFilter.label}",
                            lines = lines,
                            footerText = "Total${VyaparFormatters.formatAmount(totalAmount, sym, dec)}"
                        )
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Order No,Party Name,Date,Status,Amount")
                        filteredOrders.forEach { tx ->
                            val st = if (tx.balanceAmount > 0.01 || tx.paidAmount < tx.totalAmount - 0.01) "Open" else "Closed"
                            rows.add("\"${tx.invoiceNumber}\",\"${tx.partyName}\",\"${tx.dateKey}\",$st,${tx.totalAmount}")
                        }
                        rows.add("Total,,,,$totalAmount")
                        shareReportSpreadsheet(context, "Order Transaction Report", rows)
                    }
                )

                ReportDateFilterBar(
                    selectedFilter = dateFilter,
                    dateRangeText = dateRange.displayText,
                    onSelectFilter = { dateFilter = it }
                )

                OrderTypeDropdownRow(
                    selectedType = orderTypeFilter,
                    onSelectType = { orderTypeFilter = it }
                )

                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)

                PartyAndStatusFilterRow(
                    selectedParty = selectedParty,
                    partyOptions = partyOptions,
                    onSelectParty = { selectedParty = it },
                    selectedStatus = statusFilter,
                    onSelectStatus = { statusFilter = it }
                )

                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)

                // Section Label: Transactions
                Text(
                    text = "Transactions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)

                // Middle Area: pure empty white space when there are no orders
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    if (filteredOrders.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(filteredOrders, key = { it.id.ifBlank { "${it.invoiceNumber}_${it.dateKey}" } }) { tx ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.partyName.ifBlank { "Cash Party" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF111827),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${tx.invoiceNumber.ifBlank { "ORD" }} • ${VyaparFormatters.formatReadableDate(tx.dateKey, state.settings.dateFormat)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Text(
                                        text = VyaparFormatters.formatAmount(tx.totalAmount, sym, dec),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF111827)
                                    )
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }

                // Bottom Footer: right-aligned TotalRs 0.00
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Surface(
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = "Total${VyaparFormatters.formatAmount(totalAmount, sym, dec)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            modifier = Modifier.testTag("order_tx_total_text")
                        )
                    }
                }
            }
        }
    }
}

private data class OrderItemSummaryRow(
    val itemName: String,
    val qty: Double,
    val amount: Double
)

@Composable
fun OrderItemReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var orderTypeFilter by remember { mutableStateOf(OrderTypeFilter.SALE_ORDERS) }
    var selectedParty by remember { mutableStateOf("All parties") }
    var statusFilter by remember { mutableStateOf(OrderStatusFilter.OPEN_ORDERS) }

    val dateRange = remember(dateFilter) { computeDateRange(dateFilter) }
    val partyOptions = remember(state.parties) {
        listOf("All parties") + state.parties.map { it.name }.distinct().sorted()
    }

    val itemRows = remember(state.transactions, dateRange, orderTypeFilter, selectedParty, statusFilter) {
        val grouped = linkedMapOf<String, Pair<Double, Double>>()
        state.transactions.forEach { tx ->
            if (!tx.activeRecord()) return@forEach
            val typeMatch = when (orderTypeFilter) {
                OrderTypeFilter.SALE_ORDERS -> tx.resolvedType() == TransactionType.SALE_ORDER
                OrderTypeFilter.PURCHASE_ORDERS -> tx.resolvedType() == TransactionType.PURCHASE_ORDER
                OrderTypeFilter.ALL_ORDERS -> tx.resolvedType() == TransactionType.SALE_ORDER ||
                    tx.resolvedType() == TransactionType.PURCHASE_ORDER
            }
            if (!typeMatch) return@forEach
            val dateMatch = tx.dateKey.isBlank() ||
                (tx.dateKey >= dateRange.startKey && tx.dateKey <= dateRange.endKey)
            if (!dateMatch) return@forEach
            val partyMatch = selectedParty == "All parties" ||
                tx.partyName.equals(selectedParty, ignoreCase = true)
            if (!partyMatch) return@forEach
            val isOpen = tx.balanceAmount > 0.01 || tx.paidAmount < tx.totalAmount - 0.01
            val statusMatch = when (statusFilter) {
                OrderStatusFilter.OPEN_ORDERS -> isOpen
                OrderStatusFilter.CLOSED_ORDERS -> !isOpen
                OrderStatusFilter.ALL_ORDERS -> true
            }
            if (!statusMatch) return@forEach

            tx.lineItems.forEach { line ->
                val name = line.itemName.ifBlank { "Item" }
                val prev = grouped[name] ?: (0.0 to 0.0)
                grouped[name] = (prev.first + line.qty) to (prev.second + line.lineTotal)
            }
        }
        grouped.entries.map { (name, pair) ->
            OrderItemSummaryRow(itemName = name, qty = pair.first, amount = pair.second)
        }
    }

    val totalQty = remember(itemRows) { itemRows.sumOf { it.qty } }
    val totalAmount = remember(itemRows) { itemRows.sumOf { it.amount } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Order Item Report",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = itemRows.map { row ->
                            "${row.itemName} | Qty: ${formatOrderQtyOneDecimal(row.qty)} | ${VyaparFormatters.formatAmount(row.amount, sym, dec)}"
                        }
                        shareReportPdf(
                            context = context,
                            title = "Order Item Report",
                            subtitle = "${dateRange.displayText} • ${orderTypeFilter.label} • $selectedParty • ${statusFilter.label}",
                            lines = lines,
                            footerText = "Total   ${formatOrderQtyOneDecimal(totalQty)}   ${VyaparFormatters.formatAmount(totalAmount, sym, dec)}"
                        )
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Item name,Qty,Amount")
                        itemRows.forEach { row ->
                            rows.add("\"${row.itemName}\",${formatOrderQtyOneDecimal(row.qty)},${row.amount}")
                        }
                        rows.add("Total,${formatOrderQtyOneDecimal(totalQty)},$totalAmount")
                        shareReportSpreadsheet(context, "Order Item Report", rows)
                    }
                )

                ReportDateFilterBar(
                    selectedFilter = dateFilter,
                    dateRangeText = dateRange.displayText,
                    onSelectFilter = { dateFilter = it }
                )

                OrderTypeDropdownRow(
                    selectedType = orderTypeFilter,
                    onSelectType = { orderTypeFilter = it }
                )

                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)

                PartyAndStatusFilterRow(
                    selectedParty = selectedParty,
                    partyOptions = partyOptions,
                    onSelectParty = { selectedParty = it },
                    selectedStatus = statusFilter,
                    onSelectStatus = { statusFilter = it }
                )

                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)

                // Three columns with underline: Item name | Qty | Amount
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Item name",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        modifier = Modifier.weight(1.4f)
                    )
                    Text(
                        text = "Qty",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(0.7f)
                    )
                    Text(
                        text = "Amount",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))

                // Middle Area: pure empty white space when there are no items
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    if (itemRows.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(itemRows, key = { it.itemName }) { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.itemName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF111827),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    Text(
                                        text = formatOrderQtyOneDecimal(row.qty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF374151),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.7f)
                                    )
                                    Text(
                                        text = VyaparFormatters.formatAmount(row.amount, sym, dec),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF111827),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }

                // Bottom Footer: Total | 0.0 | Rs 0.00
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Surface(
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            modifier = Modifier.weight(1.4f)
                        )
                        Text(
                            text = formatOrderQtyOneDecimal(totalQty),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.7f)
                        )
                        Text(
                            text = VyaparFormatters.formatAmount(totalAmount, sym, dec),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("order_item_total_text")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoanStatementReportDialog(
    onDismiss: () -> Unit
) {
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    val dateRange = remember(dateFilter) { computeDateRange(dateFilter) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Blue Top Bar — NO Pdf and NO xls buttons
                ReportBlueTopBar(
                    title = "Loan Statement",
                    showExportButtons = false,
                    onBack = onDismiss,
                    onPdfClick = {},
                    onXlsClick = {}
                )

                ReportDateFilterBar(
                    selectedFilter = dateFilter,
                    dateRangeText = dateRange.displayText,
                    onSelectFilter = { dateFilter = it }
                )

                // Empty white center with money bag ($) illustration & exact message — NO Total bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        MoneyBagIllustration(modifier = Modifier.size(120.dp))
                        Text(
                            text = "Add your loan accounts on Vyapar and manage your Business Loans",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF4B5563),
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReportBlueTopBar(
    title: String,
    showExportButtons: Boolean,
    onBack: () -> Unit,
    onPdfClick: () -> Unit,
    onXlsClick: () -> Unit
) {
    Surface(
        color = ReportBarBlue,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 58.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("report_dialog_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            )
            if (showExportButtons) {
                Surface(
                    color = ReportPdfRed,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onPdfClick)
                        .testTag("report_export_pdf")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Pdf",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = ReportXlsGreen,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onXlsClick)
                        .testTag("report_export_xls")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "xls",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
internal fun ReportDateFilterBar(
    selectedFilter: OrderDateFilter,
    dateRangeText: String,
    onSelectFilter: (OrderDateFilter) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { expanded = true }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = selectedFilter.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111827)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Select period",
                            tint = Color(0xFF374151)
                        )
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        OrderDateFilter.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    expanded = false
                                    onSelectFilter(option)
                                }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Date range",
                        tint = ReportBarBlue,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateRangeText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1F2937)
                    )
                }
            }
            HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
        }
    }
}

@Composable
private fun OrderTypeDropdownRow(
    selectedType: OrderTypeFilter,
    onSelectType: (OrderTypeFilter) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable { expanded = true }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Order Type",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF4B5563)
        )
        Box {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = selectedType.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = "Select Order Type",
                    tint = Color(0xFF374151)
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                OrderTypeFilter.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        onClick = {
                            expanded = false
                            onSelectType(option)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PartyAndStatusFilterRow(
    selectedParty: String,
    partyOptions: List<String>,
    onSelectParty: (String) -> Unit,
    selectedStatus: OrderStatusFilter,
    onSelectStatus: (OrderStatusFilter) -> Unit
) {
    var partyExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ReportBorderLightBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { partyExpanded = true }
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = "Party Name",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B7280)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedParty,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111827),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Select Party",
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            DropdownMenu(
                expanded = partyExpanded,
                onDismissRequest = { partyExpanded = false }
            ) {
                partyOptions.forEach { partyName ->
                    DropdownMenuItem(
                        text = { Text(partyName) },
                        onClick = {
                            partyExpanded = false
                            onSelectParty(partyName)
                        }
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ReportBorderLightBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { statusExpanded = true }
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = "Order status",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B7280)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedStatus.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111827),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Select Order Status",
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            DropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = { statusExpanded = false }
            ) {
                OrderStatusFilter.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        onClick = {
                            statusExpanded = false
                            onSelectStatus(option)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MoneyBagIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft ground shadow
            drawOval(
                color = Color(0xFFDCEAFB),
                topLeft = Offset(w * 0.16f, h * 0.84f),
                size = Size(w * 0.68f, h * 0.10f)
            )

            // Bag top gathered frill
            val topPath = Path().apply {
                moveTo(w * 0.36f, h * 0.28f)
                lineTo(w * 0.30f, h * 0.14f)
                lineTo(w * 0.44f, h * 0.19f)
                lineTo(w * 0.50f, h * 0.11f)
                lineTo(w * 0.58f, h * 0.19f)
                lineTo(w * 0.70f, h * 0.14f)
                lineTo(w * 0.64f, h * 0.28f)
                close()
            }
            drawPath(path = topPath, color = Color(0xFFFDE68A))
            drawPath(
                path = topPath,
                color = Color(0xFF92400E),
                style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
            )

            // Rounded money bag body
            val bodyPath = Path().apply {
                moveTo(w * 0.36f, h * 0.30f)
                cubicTo(w * 0.14f, h * 0.42f, w * 0.10f, h * 0.78f, w * 0.32f, h * 0.86f)
                lineTo(w * 0.68f, h * 0.86f)
                cubicTo(w * 0.90f, h * 0.78f, w * 0.86f, h * 0.42f, w * 0.64f, h * 0.30f)
                close()
            }
            drawPath(path = bodyPath, color = Color(0xFFFCD34D))
            drawPath(
                path = bodyPath,
                color = Color(0xFF92400E),
                style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
            )

            // Tied rope ribbon at neck
            drawRoundRect(
                color = Color(0xFFB45309),
                topLeft = Offset(w * 0.32f, h * 0.27f),
                size = Size(w * 0.36f, h * 0.065f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF78350F),
                topLeft = Offset(w * 0.32f, h * 0.27f),
                size = Size(w * 0.36f, h * 0.065f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Text(
            text = "$",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF78350F),
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}

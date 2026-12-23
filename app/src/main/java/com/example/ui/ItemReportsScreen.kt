package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import java.text.DecimalFormat

private val ItemBarBlue = Color(0xFF1565C0)
private val ItemPdfRed = Color(0xFFD32F2F)
private val ItemXlsGreen = Color(0xFF16A34A)
private val ItemEmptyGray = Color(0xFFF1F5F9)
private val ItemBoxBorder = Color(0xFFBBDEFB)

private fun fmtOneDec(v: Double): String = DecimalFormat("0.0").format(v)

@Composable
private fun ItemReportOverflowTopBar(
    title: String,
    onBack: () -> Unit,
    onPdfClick: () -> Unit,
    onXlsClick: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(color = ItemBarBlue, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 58.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = Color.White)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Export Pdf") },
                        onClick = { menuOpen = false; onPdfClick() }
                    )
                    DropdownMenuItem(
                        text = { Text("Export xls") },
                        onClick = { menuOpen = false; onXlsClick() }
                    )
                }
            }
        }
    }
}

@Composable
private fun LabeledDropdownBox(
    label: String,
    selectedValue: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ItemBoxBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { expanded = true }
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B7280))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedValue,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF111827),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = "Select $label",
                        tint = Color(0xFF374151),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = { expanded = false; onSelected(opt) }
                )
            }
        }
    }
}

// 1. Item Report By Party
@Composable
fun ItemReportByPartyDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var selectedParty by remember { mutableStateOf("All parties") }
    var sortBy by remember { mutableStateOf("Name") }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    val partyOptions = remember(state.parties) { listOf("All parties") + state.parties.map { it.name }.distinct().sorted() }

    val rows = remember(state.transactions, range, selectedParty, sortBy) {
        val map = linkedMapOf<String, Pair<Double, Double>>()
        state.transactions.forEach { tx ->
            if (!tx.activeRecord()) return@forEach
            val type = tx.resolvedType()
            if (type != TransactionType.SALE && type != TransactionType.PURCHASE) return@forEach
            if (tx.dateKey.isNotBlank() && (tx.dateKey < range.startKey || tx.dateKey > range.endKey)) return@forEach
            if (selectedParty != "All parties" && !tx.partyName.equals(selectedParty, ignoreCase = true)) return@forEach
            tx.lineItems.forEach { line ->
                val name = line.itemName.ifBlank { "Item" }
                val prev = map[name] ?: (0.0 to 0.0)
                if (type == TransactionType.SALE) map[name] = (prev.first + line.qty) to prev.second
                else map[name] = prev.first to (prev.second + line.qty)
            }
        }
        val list = map.entries.map { Triple(it.key, it.value.first, it.value.second) }
        when (sortBy) {
            "Sale qty" -> list.sortedByDescending { it.second }
            "Purchase qty" -> list.sortedByDescending { it.third }
            else -> list.sortedBy { it.first.lowercase() }
        }
    }
    val totalSaleQty = remember(rows) { rows.sumOf { it.second } }
    val totalPurQty = remember(rows) { rows.sumOf { it.third } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Item Report By Party",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        shareReportPdf(
                            context, "Item Report By Party", range.displayText,
                            rows.map { "${it.first} | Sale: ${fmtOneDec(it.second)} | Pur: ${fmtOneDec(it.third)}" },
                            "Total   ${fmtOneDec(totalSaleQty)}   ${fmtOneDec(totalPurQty)}"
                        )
                    },
                    onXlsClick = {
                        val csv = mutableListOf("Item name,Sale qty,Purchase qty")
                        rows.forEach { csv.add("\"${it.first}\",${fmtOneDec(it.second)},${fmtOneDec(it.third)}") }
                        csv.add("Total,${fmtOneDec(totalSaleQty)},${fmtOneDec(totalPurQty)}")
                        shareReportSpreadsheet(context, "Item Report By Party", csv)
                    }
                )
                ReportDateFilterBar(dateFilter, range.displayText) { dateFilter = it }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabeledDropdownBox("Party Name", selectedParty, partyOptions, { selectedParty = it }, Modifier.weight(1f))
                    LabeledDropdownBox("Sort by", sortBy, listOf("Name", "Sale qty", "Purchase qty"), { sortBy = it }, Modifier.weight(1f))
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("Item name", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), modifier = Modifier.weight(1.4f))
                    Text("Sale qty", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
                    Text("Purchase qty", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
                    if (rows.isNotEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(rows, key = { it.first }) { (name, sQty, pQty) ->
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                                    Text(name, color = Color(0xFF111827), modifier = Modifier.weight(1.4f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(fmtOneDec(sQty), color = Color(0xFF374151), textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
                                    Text(fmtOneDec(pQty), color = Color(0xFF374151), textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text("Total", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1.4f))
                    Text(fmtOneDec(totalSaleQty), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
                    Text(fmtOneDec(totalPurQty), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                }
            }
        }
    }
}

// 2. Item wise Profit & Loss
@Composable
fun ItemWiseProfitLossDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var itemsHavingSale by remember { mutableStateOf(false) }
    var sortBy by remember { mutableStateOf("Name") }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    val rows = remember(state.transactions, range, itemsHavingSale, sortBy) {
        val map = linkedMapOf<String, Pair<Double, Double>>() // profit, saleQty
        state.transactions.forEach { tx ->
            if (!tx.activeRecord() || tx.resolvedType() != TransactionType.SALE) return@forEach
            if (tx.dateKey.isNotBlank() && (tx.dateKey < range.startKey || tx.dateKey > range.endKey)) return@forEach
            tx.lineItems.forEach { line ->
                val name = line.itemName.ifBlank { "Item" }
                val profit = line.lineTotal - (line.purchaseCost * line.qty)
                val prev = map[name] ?: (0.0 to 0.0)
                map[name] = (prev.first + profit) to (prev.second + line.qty)
            }
        }
        val list = map.entries
            .filter { !itemsHavingSale || it.value.second > 0.0 }
            .map { it.key to it.value.first }
        if (sortBy == "Profit") list.sortedByDescending { it.second } else list.sortedBy { it.first.lowercase() }
    }
    val totalProfit = remember(rows) { rows.sumOf { it.second } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ItemReportOverflowTopBar(
                    title = "Item wise Profit & Loss",
                    onBack = onDismiss,
                    onPdfClick = {
                        shareReportPdf(
                            context, "Item wise Profit & Loss", range.displayText,
                            rows.map { "${it.first} | ${VyaparFormatters.formatAmount(it.second, sym, dec)}" },
                            "Total: ${VyaparFormatters.formatAmount(totalProfit, sym, dec)}"
                        )
                    },
                    onXlsClick = {
                        val csv = mutableListOf("Item name,Profit/Loss Amount")
                        rows.forEach { csv.add("\"${it.first}\",${it.second}") }
                        csv.add("Total,$totalProfit")
                        shareReportSpreadsheet(context, "Item wise Profit & Loss", csv)
                    }
                )
                ReportDateFilterBar(dateFilter, range.displayText) { dateFilter = it }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { itemsHavingSale = !itemsHavingSale }
                            .padding(end = 4.dp)
                    ) {
                        Checkbox(checked = itemsHavingSale, onCheckedChange = { itemsHavingSale = it })
                        Text("Items having sale", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937))
                    }
                    LabeledDropdownBox("Sort by", sortBy, listOf("Name", "Profit"), { sortBy = it }, Modifier.weight(0.9f))
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("Item name", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), modifier = Modifier.weight(1.2f))
                    Text("Profit/Loss Amount", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
                    if (rows.isNotEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(rows, key = { it.first }) { (name, amt) ->
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                                    Text(name, color = Color(0xFF111827), modifier = Modifier.weight(1.2f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(VyaparFormatters.formatAmount(amt, sym, dec), fontWeight = FontWeight.SemiBold, color = Color(0xFF111827), textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(VyaparFormatters.formatAmount(totalProfit, sym, dec), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

// 3. Item Detail Report (NO Total)
@Composable
fun ItemDetailReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var hideInactiveDates by remember { mutableStateOf(false) }
    var itemNameQuery by remember { mutableStateOf("") }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    data class DetailRow(val date: String, val saleQty: Double, val purQty: Double, val adjQty: Double, val closingQty: Double)

    val rows = remember(state.transactions, range, itemNameQuery) {
        val q = itemNameQuery.trim()
        if (q.isEmpty()) emptyList()
        else {
            val byDate = sortedMapOf<String, Triple<Double, Double, Double>>()
            state.transactions.forEach { tx ->
                if (!tx.activeRecord()) return@forEach
                if (tx.dateKey.isNotBlank() && (tx.dateKey < range.startKey || tx.dateKey > range.endKey)) return@forEach
                tx.lineItems.filter { it.itemName.contains(q, ignoreCase = true) }.forEach { line ->
                    val prev = byDate[tx.dateKey] ?: Triple(0.0, 0.0, 0.0)
                    when (tx.resolvedType()) {
                        TransactionType.SALE -> byDate[tx.dateKey] = Triple(prev.first + line.qty, prev.second, prev.third)
                        TransactionType.PURCHASE -> byDate[tx.dateKey] = Triple(prev.first, prev.second + line.qty, prev.third)
                        else -> byDate[tx.dateKey] = Triple(prev.first, prev.second, prev.third + line.qty)
                    }
                }
            }
            var running = 0.0
            byDate.entries.map { (d, t) ->
                running += (t.second - t.first + t.third)
                DetailRow(d, t.first, t.second, t.third, running)
            }.filter { !hideInactiveDates || (it.saleQty != 0.0 || it.purQty != 0.0 || it.adjQty != 0.0) }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Item Detail Report",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        shareReportPdf(
                            context, "Item Detail Report", "${range.displayText} • $itemNameQuery",
                            rows.map { "${it.date} | S:${fmtOneDec(it.saleQty)} P:${fmtOneDec(it.purQty)} A:${fmtOneDec(it.adjQty)} C:${fmtOneDec(it.closingQty)}" },
                            "Rows: ${rows.size}"
                        )
                    },
                    onXlsClick = {
                        val csv = mutableListOf("Date,Sale qty,Purchase qty,Adjust qty,Closing qty")
                        rows.forEach { csv.add("${it.date},${fmtOneDec(it.saleQty)},${fmtOneDec(it.purQty)},${fmtOneDec(it.adjQty)},${fmtOneDec(it.closingQty)}") }
                        shareReportSpreadsheet(context, "Item Detail Report", csv)
                    }
                )
                ReportDateFilterBar(dateFilter, range.displayText) { dateFilter = it }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { hideInactiveDates = !hideInactiveDates }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Checkbox(checked = hideInactiveDates, onCheckedChange = { hideInactiveDates = it })
                    Text("Hide inactive dates", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1F2937))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Item Name", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF374151), modifier = Modifier.width(90.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (itemNameQuery.isEmpty()) {
                            Text("Enter Name", color = Color(0xFF9CA3AF), style = MaterialTheme.typography.bodyMedium)
                        }
                        BasicTextField(
                            value = itemNameQuery,
                            onValueChange = { itemNameQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color(0xFF111827), fontSize = 15.sp),
                            modifier = Modifier.fillMaxWidth().testTag("item_detail_name_input")
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFF90CAF9), modifier = Modifier.padding(horizontal = 16.dp))
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
                    Text("Date", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1F2937), modifier = Modifier.weight(1.1f))
                    Text("Sale qty", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1F2937), textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
                    Text("Purchase qty", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1F2937), textAlign = TextAlign.Center, modifier = Modifier.weight(0.95f))
                    Text("Adjust qty", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1F2937), textAlign = TextAlign.Center, modifier = Modifier.weight(0.85f))
                    Text("Closing qty", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1F2937), textAlign = TextAlign.End, modifier = Modifier.weight(0.85f))
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
                    if (rows.isNotEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(rows, key = { it.date }) { row ->
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(VyaparFormatters.formatReadableDate(row.date, state.settings.dateFormat), fontSize = 12.sp, modifier = Modifier.weight(1.1f))
                                    Text(fmtOneDec(row.saleQty), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
                                    Text(fmtOneDec(row.purQty), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.95f))
                                    Text(fmtOneDec(row.adjQty), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.85f))
                                    Text(fmtOneDec(row.closingQty), fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.weight(0.85f))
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

// 4. Sale/Purchase By Item Category (NO Total)
@Composable
fun SalePurchaseByItemCategoryDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var selectedParty by remember { mutableStateOf("All parties") }
    var sortBy by remember { mutableStateOf("Name") }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    val partyOptions = remember(state.parties) { listOf("All parties") + state.parties.map { it.name }.distinct().sorted() }
    val itemCategoryById = remember(state.items) { state.items.associate { it.id to it.category.ifBlank { "General" } } }
    val itemCategoryByName = remember(state.items) { state.items.associate { it.name.lowercase() to it.category.ifBlank { "General" } } }

    val rows = remember(state.transactions, range, selectedParty, sortBy, itemCategoryById) {
        val map = linkedMapOf<String, Pair<Double, Double>>()
        state.transactions.forEach { tx ->
            if (!tx.activeRecord()) return@forEach
            val type = tx.resolvedType()
            if (type != TransactionType.SALE && type != TransactionType.PURCHASE) return@forEach
            if (tx.dateKey.isNotBlank() && (tx.dateKey < range.startKey || tx.dateKey > range.endKey)) return@forEach
            if (selectedParty != "All parties" && !tx.partyName.equals(selectedParty, ignoreCase = true)) return@forEach
            tx.lineItems.forEach { line ->
                val cat = itemCategoryById[line.itemId]
                    ?: itemCategoryByName[line.itemName.lowercase()]
                    ?: "General"
                val prev = map[cat] ?: (0.0 to 0.0)
                if (type == TransactionType.SALE) map[cat] = (prev.first + line.qty) to prev.second
                else map[cat] = prev.first to (prev.second + line.qty)
            }
        }
        val list = map.entries.map { Triple(it.key, it.value.first, it.value.second) }
        when (sortBy) {
            "Sale qty" -> list.sortedByDescending { it.second }
            "Purchase qty" -> list.sortedByDescending { it.third }
            else -> list.sortedBy { it.first.lowercase() }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ItemReportOverflowTopBar(
                    title = "Sale/Purchase By Item Category",
                    onBack = onDismiss,
                    onPdfClick = {
                        shareReportPdf(
                            context, "Sale/Purchase By Item Category", range.displayText,
                            rows.map { "${it.first} | Sale: ${fmtOneDec(it.second)} | Pur: ${fmtOneDec(it.third)}" },
                            "Categories: ${rows.size}"
                        )
                    },
                    onXlsClick = {
                        val csv = mutableListOf("Item Category,Sale qty,Purchase qty")
                        rows.forEach { csv.add("\"${it.first}\",${fmtOneDec(it.second)},${fmtOneDec(it.third)}") }
                        shareReportSpreadsheet(context, "Sale/Purchase By Item Category", csv)
                    }
                )
                ReportDateFilterBar(dateFilter, range.displayText) { dateFilter = it }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabeledDropdownBox("Party Name", selectedParty, partyOptions, { selectedParty = it }, Modifier.weight(1f))
                    LabeledDropdownBox("Sort by", sortBy, listOf("Name", "Sale qty", "Purchase qty"), { sortBy = it }, Modifier.weight(1f))
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("Item Category", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), modifier = Modifier.weight(1.4f))
                    Text("Sale qty", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
                    Text("Purchase qty", fontWeight = FontWeight.Bold, color = Color(0xFF1F2937), textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
                    if (rows.isNotEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(rows, key = { it.first }) { (cat, sQty, pQty) ->
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                                    Text(cat, color = Color(0xFF111827), modifier = Modifier.weight(1.4f))
                                    Text(fmtOneDec(sQty), color = Color(0xFF374151), textAlign = TextAlign.Center, modifier = Modifier.weight(0.8f))
                                    Text(fmtOneDec(pQty), color = Color(0xFF374151), textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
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

// 5. Item Batch Report (blank gray area, red filter icon at end)
@Composable
fun ItemBatchReportDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = ItemEmptyGray, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = ItemBarBlue, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 58.dp).padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text("Item Batch Report", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Surface(
                            color = ItemPdfRed,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                                shareReportPdf(context, "Item Batch Report", "All Batches", emptyList(), "Entries: 0")
                            }
                        ) {
                            Text("Pdf", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = ItemXlsGreen,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                                shareReportSpreadsheet(context, "Item Batch Report", listOf("Batch,Item,Qty"))
                            }
                        ) {
                            Text("xls", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        IconButton(onClick = {}, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.FilterList, contentDescription = "Filter", tint = Color(0xFFFF5252))
                        }
                    }
                }
                // Pure empty gray area — nothing else
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(ItemEmptyGray))
            }
        }
    }
}

// 6. Item Serial Report (filter bar + blank gray area)
@Composable
fun ItemSerialReportDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = ItemEmptyGray, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = ItemBarBlue, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 58.dp).padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text("Item Serial Report", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Surface(
                            color = ItemPdfRed,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                                shareReportPdf(context, "Item Serial Report", query.ifBlank { "All Items" }, emptyList(), "Entries: 0")
                            }
                        ) {
                            Text("Pdf", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = ItemXlsGreen,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                                shareReportSpreadsheet(context, "Item Serial Report", listOf("Serial,Item,Status"))
                            }
                        ) {
                            Text("xls", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = Color.White)
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(text = { Text("Export Pdf") }, onClick = { menuOpen = false; shareReportPdf(context, "Item Serial Report", "All", emptyList(), "Entries: 0") })
                                DropdownMenuItem(text = { Text("Export xls") }, onClick = { menuOpen = false; shareReportSpreadsheet(context, "Item Serial Report", listOf("Serial,Item,Status")) })
                            }
                        }
                    }
                }
                // Long filter bar: filter icon | Filter by item names | X
                Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.FilterList, contentDescription = "Filter", tint = Color(0xFF4B5563), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text("Filter by item names", color = Color(0xFF9CA3AF), style = MaterialTheme.typography.bodyMedium)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(color = Color(0xFF111827), fontSize = 15.sp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear filter", tint = Color(0xFF4B5563))
                        }
                    }
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                // Pure empty gray area — nothing else
                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(ItemEmptyGray))
            }
        }
    }
}

// 7. Item Wise Discount Report
@Composable
fun ItemWiseDiscountReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    var selectedItem by remember { mutableStateOf("All Items") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedParty by remember { mutableStateOf("All parties") }

    val range = remember(dateFilter) { computeDateRange(dateFilter) }
    val itemOptions = remember(state.items) { listOf("All Items") + state.items.map { it.name }.distinct().sorted() }
    val catOptions = remember(state.items) { listOf("All") + state.items.map { it.category }.filter { it.isNotBlank() }.distinct().sorted() }
    val partyOptions = remember(state.parties) { listOf("All parties") + state.parties.map { it.name }.distinct().sorted() }
    val itemCatMap = remember(state.items) { state.items.associate { it.name.lowercase() to it.category.ifBlank { "General" } } }

    data class DiscRow(val itemName: String, val saleAmt: Double, val discountAmt: Double)
    val rows = remember(state.transactions, range, selectedItem, selectedCategory, selectedParty) {
        val map = linkedMapOf<String, Pair<Double, Double>>()
        state.transactions.forEach { tx ->
            if (!tx.activeRecord() || tx.resolvedType() != TransactionType.SALE) return@forEach
            if (tx.dateKey.isNotBlank() && (tx.dateKey < range.startKey || tx.dateKey > range.endKey)) return@forEach
            if (selectedParty != "All parties" && !tx.partyName.equals(selectedParty, ignoreCase = true)) return@forEach
            tx.lineItems.forEach { line ->
                if (line.discountPercent <= 0.001) return@forEach
                val name = line.itemName.ifBlank { "Item" }
                if (selectedItem != "All Items" && !name.equals(selectedItem, ignoreCase = true)) return@forEach
                val cat = itemCatMap[name.lowercase()] ?: "General"
                if (selectedCategory != "All" && !cat.equals(selectedCategory, ignoreCase = true)) return@forEach
                val gross = line.qty * line.rate
                val disc = gross * (line.discountPercent / 100.0)
                val prev = map[name] ?: (0.0 to 0.0)
                map[name] = (prev.first + line.lineTotal) to (prev.second + disc)
            }
        }
        map.entries.map { DiscRow(it.key, it.value.first, it.value.second) }
    }

    val totalSale = remember(rows) { rows.sumOf { it.saleAmt } }
    val totalDisc = remember(rows) { rows.sumOf { it.discountAmt } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onDismiss)
        Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                ReportBlueTopBar(
                    title = "Item Wise Discount Report",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        shareReportPdf(
                            context, "Item Wise Discount Report", range.displayText,
                            rows.map { "${it.itemName} | Sale: ${VyaparFormatters.formatAmount(it.saleAmt, sym, dec)} | Disc: ${VyaparFormatters.formatAmount(it.discountAmt, sym, dec)}" },
                            "Total Sale: ${VyaparFormatters.formatAmount(totalSale, sym, dec)} | Discount: + ${VyaparFormatters.formatAmount(totalDisc, sym, dec)}"
                        )
                    },
                    onXlsClick = {
                        val csv = mutableListOf("Item Name,Sale Amount,Discount Amount")
                        rows.forEach { csv.add("\"${it.itemName}\",${it.saleAmt},${it.discountAmt}") }
                        csv.add("Summary,$totalSale,$totalDisc")
                        shareReportSpreadsheet(context, "Item Wise Discount Report", csv)
                    }
                )
                ReportDateFilterBar(dateFilter, range.displayText) { dateFilter = it }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LabeledDropdownBox("Item Name", selectedItem, itemOptions, { selectedItem = it }, Modifier.weight(1f))
                        LabeledDropdownBox("Item Category", selectedCategory, catOptions, { selectedCategory = it }, Modifier.weight(1f))
                    }
                    LabeledDropdownBox("Party Name", selectedParty, partyOptions, { selectedParty = it }, Modifier.fillMaxWidth())
                }
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)

                // Middle gray area with centered "No Items"
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().background(ItemEmptyGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (rows.isEmpty()) {
                        Text("No Items", style = MaterialTheme.typography.titleMedium, color = Color(0xFF6B7280), fontWeight = FontWeight.Medium)
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(rows, key = { it.itemName }) { row ->
                                Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(row.itemName, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(VyaparFormatters.formatAmount(row.saleAmt, sym, dec), fontWeight = FontWeight.Bold)
                                            Text("+ ${VyaparFormatters.formatAmount(row.discountAmt, sym, dec)}", style = MaterialTheme.typography.bodySmall, color = ItemXlsGreen)
                                        }
                                    }
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }

                // Bottom white Summary box
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Sale Amount", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4B5563))
                            Text(VyaparFormatters.formatAmount(totalSale, sym, dec), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Discount Amount", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4B5563))
                            Text("+ ${VyaparFormatters.formatAmount(totalDisc, sym, dec)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import java.text.DecimalFormat

private data class PartyTaxRow(
    val partyName: String,
    val saleTax: Double,
    val purchaseExpenseTax: Double
)

private data class TaxRateSummaryRow(
    val ratePercent: Double,
    val label: String,
    val percentText: String,
    val taxIn: Double,
    val taxOut: Double
)

private fun formatTaxRatePercent(rate: Double): String {
    val fmt = DecimalFormat("0.##")
    return "${fmt.format(rate)}%"
}

@Composable
fun TaxReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    val dateRange = remember(dateFilter) { computeDateRange(dateFilter) }

    val taxRows = remember(state.transactions, dateRange) {
        val grouped = linkedMapOf<String, Pair<Double, Double>>()
        state.transactions.forEach { tx ->
            if (!tx.activeRecord()) return@forEach
            val type = tx.resolvedType()
            if (type != TransactionType.SALE &&
                type != TransactionType.PURCHASE &&
                type != TransactionType.EXPENSE
            ) return@forEach
            val dateMatch = tx.dateKey.isBlank() ||
                (tx.dateKey >= dateRange.startKey && tx.dateKey <= dateRange.endKey)
            if (!dateMatch) return@forEach
            if (tx.taxAmount <= 0.001) return@forEach

            val name = tx.partyName.ifBlank { if (type == TransactionType.EXPENSE) "General Expense" else "Cash Party" }
            val prev = grouped[name] ?: (0.0 to 0.0)
            if (type == TransactionType.SALE) {
                grouped[name] = (prev.first + tx.taxAmount) to prev.second
            } else {
                grouped[name] = prev.first to (prev.second + tx.taxAmount)
            }
        }
        grouped.entries.map { (name, pair) ->
            PartyTaxRow(
                partyName = name,
                saleTax = pair.first,
                purchaseExpenseTax = pair.second
            )
        }
    }

    val totalSaleTax = remember(taxRows) { taxRows.sumOf { it.saleTax } }
    val totalPurchaseExpenseTax = remember(taxRows) { taxRows.sumOf { it.purchaseExpenseTax } }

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
                    title = "Tax Report",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = taxRows.map { row ->
                            "${row.partyName} | Sale: ${VyaparFormatters.formatAmount(row.saleTax, sym, dec)} | Pur/Exp: ${VyaparFormatters.formatAmount(row.purchaseExpenseTax, sym, dec)}"
                        }
                        shareReportPdf(
                            context = context,
                            title = "Tax Report",
                            subtitle = dateRange.displayText,
                            lines = lines,
                            footerText = "Total Tax:   ${VyaparFormatters.formatAmount(totalSaleTax, sym, dec)}   ${VyaparFormatters.formatAmount(totalPurchaseExpenseTax, sym, dec)}"
                        )
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Party name,Sale Tax,Purchase/Expense Tax")
                        taxRows.forEach { row ->
                            rows.add("\"${row.partyName}\",${row.saleTax},${row.purchaseExpenseTax}")
                        }
                        rows.add("Total Tax:,$totalSaleTax,$totalPurchaseExpenseTax")
                        shareReportSpreadsheet(context, "Tax Report", rows)
                    }
                )

                ReportDateFilterBar(
                    selectedFilter = dateFilter,
                    dateRangeText = dateRange.displayText,
                    onSelectFilter = { dateFilter = it }
                )

                // Three columns with underline: Party name | Sale Tax | Purchase/Expense Tax
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Party name",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        modifier = Modifier.weight(1.2f)
                    )
                    Text(
                        text = "Sale Tax",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.9f)
                    )
                    Text(
                        text = "Purchase/Expense Tax",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))

                // Middle area: pure blank white space when no rows exist
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    if (taxRows.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(taxRows, key = { it.partyName }) { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.partyName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF111827),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.2f)
                                    )
                                    Text(
                                        text = VyaparFormatters.formatAmount(row.saleTax, sym, dec),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF111827),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                    Text(
                                        text = VyaparFormatters.formatAmount(row.purchaseExpenseTax, sym, dec),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF111827),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1.2f)
                                    )
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }

                // Bottom footer: Total Tax: | Rs 0.00 | Rs 0.00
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
                            text = "Total Tax:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            modifier = Modifier.weight(1.2f)
                        )
                        Text(
                            text = VyaparFormatters.formatAmount(totalSaleTax, sym, dec),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("tax_report_total_sale")
                        )
                        Text(
                            text = VyaparFormatters.formatAmount(totalPurchaseExpenseTax, sym, dec),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("tax_report_total_purchase")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaxRateReportDialog(
    state: VyaparUiState.Success,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    var dateFilter by remember { mutableStateOf(OrderDateFilter.THIS_MONTH) }
    val dateRange = remember(dateFilter) { computeDateRange(dateFilter) }

    val rateRows = remember(state.transactions, dateRange) {
        val grouped = sortedMapOf<Double, Pair<Double, Double>>()
        state.transactions.forEach { tx ->
            if (!tx.activeRecord()) return@forEach
            val type = tx.resolvedType()
            if (type != TransactionType.SALE &&
                type != TransactionType.PURCHASE &&
                type != TransactionType.EXPENSE
            ) return@forEach
            val dateMatch = tx.dateKey.isBlank() ||
                (tx.dateKey >= dateRange.startKey && tx.dateKey <= dateRange.endKey)
            if (!dateMatch) return@forEach

            var matchedLineTax = false
            tx.lineItems.forEach { line ->
                if (line.taxPercent > 0.001) {
                    val baseAmount = (line.qty * line.rate) * (1.0 - (line.discountPercent / 100.0))
                    val lineTax = baseAmount * (line.taxPercent / 100.0)
                    if (lineTax > 0.001) {
                        matchedLineTax = true
                        val prev = grouped[line.taxPercent] ?: (0.0 to 0.0)
                        if (type == TransactionType.SALE) {
                            grouped[line.taxPercent] = prev.first to (prev.second + lineTax)
                        } else {
                            grouped[line.taxPercent] = (prev.first + lineTax) to prev.second
                        }
                    }
                }
            }
            if (!matchedLineTax && tx.taxAmount > 0.001) {
                val inferredRate = if (tx.subtotal > 0.001) {
                    kotlin.math.round((tx.taxAmount / tx.subtotal) * 1000.0) / 10.0
                } else {
                    0.0
                }
                val prev = grouped[inferredRate] ?: (0.0 to 0.0)
                if (type == TransactionType.SALE) {
                    grouped[inferredRate] = prev.first to (prev.second + tx.taxAmount)
                } else {
                    grouped[inferredRate] = (prev.first + tx.taxAmount) to prev.second
                }
            }
        }
        grouped.entries.map { (rate, pair) ->
            val pct = formatTaxRatePercent(rate)
            TaxRateSummaryRow(
                ratePercent = rate,
                label = "Tax $pct",
                percentText = pct,
                taxIn = pair.first,
                taxOut = pair.second
            )
        }
    }

    val totalTaxIn = remember(rateRows) { rateRows.sumOf { it.taxIn } }
    val totalTaxOut = remember(rateRows) { rateRows.sumOf { it.taxOut } }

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
                    title = "Tax Rate Report",
                    showExportButtons = true,
                    onBack = onDismiss,
                    onPdfClick = {
                        val lines = rateRows.map { row ->
                            "${row.label} | ${row.percentText} | In: ${VyaparFormatters.formatAmount(row.taxIn, sym, dec)} | Out: ${VyaparFormatters.formatAmount(row.taxOut, sym, dec)}"
                        }
                        shareReportPdf(
                            context = context,
                            title = "Tax Rate Report",
                            subtitle = dateRange.displayText,
                            lines = lines,
                            footerText = "Total   ${VyaparFormatters.formatAmount(totalTaxIn, sym, dec)}   ${VyaparFormatters.formatAmount(totalTaxOut, sym, dec)}"
                        )
                    },
                    onXlsClick = {
                        val rows = mutableListOf("Tax Rate,Tax Percent,Tax In,Tax Out")
                        rateRows.forEach { row ->
                            rows.add("\"${row.label}\",\"${row.percentText}\",${row.taxIn},${row.taxOut}")
                        }
                        rows.add("Total,,$totalTaxIn,$totalTaxOut")
                        shareReportSpreadsheet(context, "Tax Rate Report", rows)
                    }
                )

                ReportDateFilterBar(
                    selectedFilter = dateFilter,
                    dateRangeText = dateRange.displayText,
                    onSelectFilter = { dateFilter = it }
                )

                // Four columns with underline: Tax Rate | Tax Percent | Tax In | Tax Out
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tax Rate",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        modifier = Modifier.weight(1.0f)
                    )
                    Text(
                        text = "Tax Percent",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(0.95f)
                    )
                    Text(
                        text = "Tax In",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.95f)
                    )
                    Text(
                        text = "Tax Out",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.95f)
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFCBD5E1))

                // Middle area: pure blank white space when no rows exist
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    if (rateRows.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(rateRows, key = { it.ratePercent }) { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF111827),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.0f)
                                    )
                                    Text(
                                        text = row.percentText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF374151),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.95f)
                                    )
                                    Text(
                                        text = VyaparFormatters.formatAmount(row.taxIn, sym, dec),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF111827),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.95f)
                                    )
                                    Text(
                                        text = VyaparFormatters.formatAmount(row.taxOut, sym, dec),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF111827),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.95f)
                                    )
                                }
                                HorizontalDivider(thickness = 0.6.dp, color = ReportDividerGray)
                            }
                        }
                    }
                }

                // Bottom footer: Total | Rs 0.00 | Rs 0.00
                HorizontalDivider(thickness = 0.8.dp, color = ReportDividerGray)
                Surface(
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            modifier = Modifier.weight(1.95f)
                        )
                        Text(
                            text = VyaparFormatters.formatAmount(totalTaxIn, sym, dec),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("tax_rate_total_in")
                        )
                        Text(
                            text = VyaparFormatters.formatAmount(totalTaxOut, sym, dec),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("tax_rate_total_out")
                        )
                    }
                }
            }
        }
    }
}

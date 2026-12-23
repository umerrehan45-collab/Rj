package com.example.ui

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private data class MonthPoint(
    val prefix: String, // e.g. "2026-12"
    val label: String,  // e.g. "Dec"
    val sales: Double,
    val expenses: Double
)

private data class BusinessDashboardMetrics(
    val months: List<MonthPoint>,
    val currentMonthLabel: String,
    val currentMonthSales: Double,
    val currentMonthExpenses: Double,
    val growthPercent: Int,
    val manufacturingExpense: Double
)

private val DashboardSkyBg = Color(0xFFE6F2FF)
private val DashboardBlue = Color(0xFF1565C0)
private val DashboardGrowthGreen = Color(0xFF0E8A4F)
private val DashboardCrownPurple = Color(0xFF7C3AED)
private val DashboardLossRed = Color(0xFFD92D46)

@Composable
fun BusinessDashboardScreen(
    state: VyaparUiState.Success,
    hasWallpaper: Boolean = false,
    showStandaloneTopBar: Boolean = true,
    onOpenMenu: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onOpenReport: (VyaparReportId) -> Unit,
    onSeeAllReports: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sym = state.settings.currencySymbol
    val dec = state.settings.decimalPlaces

    val metrics = remember(state.transactions) {
        val prefixFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val labelFmt = SimpleDateFormat("MMM", Locale.US)
        val monthSlots = (2 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, -offset)
            prefixFmt.format(cal.time) to labelFmt.format(cal.time)
        }
        val activeTx = state.transactions.filter { it.activeRecord() }
        val points = monthSlots.map { (prefix, label) ->
            val saleSum = activeTx
                .filter { it.dateKey.startsWith(prefix) }
                .sumOf { tx ->
                    when (tx.resolvedType()) {
                        TransactionType.SALE -> tx.totalAmount
                        TransactionType.SALE_RETURN -> -tx.totalAmount
                        else -> 0.0
                    }
                }
                .coerceAtLeast(0.0)
            val expSum = activeTx
                .filter { it.dateKey.startsWith(prefix) && it.resolvedType() == TransactionType.EXPENSE }
                .sumOf { it.totalAmount }
            MonthPoint(
                prefix = prefix,
                label = label,
                sales = saleSum,
                expenses = expSum
            )
        }

        val current = points.last()
        val prev = points[points.size - 2]
        val growth = when {
            prev.sales > 0.005 -> (((current.sales - prev.sales) / prev.sales) * 100.0).roundToInt()
            current.sales > 0.005 -> 100
            else -> 0
        }

        val mfgExpense = activeTx
            .filter { tx ->
                tx.resolvedType() == TransactionType.EXPENSE &&
                    (tx.partyName.contains("manufactur", ignoreCase = true) ||
                        tx.notes.contains("manufactur", ignoreCase = true) ||
                        tx.additionalField.contains("manufactur", ignoreCase = true) ||
                        tx.notes.contains("production", ignoreCase = true) ||
                        tx.partyName.contains("production", ignoreCase = true))
            }
            .sumOf { it.totalAmount }

        BusinessDashboardMetrics(
            months = points,
            currentMonthLabel = current.label,
            currentMonthSales = current.sales,
            currentMonthExpenses = current.expenses,
            growthPercent = growth,
            manufacturingExpense = mfgExpense
        )
    }

    val pageBg = if (hasWallpaper) Color.Transparent else DashboardSkyBg
    val cardColor = if (hasWallpaper) Color.White.copy(alpha = 0.94f) else Color.White

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBg)
    ) {
        if (showStandaloneTopBar) {
            Surface(
                color = if (hasWallpaper) Color.White.copy(alpha = 0.90f) else Color.White,
                shadowElevation = if (hasWallpaper) 0.dp else 1.dp,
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
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("dashboard_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF1F2937)
                            )
                        }
                    } else if (onOpenMenu != null) {
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.testTag("menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open Menu",
                                tint = Color(0xFF1F2937)
                            )
                        }
                    }
                    Text(
                        text = "Business Dashboard",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 6.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Your Sale Overview (Dec)
            item(key = "bd_sale_overview") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(0.8.dp, Color(0xFFD6E6F7)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_sale_overview_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "Your Sale Overview (${metrics.currentMonthLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Total Sale",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7280),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = VyaparFormatters.formatAmount(metrics.currentMonthSales, sym, dec),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val isNegative = metrics.growthPercent < 0
                        val growthTint = if (isNegative) DashboardLossRed else DashboardGrowthGreen
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isNegative) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                contentDescription = if (isNegative) "Decrease" else "Growth",
                                tint = growthTint,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${kotlin.math.abs(metrics.growthPercent)}% ${if (isNegative) "Less" else "More"} Growth This Month",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = growthTint
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        ThreeMonthSalesLineChart(
                            points = metrics.months,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        )
                    }
                }
            }

            // Card 2: Expenses (Dec)
            item(key = "bd_expenses_month") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(0.8.dp, Color(0xFFD6E6F7)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_month_expenses_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "Expenses (${metrics.currentMonthLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = VyaparFormatters.formatAmount(metrics.currentMonthExpenses, sym, dec),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827)
                        )
                    }
                }
            }

            // Card 3: Most Used Reports
            item(key = "bd_most_used_reports") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(0.8.dp, Color(0xFFD6E6F7)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_most_used_reports_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Most Used Reports",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )
                            Text(
                                text = "See All",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DashboardBlue,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onSeeAllReports)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("dashboard_see_all_reports")
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DashboardReportIconItem(
                                label = "Sales",
                                icon = Icons.Outlined.ReceiptLong,
                                iconTint = Color(0xFF0E8A4F),
                                tileBg = Color(0xFFE8F7EE),
                                showPurpleCrown = false,
                                testTag = "dashboard_report_sales",
                                onClick = { onOpenReport(VyaparReportId.SALE_REPORT) },
                                modifier = Modifier.weight(1f)
                            )
                            DashboardReportIconItem(
                                label = "Purchases",
                                icon = Icons.Outlined.ShoppingBag,
                                iconTint = Color(0xFF1565C0),
                                tileBg = Color(0xFFEAF3FF),
                                showPurpleCrown = false,
                                testTag = "dashboard_report_purchases",
                                onClick = { onOpenReport(VyaparReportId.PURCHASE_REPORT) },
                                modifier = Modifier.weight(1f)
                            )
                            DashboardReportIconItem(
                                label = "Bal. Sheet",
                                icon = Icons.Outlined.AccountBalance,
                                iconTint = DashboardCrownPurple,
                                tileBg = Color(0xFFF3ECFF),
                                showPurpleCrown = true,
                                testTag = "dashboard_report_balance_sheet",
                                onClick = { onOpenReport(VyaparReportId.BALANCE_SHEET) },
                                modifier = Modifier.weight(1f)
                            )
                            DashboardReportIconItem(
                                label = "Profit & Loss",
                                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                                iconTint = Color(0xFFD97706),
                                tileBg = Color(0xFFFFF4E5),
                                showPurpleCrown = false,
                                testTag = "dashboard_report_profit_loss",
                                onClick = { onOpenReport(VyaparReportId.PROFIT_LOSS) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Card 4: Expenses -> Manufacturing Expense
            item(key = "bd_expenses_breakdown") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(0.8.dp, Color(0xFFD6E6F7)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_expenses_breakdown_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "Expenses",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = Color(0xFFE5E7EB)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Manufacturing Expense",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF374151)
                            )
                            Text(
                                text = VyaparFormatters.formatAmount(metrics.manufacturingExpense, sym, dec),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreeMonthSalesLineChart(
    points: List<MonthPoint>,
    modifier: Modifier = Modifier
) {
    val maxVal = points.maxOfOrNull { it.sales } ?: 0.0
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val horizontalPad = 36.dp.toPx()
            val topPad = 16.dp.toPx()
            val bottomPad = 14.dp.toPx()
            val chartWidth = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
            val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val baselineY = size.height - bottomPad

            // Subtle baseline grid line
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(horizontalPad * 0.5f, baselineY),
                end = Offset(size.width - horizontalPad * 0.5f, baselineY),
                strokeWidth = 1.dp.toPx()
            )

            val coords = points.mapIndexed { idx, p ->
                val x = if (points.size <= 1) size.width / 2f else horizontalPad + (chartWidth * idx / (points.size - 1))
                val y = if (maxVal <= 0.005) {
                    baselineY
                } else {
                    baselineY - ((p.sales / maxVal).toFloat() * chartHeight)
                }
                Offset(x, y)
            }

            if (coords.size >= 2) {
                // Soft gradient fill below the blue line
                val fillPath = Path().apply {
                    moveTo(coords.first().x, baselineY)
                    coords.forEach { lineTo(it.x, it.y) }
                    lineTo(coords.last().x, baselineY)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DashboardBlue.copy(alpha = 0.20f),
                            DashboardBlue.copy(alpha = 0.02f)
                        ),
                        startY = topPad,
                        endY = baselineY
                    )
                )

                // Main blue line
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                drawPath(
                    path = linePath,
                    color = DashboardBlue,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // Three crisp dots with white ring
            coords.forEach { pt ->
                drawCircle(
                    color = Color.White,
                    radius = 7.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = DashboardBlue,
                    radius = 5.dp.toPx(),
                    center = pt
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4B5563),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(44.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardReportIconItem(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    tileBg: Color,
    showPurpleCrown: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(56.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tileBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            if (showPurpleCrown) {
                Surface(
                    color = DashboardCrownPurple,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-4).dp)
                        .size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Premium report",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1F2937),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

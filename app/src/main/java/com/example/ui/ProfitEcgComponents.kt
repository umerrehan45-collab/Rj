package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransactionType
import com.example.ui.theme.PayRed
import com.example.ui.theme.ReceiveGreen
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

data class ProfitRatioStats(
    val currentRatio: Double,
    val averageRatio: Double,
    val highestRatio: Double,
    val beatRatios: List<Double>
) {
    companion object {
        fun compute(state: VyaparUiState.Success): ProfitRatioStats {
            val chronological = state.transactions
                .filter { it.activeRecord() }
                .sortedWith(compareBy({ it.dateKey }, { it.txTime }, { it.id }))

            val sales = chronological.filter { it.resolvedType() == TransactionType.SALE }
            val hasItemCostData = sales.any { tx -> tx.lineItems.any { it.purchaseCost > 0.0 } }

            val checkpoints = mutableListOf<Double>()

            if (hasItemCostData) {
                var runningSales = 0.0
                var runningBillProfit = 0.0
                var runningExpenses = 0.0
                chronological.forEach { tx ->
                    when (tx.resolvedType()) {
                        TransactionType.SALE -> {
                            if (tx.totalAmount > 0.0) {
                                val billMargin = ((tx.estimatedProfit() / tx.totalAmount) * 100.0).coerceIn(-100.0, 100.0)
                                checkpoints.add(billMargin)
                                runningSales += tx.totalAmount
                                runningBillProfit += tx.estimatedProfit()
                            }
                        }
                        TransactionType.EXPENSE -> {
                            runningExpenses += tx.totalAmount
                            if (runningSales > 0.0) {
                                checkpoints.add((((runningBillProfit - runningExpenses) / runningSales) * 100.0).coerceIn(-100.0, 100.0))
                            }
                        }
                        else -> Unit
                    }
                }
                val totalBillProfit = sales.sumOf { it.estimatedProfit() }
                val totalBillSales = sales.sumOf { it.totalAmount }
                val overallRatio = if (totalBillSales > 0.0) {
                    (((totalBillProfit - state.totalExpenseAll) / totalBillSales) * 100.0).coerceIn(-100.0, 100.0)
                } else {
                    0.0
                }
                val latestRatio = if (state.totalExpenseAll > 0.0) overallRatio else (checkpoints.lastOrNull() ?: overallRatio)
                val averageRatio = if (checkpoints.isNotEmpty()) {
                    ((overallRatio + checkpoints.average()) / 2.0).coerceIn(-100.0, 100.0)
                } else {
                    overallRatio
                }
                val highestRatio = (checkpoints.maxOrNull() ?: overallRatio).coerceIn(-100.0, 100.0)
                return ProfitRatioStats(
                    currentRatio = latestRatio,
                    averageRatio = averageRatio,
                    highestRatio = highestRatio,
                    beatRatios = if (checkpoints.isNotEmpty()) checkpoints.takeLast(6) else listOf(latestRatio)
                )
            } else {
                var runningSales = 0.0
                var runningOtherIncome = 0.0
                var runningPurchases = 0.0
                var runningExpenses = 0.0

                chronological.forEach { tx ->
                    when (tx.resolvedType()) {
                        TransactionType.SALE -> runningSales += tx.totalAmount
                        TransactionType.OTHER_INCOME -> runningOtherIncome += tx.totalAmount
                        TransactionType.PURCHASE -> runningPurchases += tx.totalAmount
                        TransactionType.EXPENSE -> runningExpenses += tx.totalAmount
                        TransactionType.SALE_RETURN -> runningSales = (runningSales - tx.totalAmount).coerceAtLeast(0.0)
                        TransactionType.PURCHASE_RETURN -> runningPurchases = (runningPurchases - tx.totalAmount).coerceAtLeast(0.0)
                        else -> Unit
                    }
                    if (runningSales > 0.0 && tx.resolvedType() in setOf(
                            TransactionType.SALE,
                            TransactionType.OTHER_INCOME,
                            TransactionType.PURCHASE,
                            TransactionType.EXPENSE,
                            TransactionType.SALE_RETURN,
                            TransactionType.PURCHASE_RETURN
                        )
                    ) {
                        val ratio = (((runningSales + runningOtherIncome - runningPurchases - runningExpenses) / runningSales) * 100.0)
                            .coerceIn(-100.0, 100.0)
                        checkpoints.add(ratio)
                    }
                }

                val current = if (state.totalSaleAll > 0.0) {
                    ((state.netProfitAll / state.totalSaleAll) * 100.0).coerceIn(-100.0, 100.0)
                } else {
                    0.0
                }
                val average = if (checkpoints.isNotEmpty()) {
                    checkpoints.average().coerceIn(-100.0, 100.0)
                } else {
                    current
                }
                val highest = if (checkpoints.isNotEmpty()) {
                    checkpoints.maxOrNull()?.coerceIn(-100.0, 100.0) ?: current
                } else {
                    current
                }
                return ProfitRatioStats(
                    currentRatio = current,
                    averageRatio = average,
                    highestRatio = highest,
                    beatRatios = if (checkpoints.isNotEmpty()) checkpoints.takeLast(6) else listOf(current)
                )
            }
        }
    }
}

@Composable
fun ProfitRatioEcgCard(
    state: VyaparUiState.Success,
    modifier: Modifier = Modifier
) {
    val stats = remember(
        state.transactions,
        state.totalSaleAll,
        state.totalPurchaseAll,
        state.totalExpenseAll,
        state.totalOtherIncomeAll,
        state.netProfitAll
    ) {
        ProfitRatioStats.compute(state)
    }

    val ecgColor = if (stats.currentRatio < 0.0) PayRed else Color(0xFF00C853)
    val monitorGlow = if (stats.currentRatio < 0.0) Color(0xFFFF5252) else Color(0xFF00E676)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ecgColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("profit_ratio_ecg_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ecgColor.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShowChart,
                            contentDescription = "Profit Ratio ECG",
                            tint = ecgColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Profit Ratio",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Live Profit Report Pulse",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                }

                Surface(
                    color = ecgColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.8.dp, ecgColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ecgColor)
                        )
                        Text(
                            text = "ECG",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ecgColor,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0A1410))
                    .border(1.dp, monitorGlow.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            ) {
                EcgHeartbeatCanvas(
                    stats = stats,
                    lineColor = monitorGlow,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfitRatioMetricColumn(
                    label = "Current",
                    ratio = stats.currentRatio,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                )

                ProfitRatioMetricColumn(
                    label = "Average",
                    ratio = stats.averageRatio,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                )

                ProfitRatioMetricColumn(
                    label = "Highest",
                    ratio = stats.highestRatio,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfitRatioMetricColumn(
    label: String,
    ratio: Double,
    modifier: Modifier = Modifier
) {
    val formatted = if (ratio > 0.0) {
        String.format(Locale.US, "+%.1f%%", ratio)
    } else {
        String.format(Locale.US, "%.1f%%", ratio)
    }
    val valueColor = when {
        ratio < 0.0 -> PayRed
        ratio > 0.0 -> ReceiveGreen
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = formatted,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            fontSize = 15.sp
        )
    }
}

@Composable
fun EcgHeartbeatCanvas(
    stats: ProfitRatioStats,
    lineColor: Color = Color(0xFF00E676),
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ecg_pulse_animation")
    val scrollPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scroll_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val midY = h * 0.54f
        val gridColor = lineColor.copy(alpha = 0.09f)

        val gridSpacing = 18.dp.toPx()
        var curX = 0f
        while (curX <= w) {
            drawLine(
                color = gridColor,
                start = Offset(curX, 0f),
                end = Offset(curX, h),
                strokeWidth = 0.7.dp.toPx()
            )
            curX += gridSpacing
        }
        var curY = 0f
        while (curY <= h) {
            drawLine(
                color = gridColor,
                start = Offset(0f, curY),
                end = Offset(w, curY),
                strokeWidth = 0.7.dp.toPx()
            )
            curY += gridSpacing
        }

        val cycles = 3
        val cycleWidth = w / cycles.toFloat()
        val beats = stats.beatRatios.ifEmpty { listOf(stats.currentRatio) }

        fun sampleAmplitudeForCycle(cycleIndex: Int): Float {
            val ratio = beats[(cycleIndex % beats.size + beats.size) % beats.size]
            val absRatio = abs(ratio).coerceIn(0.0, 100.0)
            return if (absRatio == 0.0) 0.42f else (0.55f + (absRatio / 100.0).toFloat() * 0.45f)
        }

        fun ecgYAt(worldX: Float): Float {
            val rawCycleIdx = kotlin.math.floor((worldX / cycleWidth).toDouble()).toInt()
            val norm = ((worldX % cycleWidth) + cycleWidth) % cycleWidth / cycleWidth
            val amp = sampleAmplitudeForCycle(rawCycleIdx)
            val sign = if (stats.currentRatio < 0.0) -1f else 1f

            return when {
                norm < 0.16f -> midY
                norm < 0.26f -> {
                    val p = (norm - 0.16f) / 0.10f
                    midY - sign * (sin(p * Math.PI) * (h * 0.12f * amp)).toFloat()
                }
                norm < 0.34f -> midY
                norm < 0.39f -> {
                    val p = (norm - 0.34f) / 0.05f
                    midY + sign * (sin(p * Math.PI) * (h * 0.10f * amp)).toFloat()
                }
                norm < 0.46f -> {
                    val p = (norm - 0.39f) / 0.07f
                    val spike = if (p < 0.5f) (p / 0.5f) else ((1f - p) / 0.5f)
                    midY - sign * (spike * h * 0.44f * amp)
                }
                norm < 0.52f -> {
                    val p = (norm - 0.46f) / 0.06f
                    val dip = if (p < 0.5f) (p / 0.5f) else ((1f - p) / 0.5f)
                    midY + sign * (dip * h * 0.24f * amp)
                }
                norm < 0.61f -> midY
                norm < 0.77f -> {
                    val p = (norm - 0.61f) / 0.16f
                    midY - sign * (sin(p * Math.PI) * (h * 0.18f * amp)).toFloat()
                }
                else -> midY
            }
        }

        val phaseShiftPx = scrollPhase * cycleWidth
        val ecgPath = Path()
        val totalPoints = 240
        for (i in 0..totalPoints) {
            val px = (i / totalPoints.toFloat()) * w
            val py = ecgYAt(px + phaseShiftPx)
            if (i == 0) ecgPath.moveTo(px, py) else ecgPath.lineTo(px, py)
        }

        drawPath(
            path = ecgPath,
            color = lineColor.copy(alpha = 0.22f),
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = ecgPath,
            color = lineColor.copy(alpha = 0.52f),
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = ecgPath,
            color = lineColor,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val pulseX = (scrollPhase * w)
        val pulseY = ecgYAt(pulseX + phaseShiftPx)
        drawCircle(
            color = lineColor.copy(alpha = 0.30f),
            radius = 9.dp.toPx(),
            center = Offset(pulseX, pulseY)
        )
        drawCircle(
            color = Color.White,
            radius = 2.4.dp.toPx(),
            center = Offset(pulseX, pulseY)
        )
    }
}

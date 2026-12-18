package com.nhom10.splitmate.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nhom10.splitmate.R
import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.ui.components.CategoryPieChart
import com.nhom10.splitmate.ui.components.EmptyState
import com.nhom10.splitmate.ui.components.PieSlice
import com.nhom10.splitmate.ui.theme.ChartColors
import com.nhom10.splitmate.util.CurrencyFormatter
import com.nhom10.splitmate.util.DateUtils

/** Thống kê chi tiêu theo danh mục (biểu đồ tròn) và theo tháng (FR-21, FR-22). */
@Composable
fun StatisticsTab(expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        EmptyState("📊", stringResource(R.string.empty_statistics))
        return
    }
    val total = expenses.sumOf { it.amount }
    val byCategory = remember(expenses) {
        expenses.groupBy { it.category }
            .map { (c, list) -> c to list.sumOf { it.amount } }
            .sortedByDescending { it.second }
    }
    val byMonth = remember(expenses) {
        expenses.groupBy { DateUtils.monthKey(it.expenseDate) }
            .map { (k, list) -> k to list.sumOf { it.amount } }
            .sortedByDescending { it.first }
    }
    val slices = byCategory.mapIndexed { i, (c, v) ->
        PieSlice("${c.emoji} ${c.label}", v, ChartColors[i % ChartColors.size])
    }
    val maxMonth = byMonth.maxOf { it.second }.coerceAtLeast(1)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.stat_by_category), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Box(contentAlignment = Alignment.Center) {
                        CategoryPieChart(slices)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.stat_total), style = MaterialTheme.typography.labelMedium)
                            Text(CurrencyFormatter.format(total), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    slices.forEach { s ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(12.dp).clip(CircleShape).background(s.color))
                            Spacer(Modifier.width(8.dp))
                            Text(s.label, Modifier.weight(1f))
                            Text(
                                "%.1f%%".format(s.value * 100.0 / total),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(CurrencyFormatter.format(s.value), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.stat_by_month), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    byMonth.forEach { (key, value) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(DateUtils.monthKeyLabel(key), Modifier.width(72.dp))
                            LinearProgressIndicator(
                                progress = { value.toFloat() / maxMonth },
                                modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)),
                                drawStopIndicator = {},
                                gapSize = 0.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(CurrencyFormatter.format(value), style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

package com.meucontrole.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meucontrole.app.ui.FinanceViewModel
import com.meucontrole.app.ui.colorFromArgb
import com.meucontrole.app.util.formatBrl
import com.meucontrole.app.util.formatMonthYear
import kotlin.math.max

@Composable
fun ChartsScreen(
    yearMonth: Pair<Int, Int>,
    byCategory: List<FinanceViewModel.CategoryExpense>,
    lastSix: List<FinanceViewModel.MonthBar>,
    monthExpenseTotal: Long
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Gráficos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Text("Despesas de ${formatMonthYear(yearMonth.first, yearMonth.second)} por categoria", style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (byCategory.isEmpty() || monthExpenseTotal <= 0) {
                        Text("Sem despesas neste mês. Adicione uma despesa para ver o gráfico.")
                    } else {
                        DonutChart(byCategory)
                        Spacer(Modifier.height(16.dp))
                        byCategory.forEach { item ->
                            val pct = (item.totalCents * 100.0 / max(1, monthExpenseTotal)).toInt()
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${item.category?.name ?: "Sem categoria"} — $pct%")
                                Text(formatBrl(item.totalCents), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("Receitas x Despesas — últimos 6 meses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    if (lastSix.all { it.income == 0L && it.expense == 0L }) {
                        Text("Sem lançamentos nos últimos 6 meses.")
                    } else {
                        BarChart(lastSix)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Text("■ Receitas", color = Color(0xFF2E9E5B))
                            Text("■ Despesas", color = Color(0xFFE53935))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun DonutChart(data: List<FinanceViewModel.CategoryExpense>) {
    val colors = data.map { it.category?.let { c -> colorFromArgb(c.colorArgb) } ?: Color.Gray }
    val total = data.sumOf { it.totalCents }.toFloat().coerceAtLeast(1f)
    Canvas(modifier = Modifier.size(200.dp)) {
        var startAngle = -90f
        data.forEachIndexed { i, item ->
            val sweep = (item.totalCents.toFloat() / total) * 360f
            drawArc(color = colors[i], startAngle = startAngle, sweepAngle = sweep, useCenter = false, style = Stroke(width = 56f))
            startAngle += sweep
        }
    }
}

@Composable
private fun BarChart(data: List<FinanceViewModel.MonthBar>) {
    val maxValue = data.maxOfOrNull { max(it.income, it.expense) }?.toFloat()?.coerceAtLeast(1f) ?: 1f
    val incomeColor = Color(0xFF2E9E5B)
    val expenseColor = Color(0xFFE53935)
    Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
        val barWidth = size.width / (data.size * 3f)
        data.forEachIndexed { i, item ->
            val xBase = i * (size.width / data.size) + barWidth / 2
            val incomeH = (item.income.toFloat() / maxValue) * (size.height - 30f)
            val expenseH = (item.expense.toFloat() / maxValue) * (size.height - 30f)
            drawRect(color = incomeColor, topLeft = androidx.compose.ui.geometry.Offset(xBase, size.height - 30f - incomeH), size = androidx.compose.ui.geometry.Size(barWidth, incomeH))
            drawRect(color = expenseColor, topLeft = androidx.compose.ui.geometry.Offset(xBase + barWidth + 4f, size.height - 30f - expenseH), size = androidx.compose.ui.geometry.Size(barWidth, expenseH))
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        data.forEach { Text(it.label, style = MaterialTheme.typography.bodyMedium) }
    }
}

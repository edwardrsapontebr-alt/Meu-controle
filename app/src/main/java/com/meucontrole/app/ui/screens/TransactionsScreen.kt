package com.meucontrole.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meucontrole.app.data.CategoryEntity
import com.meucontrole.app.data.TransactionEntity
import com.meucontrole.app.data.TransactionType
import com.meucontrole.app.util.endOfMonth
import com.meucontrole.app.util.formatBrl
import com.meucontrole.app.util.formatDate
import com.meucontrole.app.util.startOfDay
import com.meucontrole.app.util.startOfMonth
import java.util.Calendar

enum class PeriodFilter { ESTE_MES, MES_PASSADO, ULTIMOS_3_MESES, PERSONALIZADO, TODOS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    onEdit: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit
) {
    var period by remember { mutableStateOf(PeriodFilter.ESTE_MES) }
    var typeFilter by remember { mutableStateOf<TransactionType?>(null) }
    var categoryFilter by remember { mutableStateOf<Long?>(null) }
    var customStart by remember { mutableStateOf<Long?>(null) }
    var customEnd by remember { mutableStateOf<Long?>(null) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var catExpanded by remember { mutableStateOf(false) }

    val now = Calendar.getInstance()
    val (start, end) = when (period) {
        PeriodFilter.ESTE_MES -> startOfMonth(now.get(Calendar.YEAR), now.get(Calendar.MONTH)) to endOfMonth(now.get(Calendar.YEAR), now.get(Calendar.MONTH))
        PeriodFilter.MES_PASSADO -> {
            val cal = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
            startOfMonth(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH)) to endOfMonth(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
        }
        PeriodFilter.ULTIMOS_3_MESES -> {
            val cal = Calendar.getInstance().apply { add(Calendar.MONTH, -2) }
            startOfMonth(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH)) to endOfMonth(now.get(Calendar.YEAR), now.get(Calendar.MONTH))
        }
        PeriodFilter.PERSONALIZADO -> (customStart ?: 0L) to (customEnd ?: Long.MAX_VALUE)
        PeriodFilter.TODOS -> 0L to Long.MAX_VALUE
    }

    val filtered = transactions.filter { tx ->
        tx.dateMillis in start..end &&
            (typeFilter == null || tx.type == typeFilter) &&
            (categoryFilter == null || tx.categoryId == categoryFilter)
    }
    val totalIncome = filtered.filter { it.type == TransactionType.RECEITA }.sumOf { it.amountCents }
    val totalExpense = filtered.filter { it.type == TransactionType.DESPESA }.sumOf { it.amountCents }

    if (pickingStart || pickingEnd) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { pickingStart = false; pickingEnd = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        if (pickingStart) customStart = startOfDay(it) else customEnd = startOfDay(it) + 86_399_999
                    }
                    pickingStart = false; pickingEnd = false
                }) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { pickingStart = false; pickingEnd = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Histórico", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = period == PeriodFilter.ESTE_MES, onClick = { period = PeriodFilter.ESTE_MES }, label = { Text("Este mês") })
                FilterChip(selected = period == PeriodFilter.MES_PASSADO, onClick = { period = PeriodFilter.MES_PASSADO }, label = { Text("Mês passado") })
                FilterChip(selected = period == PeriodFilter.TODOS, onClick = { period = PeriodFilter.TODOS }, label = { Text("Todos") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = period == PeriodFilter.ULTIMOS_3_MESES, onClick = { period = PeriodFilter.ULTIMOS_3_MESES }, label = { Text("Últimos 3 meses") })
                FilterChip(selected = period == PeriodFilter.PERSONALIZADO, onClick = { period = PeriodFilter.PERSONALIZADO }, label = { Text("Personalizado") })
            }
            if (period == PeriodFilter.PERSONALIZADO) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { pickingStart = true }) { Text("Início: ${customStart?.let { formatDate(it) } ?: "escolher"}") }
                    TextButton(onClick = { pickingEnd = true }) { Text("Fim: ${customEnd?.let { formatDate(it) } ?: "escolher"}") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = typeFilter == null, onClick = { typeFilter = null }, label = { Text("Todas") })
                FilterChip(selected = typeFilter == TransactionType.RECEITA, onClick = { typeFilter = TransactionType.RECEITA }, label = { Text("Receitas") })
                FilterChip(selected = typeFilter == TransactionType.DESPESA, onClick = { typeFilter = TransactionType.DESPESA }, label = { Text("Despesas") })
            }
            ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                OutlinedTextField(
                    value = categories.firstOrNull { it.id == categoryFilter }?.name ?: "Todas as categorias",
                    onValueChange = {}, readOnly = true, label = { Text("Categoria") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    DropdownMenuItem(text = { Text("Todas as categorias") }, onClick = { categoryFilter = null; catExpanded = false })
                    categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat.name) }, onClick = { categoryFilter = cat.id; catExpanded = false })
                    }
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Receitas no período: ${formatBrl(totalIncome)}")
                    Text("Despesas no período: ${formatBrl(totalExpense)}")
                    Text("Resultado: ${formatBrl(totalIncome - totalExpense)}", fontWeight = FontWeight.Bold)
                    Text("${filtered.size} lançamento(s)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("Nenhuma transação neste filtro. Ajuste o período, o tipo ou a categoria.", modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                TransactionRow(tx, categories, onEdit, onDelete)
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

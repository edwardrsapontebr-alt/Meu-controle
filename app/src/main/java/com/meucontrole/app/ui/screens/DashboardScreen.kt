package com.meucontrole.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meucontrole.app.data.CategoryEntity
import com.meucontrole.app.data.TransactionEntity
import com.meucontrole.app.data.TransactionType
import com.meucontrole.app.ui.FinanceViewModel
import com.meucontrole.app.ui.colorFromArgb
import com.meucontrole.app.ui.iconFor
import com.meucontrole.app.util.formatBrl
import com.meucontrole.app.util.formatDate
import com.meucontrole.app.util.formatMonthYear
import com.meucontrole.app.ui.theme.ExpenseRed
import com.meucontrole.app.ui.theme.IncomeGreen

@Composable
fun DashboardScreen(
    viewModel: FinanceViewModel,
    balanceCents: Long,
    summary: FinanceViewModel.MonthSummary,
    yearMonth: Pair<Int, Int>,
    categories: List<CategoryEntity>,
    recent: List<TransactionEntity>,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MEU CONTROLE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Suas finanças em um só lugar", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Alternar tema claro/escuro")
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = { viewModel.previousMonth() }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Mês anterior", tint = Color.White)
                        }
                        Text(formatMonthYear(yearMonth.first, yearMonth.second), color = Color.White, style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { viewModel.nextMonth() }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Próximo mês", tint = Color.White)
                        }
                    }
                    Text("Saldo atual", color = Color.White.copy(alpha = 0.85f))
                    Text(formatBrl(balanceCents), color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(" Receitas do mês", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(formatBrl(summary.income), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(" Despesas do mês", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(formatBrl(summary.expense), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Resultado do mês: ${formatBrl(summary.balance)}  •  ${summary.count} lançamento(s)",
                        color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        item {
            Text("Transações recentes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (recent.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Nenhuma transação ainda. Toque no botão + para adicionar sua primeira receita ou despesa.",
                        modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(recent.take(8), key = { it.id }) { tx ->
                TransactionRow(tx, categories, onEditTransaction, onDeleteTransaction)
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun TransactionRow(
    tx: TransactionEntity,
    categories: List<CategoryEntity>,
    onEdit: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit
) {
    val cat = categories.firstOrNull { it.id == tx.categoryId }
    val isIncome = tx.type == TransactionType.RECEITA
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                        .background((cat?.let { colorFromArgb(it.colorArgb) } ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconFor(cat?.iconKey ?: "category"), contentDescription = null, tint = cat?.let { colorFromArgb(it.colorArgb) } ?: MaterialTheme.colorScheme.primary)
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text(tx.description, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("${cat?.name ?: "Sem categoria"} • ${formatDate(tx.dateMillis)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    (if (isIncome) "+ " else "- ") + formatBrl(tx.amountCents),
                    color = if (isIncome) IncomeGreen else ExpenseRed,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    TextButtonSmall("Editar") { onEdit(tx) }
                    TextButtonSmall("Excluir") { onDelete(tx) }
                }
            }
        }
    }
}

@Composable
private fun TextButtonSmall(text: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

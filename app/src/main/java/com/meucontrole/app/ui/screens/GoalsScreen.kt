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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.meucontrole.app.data.GoalEntity
import com.meucontrole.app.util.formatBrl
import com.meucontrole.app.util.parseBrlToCents
import kotlin.math.min

@Composable
fun GoalsScreen(
    goals: List<GoalEntity>,
    onSaveGoal: (GoalEntity) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onAddAmount: (GoalEntity, Long) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<GoalEntity?>(null) }
    var aportePara by remember { mutableStateOf<GoalEntity?>(null) }

    if (showForm || editing != null) {
        GoalFormDialog(
            existing = editing,
            onDismiss = { showForm = false; editing = null },
            onSave = { onSaveGoal(it); showForm = false; editing = null }
        )
    }
    aportePara?.let { goal ->
        AddAmountDialog(goal = goal, onDismiss = { aportePara = null }, onConfirm = { cents ->
            onAddAmount(goal, cents); aportePara = null
        })
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Metas financeiras", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Button(onClick = { editing = null; showForm = true }) { Text("Nova meta") }
            }
            Text("Defina um objetivo, acompanhe o progresso e registre aportes.", style = MaterialTheme.typography.bodyMedium)
        }
        if (goals.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("Nenhuma meta ainda. Crie uma meta, por exemplo: Reserva de emergência — R$ 5.000,00.", modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                val progress = if (goal.targetCents > 0) min(1f, goal.savedCents.toFloat() / goal.targetCents) else 0f
                val done = goal.savedCents >= goal.targetCents
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(goal.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Text("Guardado: ${formatBrl(goal.savedCents)} de ${formatBrl(goal.targetCents)}")
                        Text(if (done) "Meta atingida! Parabéns." else "Faltam ${formatBrl((goal.targetCents - goal.savedCents).coerceAtLeast(0))}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { aportePara = goal }) { Text("Adicionar valor") }
                            TextButton(onClick = { editing = goal }) { Text("Editar") }
                            TextButton(onClick = { onDeleteGoal(goal) }) { Text("Excluir") }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun GoalFormDialog(existing: GoalEntity?, onDismiss: () -> Unit, onSave: (GoalEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var targetText by remember {
        mutableStateOf(existing?.let { "%.2f".format(it.targetCents / 100.0).replace(".", ",") } ?: "")
    }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nova meta" else "Editar meta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da meta") }, placeholder = { Text("Ex.: Reserva de emergência") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetText, onValueChange = { targetText = it }, label = { Text("Valor objetivo (R$)") }, placeholder = { Text("0,00") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val target = parseBrlToCents(targetText)
                when {
                    name.isBlank() -> error = "Informe o nome da meta."
                    target == null || target <= 0 -> error = "Informe um valor objetivo válido."
                    else -> onSave(GoalEntity(id = existing?.id ?: 0, name = name.trim(), targetCents = target, savedCents = existing?.savedCents ?: 0))
                }
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun AddAmountDialog(goal: GoalEntity, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar valor — ${goal.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Valor do aporte (R$)") }, placeholder = { Text("0,00") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cents = parseBrlToCents(text)
                if (cents == null || cents <= 0) error = "Informe um valor válido." else onConfirm(cents)
            }) { Text("Adicionar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

package com.meucontrole.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.meucontrole.app.data.CategoryEntity
import com.meucontrole.app.data.TransactionEntity
import com.meucontrole.app.data.TransactionType
import com.meucontrole.app.util.formatDate
import com.meucontrole.app.util.parseBrlToCents
import com.meucontrole.app.util.startOfDay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormDialog(
    existing: TransactionEntity?,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var amountText by remember {
        mutableStateOf(existing?.let { "%.2f".format(it.amountCents / 100.0).replace(".", ",") } ?: "")
    }
    var type by remember { mutableStateOf(existing?.type ?: TransactionType.DESPESA) }
    var categoryId by remember {
        mutableStateOf(existing?.categoryId ?: categories.firstOrNull { it.isExpense == (type == TransactionType.DESPESA) }?.id)
    }
    var dateMillis by remember { mutableStateOf(existing?.dateMillis ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val visibleCategories = categories.filter { it.isExpense == (type == TransactionType.DESPESA) }
    val selectedCategory = categories.firstOrNull { it.id == categoryId } ?: visibleCategories.firstOrNull()
    if (selectedCategory != null && categoryId != selectedCategory.id && !visibleCategories.any { it.id == categoryId }) {
        categoryId = selectedCategory.id
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dateMillis = startOfDay(it) }
                    showDatePicker = false
                }) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nova transação" else "Editar transação") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.DESPESA,
                        onClick = { type = TransactionType.DESPESA },
                        label = { Text("Despesa") }
                    )
                    FilterChip(
                        selected = type == TransactionType.RECEITA,
                        onClick = { type = TransactionType.RECEITA },
                        label = { Text("Receita") }
                    )
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Valor (R$)") },
                    placeholder = { Text("0,00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição") },
                    placeholder = { Text("Ex.: Supermercado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Sem categoria",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoria") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        visibleCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = { categoryId = cat.id; expanded = false }
                            )
                        }
                        if (visibleCategories.isEmpty()) {
                            DropdownMenuItem(text = { Text("Crie uma categoria primeiro") }, onClick = { expanded = false })
                        }
                    }
                }
                Row {
                    TextButton(onClick = { showDatePicker = true }) {
                        Text("Data: ${formatDate(dateMillis)}  (alterar)")
                    }
                }
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cents = parseBrlToCents(amountText)
                when {
                    cents == null || cents <= 0 -> error = "Informe um valor válido maior que zero."
                    description.isBlank() -> error = "Informe uma descrição."
                    selectedCategory == null -> error = "Escolha uma categoria."
                    else -> onSave(
                        TransactionEntity(
                            id = existing?.id ?: 0,
                            description = description.trim(),
                            amountCents = cents,
                            type = type,
                            categoryId = selectedCategory.id,
                            dateMillis = startOfDay(dateMillis),
                            createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                        )
                    )
                }
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

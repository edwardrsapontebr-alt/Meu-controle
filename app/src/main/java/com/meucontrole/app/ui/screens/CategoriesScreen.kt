package com.meucontrole.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meucontrole.app.data.CategoryEntity
import com.meucontrole.app.ui.CategoryColorOptions
import com.meucontrole.app.ui.CategoryIconOptions
import com.meucontrole.app.ui.colorFromArgb
import com.meucontrole.app.ui.iconFor

@Composable
fun CategoriesScreen(
    categories: List<CategoryEntity>,
    onSave: (CategoryEntity) -> Unit,
    onDelete: (CategoryEntity) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CategoryEntity?>(null) }
    var showExpenses by remember { mutableStateOf(true) }

    if (showForm || editing != null) {
        CategoryFormDialog(existing = editing, onDismiss = { showForm = false; editing = null }, onSave = { onSave(it); showForm = false; editing = null })
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Categorias", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Button(onClick = { editing = null; showForm = true }) { Text("Nova") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = showExpenses, onClick = { showExpenses = true }, label = { Text("Despesas") })
                FilterChip(selected = !showExpenses, onClick = { showExpenses = false }, label = { Text("Receitas") })
            }
        }
        val visible = categories.filter { it.isExpense == showExpenses }
        if (visible.isEmpty()) {
            item { Card(modifier = Modifier.fillMaxWidth()) { Text("Nenhuma categoria aqui. Toque em Nova para criar uma.", modifier = Modifier.padding(16.dp)) } }
        } else {
            items(visible, key = { it.id }) { cat ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(colorFromArgb(cat.colorArgb).copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                                Icon(iconFor(cat.iconKey), contentDescription = null, tint = colorFromArgb(cat.colorArgb))
                            }
                            Text(cat.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
                        }
                        Row {
                            TextButton(onClick = { editing = cat }) { Text("Editar") }
                            TextButton(onClick = { onDelete(cat) }) { Text("Excluir") }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun CategoryFormDialog(existing: CategoryEntity?, onDismiss: () -> Unit, onSave: (CategoryEntity) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var isExpense by remember { mutableStateOf(existing?.isExpense ?: true) }
    var iconKey by remember { mutableStateOf(existing?.iconKey ?: "category") }
    var colorArgb by remember { mutableStateOf(existing?.colorArgb ?: 0xFF2E7D32) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Nova categoria" else "Editar categoria") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isExpense, onClick = { isExpense = true }, label = { Text("Despesa") })
                    FilterChip(selected = !isExpense, onClick = { isExpense = false }, label = { Text("Receita") })
                }
                Text("Ícone", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryIconOptions.entries.take(5).forEach { (key, icon) ->
                        IconButton(onClick = { iconKey = key }) {
                            Icon(icon, contentDescription = key, tint = if (iconKey == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryIconOptions.entries.drop(5).forEach { (key, icon) ->
                        IconButton(onClick = { iconKey = key }) {
                            Icon(icon, contentDescription = key, tint = if (iconKey == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Text("Cor", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryColorOptions.take(6).forEach { argb ->
                        IconButton(onClick = { colorArgb = argb }) {
                            Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(14.dp)).background(colorFromArgb(argb)))
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank()) error = "Informe o nome da categoria."
                else onSave(CategoryEntity(id = existing?.id ?: 0, name = name.trim(), iconKey = iconKey, colorArgb = colorArgb, isExpense = isExpense, isDefault = existing?.isDefault ?: false))
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

package com.meucontrole.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType { RECEITA, DESPESA }

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val description: String,
    /** Valor em centavos (ex.: R$ 10,50 = 1050). Evita erro de ponto flutuante. */
    val amountCents: Long,
    val type: TransactionType,
    val categoryId: Long,
    /** Epoch millis, início do dia da transação. */
    val dateMillis: Long,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Nome do ícone Material (ex.: "restaurant", "directions_car"). Ver CategoryIcons. */
    val iconKey: String,
    /** Cor em ARGB, ex.: 0xFF4CAF50 */
    val colorArgb: Long,
    val isExpense: Boolean,
    val isDefault: Boolean = false
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetCents: Long,
    /** Valor já guardado, em centavos. */
    val savedCents: Long = 0,
    val deadlineMillis: Long? = null,
    val colorArgb: Long = 0xFF2E7D32,
    val createdAtMillis: Long = System.currentTimeMillis()
)

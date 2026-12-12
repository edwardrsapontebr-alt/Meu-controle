package com.meucontrole.app.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.meucontrole.app.data.CategoryEntity
import com.meucontrole.app.data.FinanceRepository
import com.meucontrole.app.data.GoalEntity
import com.meucontrole.app.data.TransactionEntity
import com.meucontrole.app.data.TransactionType
import com.meucontrole.app.util.endOfMonth
import com.meucontrole.app.util.startOfMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class FinanceViewModel(app: Application, private val repo: FinanceRepository) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("meu_controle_prefs", Context.MODE_PRIVATE)

    private val _darkTheme = MutableStateFlow(prefs.getBoolean("dark_theme", false))
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    fun toggleTheme() {
        val next = !_darkTheme.value
        _darkTheme.value = next
        prefs.edit().putBoolean("dark_theme", next).apply()
    }

    // Mês selecionado no Dashboard / Gráficos
    private val _yearMonth = MutableStateFlow(
        Calendar.getInstance().let { it.get(Calendar.YEAR) to it.get(Calendar.MONTH) }
    )
    val yearMonth: StateFlow<Pair<Int, Int>> = _yearMonth.asStateFlow()

    fun previousMonth() { shiftMonth(-1) }
    fun nextMonth() { shiftMonth(1) }
    fun goToCurrentMonth() {
        _yearMonth.value = Calendar.getInstance().let { it.get(Calendar.YEAR) to it.get(Calendar.MONTH) }
    }
    private fun shiftMonth(delta: Int) {
        val (y, m) = _yearMonth.value
        val cal = Calendar.getInstance().apply { set(y, m, 1); add(Calendar.MONTH, delta) }
        _yearMonth.value = cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    val categories: StateFlow<List<CategoryEntity>> =
        repo.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val goals: StateFlow<List<GoalEntity>> =
        repo.goals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allTransactions: StateFlow<List<TransactionEntity>> =
        repo.transactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Saldo total = todas as receitas - todas as despesas (histórico completo). */
    val balanceCents: StateFlow<Long> = combine(repo.totalIncome(), repo.totalExpense()) { inc, exp -> inc - exp }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    data class MonthSummary(val income: Long, val expense: Long, val balance: Long, val count: Int)

    val monthSummary: StateFlow<MonthSummary> = combine(
        _yearMonth,
        repo.transactions
    ) { ym, all ->
        val start = startOfMonth(ym.first, ym.second)
        val end = endOfMonth(ym.first, ym.second)
        val inMonth = all.filter { it.dateMillis in start..end }
        val inc = inMonth.filter { it.type == TransactionType.RECEITA }.sumOf { it.amountCents }
        val exp = inMonth.filter { it.type == TransactionType.DESPESA }.sumOf { it.amountCents }
        MonthSummary(inc, exp, inc - exp, inMonth.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MonthSummary(0, 0, 0, 0))

    /** Despesas do mês por categoria, para o gráfico de rosca. */
    data class CategoryExpense(val category: CategoryEntity?, val totalCents: Long)
    val monthExpenseByCategory: StateFlow<List<CategoryExpense>> = combine(
        _yearMonth, repo.transactions, repo.categories
    ) { ym, all, cats ->
        val start = startOfMonth(ym.first, ym.second)
        val end = endOfMonth(ym.first, ym.second)
        all.filter { it.type == TransactionType.DESPESA && it.dateMillis in start..end }
            .groupBy { it.categoryId }
            .map { (catId, list) ->
                CategoryExpense(cats.firstOrNull { it.id == catId }, list.sumOf { it.amountCents })
            }.sortedByDescending { it.totalCents }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Últimos 6 meses: receitas x despesas, para o gráfico de barras. */
    data class MonthBar(val label: String, val income: Long, val expense: Long)
    val lastSixMonths: StateFlow<List<MonthBar>> = repo.transactions
        .let { flow ->
            flow.map { all: List<TransactionEntity> ->
                val now = Calendar.getInstance()
                (5 downTo 0).map { back ->
                    val cal = Calendar.getInstance().apply {
                        set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), 1)
                        add(Calendar.MONTH, -back)
                    }
                    val y = cal.get(Calendar.YEAR); val m = cal.get(Calendar.MONTH)
                    val start = startOfMonth(y, m); val end = endOfMonth(y, m)
                    val inMonth = all.filter { it.dateMillis in start..end }
                    val short = arrayOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")[m]
                    MonthBar(
                        short,
                        inMonth.filter { it.type == TransactionType.RECEITA }.sumOf { it.amountCents },
                        inMonth.filter { it.type == TransactionType.DESPESA }.sumOf { it.amountCents }
                    )
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _snackbar = MutableStateFlow<String?>(null)
    val snackbar: StateFlow<String?> = _snackbar.asStateFlow()
    fun consumeSnackbar() { _snackbar.value = null }
    private fun notify(msg: String) { _snackbar.value = msg }

    init {
        viewModelScope.launch { repo.seedDefaultCategoriesIfEmpty() }
    }

    // ---- Transações ----
    fun saveTransaction(t: TransactionEntity) = viewModelScope.launch {
        repo.saveTransaction(t)
        notify(if (t.id == 0L) "Transação adicionada" else "Transação atualizada")
    }
    fun deleteTransaction(t: TransactionEntity) = viewModelScope.launch {
        repo.deleteTransaction(t)
        notify("Transação excluída")
    }

    // ---- Categorias ----
    fun saveCategory(c: CategoryEntity) = viewModelScope.launch {
        repo.saveCategory(c)
        notify(if (c.id == 0L) "Categoria criada" else "Categoria atualizada")
    }
    fun deleteCategory(c: CategoryEntity) = viewModelScope.launch {
        val used = repo.categoryUsageCount(c.id)
        if (used > 0) {
            notify("Categoria em uso por $used transação(ões) — não é possível excluir")
        } else {
            repo.deleteCategory(c)
            notify("Categoria excluída")
        }
    }

    // ---- Metas ----
    fun saveGoal(g: GoalEntity) = viewModelScope.launch {
        repo.saveGoal(g)
        notify(if (g.id == 0L) "Meta criada" else "Meta atualizada")
    }
    fun deleteGoal(g: GoalEntity) = viewModelScope.launch {
        repo.deleteGoal(g)
        notify("Meta excluída")
    }
    /** Soma um aporte à meta (valor guardado). */
    fun addToGoal(goal: GoalEntity, amountCents: Long) = viewModelScope.launch {
        repo.saveGoal(goal.copy(savedCents = goal.savedCents + amountCents))
        notify("Aporte registrado na meta ${goal.name}")
    }
}

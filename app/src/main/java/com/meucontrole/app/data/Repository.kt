package com.meucontrole.app.data

import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val db: AppDatabase) {
    val transactions: Flow<List<TransactionEntity>> = db.transactionDao().observeAll()
    val categories: Flow<List<CategoryEntity>> = db.categoryDao().observeAll()
    val goals: Flow<List<GoalEntity>> = db.goalDao().observeAll()

    fun transactionsBetween(start: Long, end: Long) =
        db.transactionDao().observeBetween(start, end)
    fun incomeBetween(start: Long, end: Long) =
        db.transactionDao().observeSumByTypeBetween(TransactionType.RECEITA, start, end)
    fun expenseBetween(start: Long, end: Long) =
        db.transactionDao().observeSumByTypeBetween(TransactionType.DESPESA, start, end)
    fun totalIncome() = db.transactionDao().observeSumByType(TransactionType.RECEITA)
    fun totalExpense() = db.transactionDao().observeSumByType(TransactionType.DESPESA)
    fun expenseByCategory(start: Long, end: Long) =
        db.transactionDao().observeExpenseByCategoryBetween(start, end)

    suspend fun saveTransaction(t: TransactionEntity): Long = db.transactionDao().upsert(t)
    suspend fun getTransaction(id: Long) = db.transactionDao().getById(id)
    suspend fun deleteTransaction(t: TransactionEntity) = db.transactionDao().delete(t)

    suspend fun saveCategory(c: CategoryEntity): Long = db.categoryDao().upsert(c)
    suspend fun deleteCategory(c: CategoryEntity) {
        // Não apaga categoria em uso: quem chama verifica antes.
        db.categoryDao().delete(c)
    }
    suspend fun categoryUsageCount(id: Long) = db.categoryDao().transactionCount(id)
    suspend fun getCategory(id: Long) = db.categoryDao().getById(id)

    suspend fun saveGoal(g: GoalEntity): Long = db.goalDao().upsert(g)
    suspend fun deleteGoal(g: GoalEntity) = db.goalDao().delete(g)
    suspend fun getGoal(id: Long) = db.goalDao().getById(id)

    /** Cria as categorias padrão apenas na primeira execução (banco vazio). */
    suspend fun seedDefaultCategoriesIfEmpty() {
        if (db.categoryDao().count() == 0) {
            db.categoryDao().insertAll(DefaultCategories.all)
        }
    }
}

object DefaultCategories {
    val all = listOf(
        CategoryEntity(name = "Alimentação", iconKey = "restaurant", colorArgb = 0xFFEF6C00, isExpense = true, isDefault = true),
        CategoryEntity(name = "Transporte", iconKey = "directions_car", colorArgb = 0xFF1565C0, isExpense = true, isDefault = true),
        CategoryEntity(name = "Moradia", iconKey = "home", colorArgb = 0xFF6A1B9A, isExpense = true, isDefault = true),
        CategoryEntity(name = "Contas", iconKey = "receipt", colorArgb = 0xFF00838F, isExpense = true, isDefault = true),
        CategoryEntity(name = "Saúde", iconKey = "favorite", colorArgb = 0xFFC62828, isExpense = true, isDefault = true),
        CategoryEntity(name = "Lazer", iconKey = "movie", colorArgb = 0xFF558B2F, isExpense = true, isDefault = true),
        CategoryEntity(name = "Compras", iconKey = "shopping_bag", colorArgb = 0xFFAD1457, isExpense = true, isDefault = true),
        CategoryEntity(name = "Salário", iconKey = "work", colorArgb = 0xFF2E7D32, isExpense = false, isDefault = true),
        CategoryEntity(name = "Freelance", iconKey = "laptop", colorArgb = 0xFF0277BD, isExpense = false, isDefault = true),
        CategoryEntity(name = "Outros", iconKey = "category", colorArgb = 0xFF616161, isExpense = true, isDefault = true)
    )
}

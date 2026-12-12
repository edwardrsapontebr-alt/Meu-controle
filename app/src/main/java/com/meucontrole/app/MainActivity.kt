package com.meucontrole.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.meucontrole.app.data.TransactionEntity
import com.meucontrole.app.ui.FinanceViewModel
import com.meucontrole.app.ui.screens.CategoriesScreen
import com.meucontrole.app.ui.screens.ChartsScreen
import com.meucontrole.app.ui.screens.DashboardScreen
import com.meucontrole.app.ui.screens.GoalsScreen
import com.meucontrole.app.ui.screens.TransactionFormDialog
import com.meucontrole.app.ui.screens.TransactionsScreen
import com.meucontrole.app.ui.theme.MeuControleTheme

sealed class Destination(val route: String, val label: String, val icon: ImageVector) {
    data object Dashboard : Destination("inicio", "Início", Icons.Default.Home)
    data object History : Destination("historico", "Histórico", Icons.Default.History)
    data object Charts : Destination("graficos", "Gráficos", Icons.Default.PieChart)
    data object Goals : Destination("metas", "Metas", Icons.Default.Flag)
    data object Categories : Destination("categorias", "Categorias", Icons.Default.Category)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as MeuControleApp
        val viewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    FinanceViewModel(application, app.repository) as T
            }
        )[FinanceViewModel::class.java]
        setContent { MeuControleAppContent(viewModel) }
    }
}

@Composable
fun MeuControleAppContent(viewModel: FinanceViewModel) {
    val darkTheme by viewModel.darkTheme.collectAsState()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage by viewModel.snackbar.collectAsState()
    var showAddForm by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeSnackbar()
        }
    }

    val balance by viewModel.balanceCents.collectAsState()
    val summary by viewModel.monthSummary.collectAsState()
    val yearMonth by viewModel.yearMonth.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val byCategory by viewModel.monthExpenseByCategory.collectAsState()
    val lastSix by viewModel.lastSixMonths.collectAsState()

    val destinations = listOf(
        Destination.Dashboard, Destination.History, Destination.Charts,
        Destination.Goals, Destination.Categories
    )

    MeuControleTheme(darkTheme = darkTheme) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(onClick = { editingTransaction = null; showAddForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar transação")
                }
            },
            bottomBar = {
                NavigationBar {
                    val current by navController.currentBackStackEntryAsState()
                    destinations.forEach { dest ->
                        NavigationBarItem(
                            selected = current?.destination?.route == dest.route,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Destination.Dashboard.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Destination.Dashboard.route) {
                    DashboardScreen(
                        viewModel = viewModel,
                        balanceCents = balance,
                        summary = summary,
                        yearMonth = yearMonth,
                        categories = categories,
                        recent = transactions,
                        darkTheme = darkTheme,
                        onToggleTheme = { viewModel.toggleTheme() },
                        onEditTransaction = { editingTransaction = it },
                        onDeleteTransaction = { viewModel.deleteTransaction(it) }
                    )
                }
                composable(Destination.History.route) {
                    TransactionsScreen(
                        transactions = transactions,
                        categories = categories,
                        onEdit = { editingTransaction = it },
                        onDelete = { viewModel.deleteTransaction(it) }
                    )
                }
                composable(Destination.Charts.route) {
                    ChartsScreen(
                        yearMonth = yearMonth,
                        byCategory = byCategory,
                        lastSix = lastSix,
                        monthExpenseTotal = summary.expense
                    )
                }
                composable(Destination.Goals.route) {
                    GoalsScreen(
                        goals = goals,
                        onSaveGoal = { viewModel.saveGoal(it) },
                        onDeleteGoal = { viewModel.deleteGoal(it) },
                        onAddAmount = { goal, cents -> viewModel.addToGoal(goal, cents) }
                    )
                }
                composable(Destination.Categories.route) {
                    CategoriesScreen(
                        categories = categories,
                        onSave = { viewModel.saveCategory(it) },
                        onDelete = { viewModel.deleteCategory(it) }
                    )
                }
            }
        }

        if (showAddForm || editingTransaction != null) {
            TransactionFormDialog(
                existing = editingTransaction,
                categories = categories,
                onDismiss = { showAddForm = false; editingTransaction = null },
                onSave = {
                    viewModel.saveTransaction(it)
                    showAddForm = false; editingTransaction = null
                }
            )
        }
    }
}

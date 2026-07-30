package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Transaction
import com.example.data.TransactionRepository
import com.example.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TransactionFilter {
    TODAS,
    RECEITAS,
    DESPESAS
}

data class FinancialSummary(
    val saldoTotal: Double = 0.0,
    val totalReceitas: Double = 0.0,
    val totalDespesas: Double = 0.0
)

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    private val _selectedFilter = MutableStateFlow(TransactionFilter.TODAS)
    val selectedFilter: StateFlow<TransactionFilter> = _selectedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val allTransactions: StateFlow<List<Transaction>>

    val summary: StateFlow<FinancialSummary>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TransactionRepository(database.transactionDao())

        // Calculate total summary reactively
        summary = combine(
            repository.totalIncome,
            repository.totalExpense
        ) { income, expense ->
            val inc = income ?: 0.0
            val exp = expense ?: 0.0
            FinancialSummary(
                saldoTotal = inc - exp,
                totalReceitas = inc,
                totalDespesas = exp
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FinancialSummary()
        )

        // Filter transactions reactively
        allTransactions = combine(
            repository.allTransactions,
            _selectedFilter,
            _searchQuery
        ) { list, filter, query ->
            var filtered = when (filter) {
                TransactionFilter.TODAS -> list
                TransactionFilter.RECEITAS -> list.filter { it.tipo == TransactionType.RECEITA }
                TransactionFilter.DESPESAS -> list.filter { it.tipo == TransactionType.DESPESA }
            }
            if (query.isNotBlank()) {
                filtered = filtered.filter {
                    it.titulo.contains(query, ignoreCase = true) ||
                            it.categoria.contains(query, ignoreCase = true)
                }
            }
            filtered
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed sample data if DB is empty on first startup
        viewModelScope.launch {
            val currentList = repository.allTransactions.first()
            if (currentList.isEmpty()) {
                seedInitialData()
            }
        }
    }

    fun setFilter(filter: TransactionFilter) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addTransaction(
        titulo: String,
        valor: Double,
        tipo: TransactionType,
        categoria: String,
        observacao: String = ""
    ) {
        if (titulo.isBlank() || valor <= 0) return

        viewModelScope.launch {
            val newTransaction = Transaction(
                titulo = titulo.trim(),
                valor = valor,
                tipo = tipo,
                categoria = categoria.ifBlank { "Outros" },
                observacao = observacao.trim(),
                dataTimestamp = System.currentTimeMillis()
            )
            repository.insert(newTransaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    private suspend fun seedInitialData() {
        val now = System.currentTimeMillis()
        val dayMs = 86400000L

        repository.insert(
            Transaction(
                titulo = "Salário Mensal",
                valor = 4500.00,
                tipo = TransactionType.RECEITA,
                categoria = "Salário",
                dataTimestamp = now - (dayMs * 2),
                observacao = "Pagamento da empresa"
            )
        )
        repository.insert(
            Transaction(
                titulo = "Supermercado",
                valor = 380.50,
                tipo = TransactionType.DESPESA,
                categoria = "Alimentação",
                dataTimestamp = now - (dayMs * 1),
                observacao = "Compras da semana"
            )
        )
        repository.insert(
            Transaction(
                titulo = "Conta de Luz",
                valor = 145.20,
                tipo = TransactionType.DESPESA,
                categoria = "Moradia",
                dataTimestamp = now,
                observacao = "Enel mensal"
            )
        )
        repository.insert(
            Transaction(
                titulo = "Projeto Freelance",
                valor = 800.00,
                tipo = TransactionType.RECEITA,
                categoria = "Freelance",
                dataTimestamp = now - (dayMs * 3),
                observacao = "Desenvolvimento de aplicativo"
            )
        )
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
                return TransactionViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

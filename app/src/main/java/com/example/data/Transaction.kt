package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    RECEITA, // Income
    DESPESA  // Expense
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val titulo: String,
    val valor: Double,
    val tipo: TransactionType,
    val categoria: String,
    val dataTimestamp: Long = System.currentTimeMillis(),
    val observacao: String = ""
)

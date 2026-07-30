package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY dataTimestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE tipo = :tipo ORDER BY dataTimestamp DESC")
    fun getTransactionsByType(tipo: TransactionType): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    @Query("SELECT SUM(valor) FROM transactions WHERE tipo = 'RECEITA'")
    fun getTotalIncome(): Flow<Double?>

    @Query("SELECT SUM(valor) FROM transactions WHERE tipo = 'DESPESA'")
    fun getTotalExpense(): Flow<Double?>
}

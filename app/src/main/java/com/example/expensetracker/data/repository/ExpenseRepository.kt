package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.ExpenseDao
import com.example.expensetracker.data.local.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import kotlin.math.exp

class ExpenseRepository(private val expenseDao: ExpenseDao) {

    // Exponemos el flujo de datos de la base de datos
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.obtenerTodos()

    val totalGeneral: Flow<Double?> = expenseDao.totalGeneral()

    fun totalPorCategoria(categoria: String): Flow<Double?> {
        return expenseDao.totalPorCategoria(categoria)
    }

    // Función para insertar un gasto, llamando al DAO
    suspend fun insert(expense: ExpenseEntity) {
        expenseDao.insertar(expense)
    }

    suspend fun actualizar(expense: ExpenseEntity) {
        expenseDao.actualizar(expense)
    }


    // Función para eliminar un gasto
    suspend fun delete(expense: ExpenseEntity) {
        expenseDao.eliminar(expense)
    }
}
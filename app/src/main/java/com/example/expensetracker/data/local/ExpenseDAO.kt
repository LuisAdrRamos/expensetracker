package com.example.expensetracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    // Obtiene todos los gastos ordenados por fecha (del más reciente al más antiguo)
    // Devuelve un Flow para que la lista se actualice sola si hay cambios
    @Query("SELECT * FROM gastos ORDER BY fecha DESC")
    fun obtenerTodos(): Flow<List<ExpenseEntity>>

    @Query(value = "SELECT sum(monto) from gastos where categoria = :categoria")
    fun totalPorCategoria(categoria: String): Flow<Double>

    @Query(value = "SELECT sum(monto) from gastos")
    fun totalGeneral(): Flow<Double>

    // Inserta un nuevo gasto. Si hay conflicto (mismo ID), lo reemplaza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(gasto: ExpenseEntity)

    @Update
    suspend fun actualizar(gasto: ExpenseEntity)

    // Elimina un gasto específico
    @Delete
    suspend fun eliminar(gasto: ExpenseEntity)
}

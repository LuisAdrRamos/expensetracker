package com.example.expensetracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gastos")

data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) // El ID se genera solo (1, 2, 3...)
    val id: Int = 0,
    val monto: Double,
    val descripcion: String,
    val categoria: String,
    val fecha: Long = System.currentTimeMillis() // Guarda la fecha/hora actual automáticamente
)
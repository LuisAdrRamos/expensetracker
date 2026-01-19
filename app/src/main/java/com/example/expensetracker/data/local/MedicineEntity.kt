package com.example.expensetracker.data.local // O tu nuevo paquete

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicamentos")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val dosis: String, // Ej: "500mg", "1 pastilla"
    val hora: Int,     // Formato 24h (ej: 14)
    val minuto: Int    // (ej: 30)
)
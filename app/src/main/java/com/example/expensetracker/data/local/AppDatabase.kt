package com.example.expensetracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Definimos las tablas (entities) y la versión de la base de datos
@Database(
    entities = [
        ExpenseEntity::class,
        MedicineEntity::class
    ],
    version = 2,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {

    // Función abstracta para obtener el DAO
    abstract fun expenseDao(): ExpenseDao
    abstract fun medicineDao(): MedicineDao

    companion object {
        // Volatile asegura que todos los hilos vean la versión más reciente de la instancia
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // Si la instancia ya existe, la retornamos
            return INSTANCE ?: synchronized(this) {
                // Si no existe, creamos la base de datos
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_database" // Nombre del archivo de la BD en el celular
                )
                    .fallbackToDestructiveMigration() // En desarrollo: si cambias la tabla, borra todo y empieza de cero
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
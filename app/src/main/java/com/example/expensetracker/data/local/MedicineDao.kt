package com.example.expensetracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    // Ordenamos por hora para que salgan en orden de toma (mañana -> noche)
    @Query("SELECT * FROM medicamentos ORDER BY hora ASC, minuto ASC")
    fun getAll(): Flow<List<MedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: MedicineEntity): Long // <--- Retorna el ID generado

    @Delete
    suspend fun delete(medicine: MedicineEntity)
}
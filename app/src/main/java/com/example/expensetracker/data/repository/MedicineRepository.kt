package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.MedicineDao
import com.example.expensetracker.data.local.MedicineEntity
import kotlinx.coroutines.flow.Flow

class MedicineRepository(private val dao: MedicineDao) {

    // Exponemos la lista ordenada
    val allMedicines: Flow<List<MedicineEntity>> = dao.getAll()

    // Insertar retorna el ID para poder programar la alarma con ese número
    suspend fun insert(medicine: MedicineEntity): Long {
        return dao.insert(medicine)
    }

    suspend fun delete(medicine: MedicineEntity) {
        dao.delete(medicine)
    }
}
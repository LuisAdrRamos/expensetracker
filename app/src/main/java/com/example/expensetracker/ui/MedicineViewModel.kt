package com.example.expensetracker.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.alarm.MedicineScheduler
import com.example.expensetracker.data.local.MedicineEntity
import com.example.expensetracker.data.repository.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicineViewModel(
    private val repository: MedicineRepository,
    private val context: Context
) : ViewModel() {

    // --- 1. ESTADOS DE LA LISTA (Flows) ---
    // Escuchamos la base de datos para mostrar la lista en pantalla
    val medicinas: StateFlow<List<MedicineEntity>> = repository.allMedicines
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- 2. ESTADOS DEL FORMULARIO (Variables que faltaban) ---
    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _dosis = MutableStateFlow("")
    val dosis: StateFlow<String> = _dosis.asStateFlow()

    // Hora y minuto por defecto (ej: 8:00 AM)
    private val _hora = MutableStateFlow(8)
    val hora: StateFlow<Int> = _hora.asStateFlow()

    private val _minuto = MutableStateFlow(0)
    val minuto: StateFlow<Int> = _minuto.asStateFlow()

    // --- 3. FUNCIONES SETTERS (Para que la UI actualice los valores) ---
    fun onNombreChange(nuevo: String) { _nombre.value = nuevo }
    fun onDosisChange(nuevo: String) { _dosis.value = nuevo }
    fun onHoraChange(h: Int, m: Int) {
        _hora.value = h
        _minuto.value = m
    }

    // --- 4. LÓGICA PRINCIPAL (Guardar y Programar Alarma) ---
    fun guardarMedicina() {
        // Validamos que no esté vacío
        if (_nombre.value.isBlank()) return

        viewModelScope.launch {
            val nuevaMedicina = MedicineEntity(
                nombre = _nombre.value,
                dosis = _dosis.value,
                hora = _hora.value,
                minuto = _minuto.value
            )

            // A. Guardar en BD y obtener el ID generado
            val id = repository.insert(nuevaMedicina)

            // B. Programar Alarma usando ese ID
            // Creamos una copia del objeto pero con el ID real que nos dio la BD
            val medicinaConId = nuevaMedicina.copy(id = id.toInt())
            MedicineScheduler.programarAlarma(context, medicinaConId)

            limpiarFormulario()
        }
    }

    fun eliminarMedicina(medicina: MedicineEntity) {
        viewModelScope.launch {
            // A. Cancelar Alarma primero
            MedicineScheduler.cancelarAlarma(context, medicina)

            // B. Borrar de BD
            repository.delete(medicina)
        }
    }

    // --- 5. LIMPIEZA ---
    private fun limpiarFormulario() {
        _nombre.value = ""
        _dosis.value = ""
        _hora.value = 8
        _minuto.value = 0
    }
}

// --- FACTORY (Necesaria para pasarle argumentos al ViewModel) ---
class MedicineViewModelFactory(
    private val repository: MedicineRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MedicineViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
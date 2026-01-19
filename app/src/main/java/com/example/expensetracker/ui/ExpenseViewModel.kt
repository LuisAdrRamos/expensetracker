package com.example.expensetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.local.ExpenseEntity
import com.example.expensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    // 1. Lista de gastos (Conectada a la BD)
    val expenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 2. Total gastado (NUEVO: Esto faltaba y causaba el error en la UI)
    val totalGastado: StateFlow<Double> = repository.totalGeneral
        .map { it ?: 0.0 } // Si es null, devuelve 0.0
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    // 3. Estados del formulario
    private val _monto = MutableStateFlow("")
    val monto: StateFlow<String> = _monto.asStateFlow()

    private val _descripcion = MutableStateFlow("")
    val descripcion: StateFlow<String> = _descripcion.asStateFlow()

    private val _categoria = MutableStateFlow("Comida")
    val categoria: StateFlow<String> = _categoria.asStateFlow()

    // 4. Funciones de actualización (Inputs)
    fun onMontoChange(newMonto: String) { _monto.value = newMonto }
    fun onDescripcionChange(newDesc: String) { _descripcion.value = newDesc }
    fun onCategoriaChange(newCat: String) { _categoria.value = newCat }

    // 5. Guardar en BD
    fun agregarGasto() {
        val montoDouble = _monto.value.toDoubleOrNull()
        if (montoDouble != null && _descripcion.value.isNotBlank()) {
            val nuevoGasto = ExpenseEntity(
                monto = montoDouble,
                descripcion = _descripcion.value,
                categoria = _categoria.value
            )
            viewModelScope.launch {
                repository.insert(nuevoGasto)
                // Limpiar campos
                _monto.value = ""
                _descripcion.value = ""
            }
        }
    }

    // 6. Eliminar de BD
    fun eliminarGasto(gasto: ExpenseEntity) {
        viewModelScope.launch {
            repository.delete(gasto)
        }
    }
}

// Factory necesario para inyectar el repositorio
class ExpenseViewModelFactory(private val repository: ExpenseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
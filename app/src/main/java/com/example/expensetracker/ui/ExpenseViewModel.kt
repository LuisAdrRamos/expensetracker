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

class ExpenseViewModel(
    private val repository: ExpenseRepository,
    // Parámetros nuevos para la alarma
    recordatorioActivoInicial: Boolean,
    horaInicial: Int,
    minutoInicial: Int
) : ViewModel() {

    private var gastoAEditar: ExpenseEntity? = null

    private val _esEdicion = MutableStateFlow(false)
    val esEdicion: StateFlow<Boolean> = _esEdicion.asStateFlow()

    val expenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalGastado: StateFlow<Double> = repository.totalGeneral
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Estados del formulario
    private val _monto = MutableStateFlow("")
    val monto: StateFlow<String> = _monto.asStateFlow()

    private val _descripcion = MutableStateFlow("")
    val descripcion: StateFlow<String> = _descripcion.asStateFlow()

    private val _categoria = MutableStateFlow("Comida")
    val categoria: StateFlow<String> = _categoria.asStateFlow()

    // --- Lógica de Alarmas (NUEVO) ---
    private val _recordatorioActivo = MutableStateFlow(recordatorioActivoInicial)
    val recordatorioActivo: StateFlow<Boolean> = _recordatorioActivo.asStateFlow()

    private val _horaRecordatorio = MutableStateFlow(horaInicial)
    val horaRecordatorio: StateFlow<Int> = _horaRecordatorio.asStateFlow()

    private val _minutoRecordatorio = MutableStateFlow(minutoInicial)
    val minutoRecordatorio: StateFlow<Int> = _minutoRecordatorio.asStateFlow()

    // Funciones de Gastos
    fun onMontoChange(newMonto: String) { _monto.value = newMonto }
    fun onDescripcionChange(newDesc: String) { _descripcion.value = newDesc }
    fun onCategoriaChange(newCat: String) { _categoria.value = newCat }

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
                _monto.value = ""
                _descripcion.value = ""
            }
        }
    }

    fun eliminarGasto(gasto: ExpenseEntity) {
        viewModelScope.launch { repository.delete(gasto) }
    }

    // Funciones de Alarmas (NUEVO)
    fun cambiarEstadoRecordatorio(activo: Boolean) {
        _recordatorioActivo.value = activo
    }

    fun actualizarHoraRecordatorio(hora: Int, minuto: Int) {
        _horaRecordatorio.value = hora
        _minutoRecordatorio.value = minuto
    }

    // Función para cuando el usuario toca una tarjeta de la lista
    fun prepararEdicion(gasto: ExpenseEntity) {
        gastoAEditar = gasto
        _monto.value = gasto.monto.toString()
        _descripcion.value = gasto.descripcion
        _categoria.value = gasto.categoria
        _esEdicion.value = true
    }

    fun cancelarEdicion() {
        gastoAEditar = null
        _monto.value = ""
        _descripcion.value = ""
        _esEdicion.value = false
    }

    fun agregarOActualizarGasto() {
        val montoDouble = _monto.value.toDoubleOrNull()

        if (montoDouble != null && _descripcion.value.isNotBlank()) {
            viewModelScope.launch {
                if (_esEdicion.value && gastoAEditar != null) {
                    // --- MODO ACTUALIZAR ---
                    val gastoActualizado = gastoAEditar!!.copy(
                        monto = montoDouble,
                        descripcion = _descripcion.value,
                        categoria = _categoria.value,
                        // Mantenemos la fecha original o la actualizamos, depende de tu gusto
                        // fecha = System.currentTimeMillis()
                    )
                    repository.actualizar(gastoActualizado) // Asegúrate de tener esta función en tu Repo
                } else {
                    // --- MODO CREAR ---
                    val nuevoGasto = ExpenseEntity(
                        monto = montoDouble,
                        descripcion = _descripcion.value,
                        categoria = _categoria.value
                    )
                    repository.insert(nuevoGasto)
                }

                cancelarEdicion()
            }
        }
    }
}

// Factory actualizado para recibir los datos de la alarma
class ExpenseViewModelFactory(
    private val repository: ExpenseRepository,
    private val recordatorioActivo: Boolean,
    private val hora: Int,
    private val minuto: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(repository, recordatorioActivo, hora, minuto) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
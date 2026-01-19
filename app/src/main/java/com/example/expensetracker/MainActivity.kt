package com.example.expensetracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.alarm.ReminderPreferences
import com.example.expensetracker.alarm.ReminderScheduler
import com.example.expensetracker.data.local.AppDatabase
import com.example.expensetracker.data.repository.ExpenseRepository
import com.example.expensetracker.ui.ExpenseScreen
import com.example.expensetracker.ui.ExpenseViewModel
import com.example.expensetracker.ui.ExpenseViewModelFactory

class MainActivity : ComponentActivity() {

    // Variables temporales por si tenemos que pedir permiso primero
    private var horaPendiente = 21
    private var minutoPendiente = 0

    // Lanzador para pedir permiso de notificación (Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Si nos da permiso, programamos lo que estaba pendiente
            ReminderScheduler.programarRecordatorio(this, horaPendiente, minutoPendiente)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Instancias de Base de Datos y Repositorio
        val database = AppDatabase.getDatabase(this)
        val dao = database.expenseDao()
        val repository = ExpenseRepository(dao)

        // 2. Cargar preferencias de alarma guardadas
        val recordatorioActivo = ReminderPreferences.estaActivo(this)
        val horaGuardada = ReminderPreferences.obtenerHora(this)
        val minutoGuardado = ReminderPreferences.obtenerMinuto(this)

        // 3. Crear ViewModel con esos datos iniciales
        val factory = ExpenseViewModelFactory(repository, recordatorioActivo, horaGuardada, minutoGuardado)
        val viewModel = ViewModelProvider(this, factory).get(ExpenseViewModel::class.java)

        setContent {
            ExpenseScreen(
                viewModel = viewModel,
                onRecordatorioChange = { activo, hora, minuto ->
                    manejarCambioRecordatorio(activo, hora, minuto)
                }
            )
        }
    }

    // Función que conecta la Pantalla con el Scheduler
    private fun manejarCambioRecordatorio(activo: Boolean, hora: Int, minuto: Int) {
        // 1. Guardar en SharedPreferences siempre
        ReminderPreferences.guardarConfiguracion(this, activo, hora, minuto)

        if (!activo) {
            // Si apaga el switch, cancelamos la alarma
            ReminderScheduler.cancelarRecordatorio(this)
            return
        }

        // Si la enciende, guardamos los datos en variables temporales
        horaPendiente = hora
        minutoPendiente = minuto

        // 2. Verificar permisos para Android 13 (Tiramisu) en adelante
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Ya tiene permiso -> Programar directo
                    ReminderScheduler.programarRecordatorio(this, hora, minuto)
                }
                else -> {
                    // No tiene permiso -> Pedirlo
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Android 12 o inferior -> Programar directo
            ReminderScheduler.programarRecordatorio(this, hora, minuto)
        }
    }
}
package com.example.expensetracker

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.data.local.AppDatabase
import com.example.expensetracker.data.repository.MedicineRepository
import com.example.expensetracker.ui.MedicineScreen
import com.example.expensetracker.ui.MedicineViewModel
import com.example.expensetracker.ui.MedicineViewModelFactory

class MainActivity : ComponentActivity() {

    // Permisos para notificaciones (Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pedir permiso al iniciar si es necesario
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // 1. Base de Datos (Ya incluye MedicineDao)
        val database = AppDatabase.getDatabase(this)

        // --- MODO RETO 2: MEDICINAS ---
        val medicineDao = database.medicineDao()
        val repository = MedicineRepository(medicineDao)
        val factory = MedicineViewModelFactory(repository, this)
        val viewModel = ViewModelProvider(this, factory).get(MedicineViewModel::class.java)

        setContent {
            // Cargamos la pantalla del Reto 2
            MedicineScreen(viewModel = viewModel)
        }

    }
}
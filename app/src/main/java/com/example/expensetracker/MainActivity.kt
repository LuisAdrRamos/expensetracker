package com.example.expensetracker // <--- OJO: Ya no dice .ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.data.local.AppDatabase
import com.example.expensetracker.data.repository.ExpenseRepository
import com.example.expensetracker.ui.ExpenseScreen          // Importamos la pantalla desde ui
import com.example.expensetracker.ui.ExpenseViewModel       // Importamos el ViewModel desde ui
import com.example.expensetracker.ui.ExpenseViewModelFactory // Importamos la Factory desde ui

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val dao = database.expenseDao()
        val repository = ExpenseRepository(dao)
        val factory = ExpenseViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory).get(ExpenseViewModel::class.java)

        setContent {
            ExpenseScreen(viewModel = viewModel)
        }
    }
}
package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.ui.components.* // Importamos nuestros componentes nuevos
import com.example.expensetracker.ui.theme.CorporateColors
import com.example.expensetracker.ui.theme.CorporateFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    viewModel: ExpenseViewModel,
    onRecordatorioChange: (Boolean, Int, Int) -> Unit
) {
    // Colección de Estados
    val expenses by viewModel.expenses.collectAsState()
    val total by viewModel.totalGastado.collectAsState()
    val monto by viewModel.monto.collectAsState()
    val descripcion by viewModel.descripcion.collectAsState()
    val categoria by viewModel.categoria.collectAsState()

    // Estados de Alarma
    val recordatorioActivo by viewModel.recordatorioActivo.collectAsState()
    val hora by viewModel.horaRecordatorio.collectAsState()
    val minuto by viewModel.minutoRecordatorio.collectAsState()

    val esEdicion by viewModel.esEdicion.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Control de Gastos", fontWeight = FontWeight.Bold, fontFamily = CorporateFont) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CorporateColors.BrandBlue,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // 1. Componente Formulario
            item {
                FormularioGastoCard(
                    monto = monto,
                    descripcion = descripcion,
                    categoria = categoria,
                    esEdicion = esEdicion,
                    onMontoChange = { viewModel.onMontoChange(it) },
                    onDescripcionChange = { viewModel.onDescripcionChange(it) },
                    onCategoriaChange = { viewModel.onCategoriaChange(it) },
                    onGuardar = { viewModel.agregarOActualizarGasto() },
                    onCancelar = {viewModel.cancelarEdicion()}
                )
            }

            // 2. Componente Alarma
            item {
                RecordatorioCard(
                    activo = recordatorioActivo,
                    hora = hora,
                    minuto = minuto,
                    onActivoChange = { nuevoEstado ->
                        viewModel.cambiarEstadoRecordatorio(nuevoEstado)
                        onRecordatorioChange(nuevoEstado, hora, minuto)
                    },
                    onHoraChange = { nuevaHora, nuevoMinuto ->
                        viewModel.actualizarHoraRecordatorio(nuevaHora, nuevoMinuto)
                        if (recordatorioActivo) {
                            onRecordatorioChange(true, nuevaHora, nuevoMinuto)
                        }
                    }
                )
            }

            // 3. Componente Total
            item { TotalCard(total = total) }

            item {
                Text(
                    text = "Historial de Transacciones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = CorporateFont,
                    color = CorporateColors.Navy,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            // 4. Lista de Items
            if (expenses.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("No hay gastos registrados", color = Color.Gray, fontFamily = CorporateFont)
                    }
                }
            } else {
                items(expenses) { expense ->
                    GastoItem(
                        expense = expense,
                        onDelete = { viewModel.eliminarGasto(expense) },
                        onClick = { viewModel.prepararEdicion(expense) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
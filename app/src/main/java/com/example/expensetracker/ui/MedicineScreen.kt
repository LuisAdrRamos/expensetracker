package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.local.MedicineEntity
import com.example.expensetracker.ui.theme.HealthColors // Asegúrate de tener HealthColors en tu Theme
// Si no tienes HealthColors, usa Color.Green y Color.White por ahora

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScreen(viewModel: MedicineViewModel) {
    // Estados
    val medicinas by viewModel.medicinas.collectAsState()
    val nombre by viewModel.nombre.collectAsState()
    val dosis by viewModel.dosis.collectAsState()
    val hora by viewModel.hora.collectAsState()
    val minuto by viewModel.minuto.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Medicinas", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = HealthColors.MintPrimary
                )
            )
        },
        containerColor = HealthColors.LightGray
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // TARJETA DE REGISTRO
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Nueva Medicina", fontWeight = FontWeight.Bold, color = HealthColors.DarkSlate)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { viewModel.onNombreChange(it) },
                            label = { Text("Nombre (ej: Ibuprofeno)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = dosis,
                            onValueChange = { viewModel.onDosisChange(it) },
                            label = { Text("Dosis (ej: 500mg)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Selector de Hora Simplificado
                        TimeSelector(hora, minuto) { h, m -> viewModel.onHoraChange(h, m) }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.guardarMedicina() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = HealthColors.MintPrimary)
                        ) {
                            Text("Programar Recordatorio")
                        }
                    }
                }
            }

            // LISTA DE MEDICINAS
            item { Text("Próximas Tomas", fontWeight = FontWeight.Bold, color = HealthColors.DarkSlate) }

            items(medicinas) { medicina ->
                MedicineItem(medicina) { viewModel.eliminarMedicina(medicina) }
            }
        }
    }
}

@Composable
fun MedicineItem(medicina: MedicineEntity, onDelete: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(medicina.nombre, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(medicina.dosis, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = HealthColors.SoftMint,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = String.format("%02d:%02d", medicina.hora, medicina.minuto),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.DarkSlate
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = HealthColors.AlertRed)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeSelector(hora: Int, minuto: Int, onTimeChange: (Int, Int) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Hora de la toma:", fontWeight = FontWeight.Medium)
        Button(
            onClick = { showDialog = true },
            colors = ButtonDefaults.outlinedButtonColors()
        ) {
            Text(String.format("%02d:%02d", hora, minuto), color = HealthColors.MintPrimary, fontWeight = FontWeight.Bold)
        }
    }

    if (showDialog) {
        val state = rememberTimePickerState(initialHour = hora, initialMinute = minuto, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    onTimeChange(state.hour, state.minute)
                    showDialog = false
                }) { Text("Aceptar") }
            },
            text = { TimePicker(state = state) }
        )
    }
}
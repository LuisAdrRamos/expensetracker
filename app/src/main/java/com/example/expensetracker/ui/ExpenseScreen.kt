package com.example.expensetracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.local.ExpenseEntity
import java.text.SimpleDateFormat
import java.util.*

// --- PALETA DE COLORES CORPORATIVA (Extraída de tu imagen) ---
object CorporateColors {
    val Navy = Color(0xFF03045E)       // Azul más oscuro (Textos, Iconos fuertes)
    val DeepBlue = Color(0xFF023E8A)   // Azul profundo (Precios)
    val BrandBlue = Color(0xFF0077B6)  // Azul principal (Botones, Barra superior)
    val InfoBlue = Color(0xFF0096C7)   // Azul informativo
    val CyanBlue = Color(0xFF00B4D8)
    val LightCyan = Color(0xFF48CAE4)
    val PaleCyan = Color(0xFF90E0EF)   // Fondo Tarjeta Recordatorio (Reemplaza al rosa)
    val VeryPaleCyan = Color(0xFFADE8F4) // Fondo Tarjeta Total
    val BackgroundCyan = Color(0xFFCAF0F8) // Fondo Tarjeta Formulario (Casi blanco)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(viewModel: ExpenseViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    val total by viewModel.totalGastado.collectAsState()

    val monto by viewModel.monto.collectAsState()
    val descripcion by viewModel.descripcion.collectAsState()
    val categoria by viewModel.categoria.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Control de Gastos", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CorporateColors.BrandBlue, // Azul Corporativo
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color.White // Fondo general limpio
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // 1. Tarjeta FORMULARIO (Fondo más claro de la paleta)
            item {
                FormularioGastoCard(
                    monto = monto,
                    descripcion = descripcion,
                    categoria = categoria,
                    onMontoChange = { viewModel.onMontoChange(it) },
                    onDescripcionChange = { viewModel.onDescripcionChange(it) },
                    onCategoriaChange = { viewModel.onCategoriaChange(it) },
                    onGuardar = { viewModel.agregarGasto() }
                )
            }

            // 2. Tarjeta RECORDATORIO (Ahora en Azul Cian Pálido)
            item {
                RecordatorioCard()
            }

            // 3. Tarjeta TOTAL (Azul intermedio)
            item {
                TotalCard(total = total)
            }

            // SECCIÓN HISTORIAL
            item {
                Text(
                    text = "Historial de Transacciones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CorporateColors.Navy, // Azul oscuro
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            if (expenses.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("No hay gastos registrados", color = Color.Gray)
                    }
                }
            } else {
                items(expenses) { expense ->
                    GastoItem(expense = expense, onDelete = { viewModel.eliminarGasto(expense) })
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

// ---------------- COMPONENTES DE UI ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioGastoCard(
    monto: String,
    descripcion: String,
    categoria: String,
    onMontoChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onCategoriaChange: (String) -> Unit,
    onGuardar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        // Usamos el color más claro de la paleta (CAF0F8)
        colors = CardDefaults.cardColors(containerColor = CorporateColors.BackgroundCyan),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Diseño plano moderno
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Registrar Nuevo Gasto",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CorporateColors.Navy
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Campo Monto
            OutlinedTextField(
                value = monto,
                onValueChange = onMontoChange,
                label = { Text("Monto") },
                prefix = { Text("$ ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = CorporateColors.BrandBlue,
                    unfocusedBorderColor = CorporateColors.BrandBlue.copy(alpha = 0.3f)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Campo Descripción
            OutlinedTextField(
                value = descripcion,
                onValueChange = onDescripcionChange,
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = CorporateColors.BrandBlue,
                    unfocusedBorderColor = CorporateColors.BrandBlue.copy(alpha = 0.3f)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            CategoryDropdown(selectedCategory = categoria, onCategorySelected = onCategoriaChange)

            Spacer(modifier = Modifier.height(16.dp))

            // Botón Guardar
            Button(
                onClick = onGuardar,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CorporateColors.BrandBlue)
            ) {
                Text("Guardar Gasto", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun RecordatorioCard() {
    var isChecked by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        // Usamos PaleCyan (90E0EF) para reemplazar al Rosa
        colors = CardDefaults.cardColors(containerColor = CorporateColors.PaleCyan)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Recordatorio diario",
                    fontWeight = FontWeight.Bold,
                    color = CorporateColors.Navy
                )
                Text(
                    "Activar notificación",
                    style = MaterialTheme.typography.bodySmall,
                    color = CorporateColors.Navy.copy(alpha = 0.7f)
                )
            }
            Switch(
                checked = isChecked,
                onCheckedChange = { isChecked = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CorporateColors.Navy,
                    checkedTrackColor = CorporateColors.BrandBlue.copy(alpha = 0.5f)
                )
            )
        }
    }
}

@Composable
fun TotalCard(total: Double) {
    Card(
        shape = RoundedCornerShape(16.dp),
        // Usamos VeryPaleCyan (ADE8F4)
        colors = CardDefaults.cardColors(containerColor = CorporateColors.VeryPaleCyan)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Total Gastado:",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = CorporateColors.Navy
            )
            Text(
                text = "$${String.format("%.2f", total)}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = CorporateColors.Navy
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val categories = listOf("Comida", "Transporte", "Ocio", "Salud", "Educación", "Tecnologia", "Otros")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoría") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = CorporateColors.BrandBlue,
                unfocusedBorderColor = CorporateColors.BrandBlue.copy(alpha = 0.3f)
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category) },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun GastoItem(expense: ExpenseEntity, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = dateFormat.format(Date(expense.fecha))

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.descripcion,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CorporateColors.Navy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = CorporateColors.BackgroundCyan, // Chip color suave
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = expense.categoria,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = CorporateColors.BrandBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = dateString, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${expense.monto}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = CorporateColors.DeepBlue // Azul profundo para el precio
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Borrar",
                        tint = Color(0xFFE57373) // Mantenemos rojo para acción destructiva
                    )
                }
            }
        }
    }
}
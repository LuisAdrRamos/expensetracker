package com.example.expensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.local.ExpenseEntity
import com.example.expensetracker.ui.theme.CorporateColors
import com.example.expensetracker.ui.theme.CorporateFont
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioGastoCard(
    monto: String,
    descripcion: String,
    categoria: String,
    esEdicion: Boolean,       // <--- NUEVO
    onMontoChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onCategoriaChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit    // <--- NUEVO
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CorporateColors.BackgroundCyan),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Cambiamos el título según el modo
            Text(
                if (esEdicion) "Editar Gasto" else "Registrar Nuevo Gasto",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontFamily = CorporateFont,
                color = CorporateColors.Navy
            )

            // ... (Los TextField de Monto, Descripción y Dropdown quedan IGUAL)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = monto,
                onValueChange = onMontoChange,
                label = { Text("Monto", fontFamily = CorporateFont) },
                prefix = { Text("$ ", fontFamily = CorporateFont) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = CorporateColors.BrandBlue,
                    unfocusedBorderColor = CorporateColors.BrandBlue.copy(alpha = 0.3f)
                ),
                textStyle = LocalTextStyle.current.copy(fontFamily = CorporateFont)
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = onDescripcionChange,
                label = { Text("Descripción", fontFamily = CorporateFont) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = CorporateColors.BrandBlue,
                    unfocusedBorderColor = CorporateColors.BrandBlue.copy(alpha = 0.3f)
                ),
                textStyle = LocalTextStyle.current.copy(fontFamily = CorporateFont)
            )
            Spacer(modifier = Modifier.height(8.dp))

            CategoryDropdown(selectedCategory = categoria, onCategorySelected = onCategoriaChange)

            Spacer(modifier = Modifier.height(16.dp))

            // Botones de Acción
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (esEdicion) {
                    Button(
                        onClick = onCancelar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text("Cancelar", color = Color.White, fontFamily = CorporateFont)
                    }
                }

                Button(
                    onClick = onGuardar,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CorporateColors.BrandBlue)
                ) {
                    Text(if (esEdicion) "Actualizar" else "Guardar", fontWeight = FontWeight.Bold, color = Color.White, fontFamily = CorporateFont)
                }
            }
        }
    }
}

@Composable
fun TotalCard(total: Double) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CorporateColors.VeryPaleCyan)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Total Gastado:", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = CorporateColors.Navy, fontFamily = CorporateFont)
            Text(text = "$${String.format("%.2f", total)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = CorporateColors.Navy, fontFamily = CorporateFont)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val categories = listOf("Comida", "Transporte", "Ocio", "Salud", "Educación", "Otros")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoría", fontFamily = CorporateFont) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = CorporateColors.BrandBlue,
                unfocusedBorderColor = CorporateColors.BrandBlue.copy(alpha = 0.3f)
            ),
            textStyle = LocalTextStyle.current.copy(fontFamily = CorporateFont)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            categories.forEach { category ->
                DropdownMenuItem(text = { Text(category, fontFamily = CorporateFont) }, onClick = { onCategorySelected(category); expanded = false })
            }
        }
    }
}

@Composable
fun GastoItem(
    expense: ExpenseEntity,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = dateFormat.format(Date(expense.fecha))

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = expense.descripcion, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, color = CorporateColors.Navy, fontFamily = CorporateFont)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = CorporateColors.BackgroundCyan, shape = RoundedCornerShape(4.dp)) {
                        Text(text = expense.categoria, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = CorporateColors.BrandBlue, fontFamily = CorporateFont)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = dateString, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontFamily = CorporateFont)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "$${expense.monto}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = CorporateColors.DeepBlue, fontFamily = CorporateFont)
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Borrar", tint = Color(0xFFE57373))
                }
            }
        }
    }
}
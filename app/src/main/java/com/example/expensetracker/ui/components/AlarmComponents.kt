package com.example.expensetracker.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.ui.theme.CorporateColors
import com.example.expensetracker.ui.theme.CorporateFont

@Composable
fun RecordatorioCard(
    activo: Boolean,
    hora: Int,
    minuto: Int,
    onActivoChange: (Boolean) -> Unit,
    onHoraChange: (Int, Int) -> Unit
) {
    var mostrarReloj by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CorporateColors.PaleCyan)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Recordatorio diario", fontWeight = FontWeight.Bold, color = CorporateColors.Navy, fontFamily = CorporateFont)
                    Text(
                        if (activo) "Alarma a las ${String.format("%02d:%02d", hora, minuto)}" else "Activar notificación",
                        style = MaterialTheme.typography.bodySmall,
                        color = CorporateColors.Navy.copy(alpha = 0.7f),
                        fontFamily = CorporateFont
                    )
                }
                Switch(
                    checked = activo,
                    onCheckedChange = onActivoChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CorporateColors.Navy,
                        checkedTrackColor = CorporateColors.BrandBlue.copy(alpha = 0.5f)
                    )
                )
            }

            if (activo) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { mostrarReloj = true },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Cambiar Hora", color = CorporateColors.DeepBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (mostrarReloj) {
        TimePickerDialog(
            horaInicial = hora,
            minutoInicial = minuto,
            onConfirm = { h, m ->
                onHoraChange(h, m)
                mostrarReloj = false
            },
            onDismiss = { mostrarReloj = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    horaInicial: Int,
    minutoInicial: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(initialHour = horaInicial, initialMinute = minutoInicial, is24Hour = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(timePickerState.hour, timePickerState.minute) }) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        text = { TimePicker(state = timePickerState) }
    )
}
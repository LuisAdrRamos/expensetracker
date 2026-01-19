package com.example.expensetracker.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.expensetracker.data.local.MedicineEntity
import java.util.Calendar

object MedicineScheduler {

    // Programamos la alarma usando el ID del medicamento
    fun programarAlarma(context: Context, medicina: MedicineEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MedicineReceiver::class.java).apply {
            // Pasamos los datos para que la notificación sepa qué medicina es
            putExtra("MEDICINE_NAME", medicina.nombre)
            putExtra("MEDICINE_DOSAGE", medicina.dosis)
            putExtra("MEDICINE_ID", medicina.id)
        }

        // EL TRUCO: Usar medicina.id como requestCode
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicina.id, // <--- ID ÚNICO POR MEDICINA
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendario = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, medicina.hora)
            set(Calendar.MINUTE, medicina.minuto)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Si la hora ya pasó hoy, programar para mañana
        if (calendario.timeInMillis <= System.currentTimeMillis()) {
            calendario.add(Calendar.DAY_OF_MONTH, 1)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            return // Manejar permiso en la UI
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendario.timeInMillis,
            pendingIntent
        )
    }

    fun cancelarAlarma(context: Context, medicina: MedicineEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MedicineReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicina.id, // Usar el MISMO ID para cancelar la correcta
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
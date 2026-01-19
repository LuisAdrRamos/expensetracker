package com.example.expensetracker.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.expensetracker.MainActivity
import com.example.expensetracker.R

class MedicineReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val nombre = intent.getStringExtra("MEDICINE_NAME") ?: "Medicina"
        val dosis = intent.getStringExtra("MEDICINE_DOSAGE") ?: ""
        val id = intent.getIntExtra("MEDICINE_ID", 0)

        mostrarNotificacion(context, nombre, dosis, id)
    }

    private fun mostrarNotificacion(context: Context, nombre: String, dosis: String, id: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "med_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Medicamentos", NotificationManager.IMPORTANCE_HIGH).apply {
                enableVibration(true)
                description = "Recordatorios de Medicación"
            }
            manager.createNotificationChannel(channel)
        }

        val contentIntent = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round) // Asegúrate de tener un icono válido
            .setContentTitle("¡Hora de tu medicina!")
            .setContentText("Te toca tomar: $nombre ($dosis)")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM) // Importante para que suene fuerte
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        manager.notify(id, notification) // ID único para no borrar otras notificaciones
    }
}
package com.example.expensetracker.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.expensetracker.R

// --- FUENTES ---
val CorporateFont = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_bold, FontWeight.Bold)
)

// --- COLORES ---
object CorporateColors {
    val Navy = Color(0xFF03045E)
    val DeepBlue = Color(0xFF023E8A)
    val BrandBlue = Color(0xFF0077B6)
    val PaleCyan = Color(0xFF90E0EF)
    val VeryPaleCyan = Color(0xFFADE8F4)
    val BackgroundCyan = Color(0xFFCAF0F8)
}
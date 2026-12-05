package com.practicas.proyectofinal

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TipoIncidente(
    val titulo: String,
    val icono: ImageVector,
    val color: Color
) {
    CHOQUE("Choque / Colisión", Icons.Default.CarCrash, Color(0xFFD32F2F)),
    OBRA("Obra en la vía", Icons.Default.Construction, Color(0xFFF57C00)),
    TRAFICO("Tráfico Intenso", Icons.Default.Traffic, Color(0xFFFBC02D)),
    INUNDACION("Inundación / Bache", Icons.Default.WaterDamage, Color(0xFF1976D2)),
    CIERRE("Vía Cerrada", Icons.Default.Block, Color(0xFF616161))
}

data class IncidenteVial(
    val id: String,
    val tipo: TipoIncidente,
    val ubicacion: String,
    val descripcion: String,
    val tiempoReporte: String,
    val nivelSeveridad: String // "Alta", "Media", "Baja"
)

data class NotificacionVial(
    val id: String,
    val mensaje: String,
    val esCritica: Boolean,
    val hora: String
)
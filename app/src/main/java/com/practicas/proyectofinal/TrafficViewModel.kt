package com.practicas.proyectofinal


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicas.proyectofinal.IncidenteVial
import com.practicas.proyectofinal.NotificacionVial
import com.practicas.proyectofinal.TipoIncidente
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TrafficViewModel : ViewModel() {

    private val _incidentes = MutableStateFlow<List<IncidenteVial>>(emptyList())
    val incidentes: StateFlow<List<IncidenteVial>> = _incidentes.asStateFlow()

    private val _notificacionActiva = MutableStateFlow<NotificacionVial?>(null)
    val notificacionActiva: StateFlow<NotificacionVial?> = _notificacionActiva.asStateFlow()

    private val _conexionActiva = MutableStateFlow(true)
    val conexionActiva: StateFlow<Boolean> = _conexionActiva.asStateFlow()

    init {
        cargarDatosIniciales()
        simularTiempoReal()
    }

    private fun cargarDatosIniciales() {
        _incidentes.value = listOf(
            IncidenteVial("1", TipoIncidente.CHOQUE, "Blvd. Atlixcáyotl km 4", "Alcance entre dos vehículos, carril izquierdo bloqueado.", "Hace 2 min", "Alta"),
            IncidenteVial("2", TipoIncidente.OBRA, "Av. Juárez y 19 Sur", "Rehabilitación de carpeta asfáltica.", "Hace 15 min", "Media"),
            IncidenteVial("3", TipoIncidente.TRAFICO, "Periférico Ecológico (Altura Recta)", "Carga vehicular pesada dirección Valsequillo.", "Hace 22 min", "Media")
        )
        _notificacionActiva.value = NotificacionVial(
            id = "n1",
            mensaje = "Alerta: Choque reportado en Blvd. Atlixcáyotl km 4",
            esCritica = true,
            hora = obtenerHoraActual()
        )
    }

    private fun simularTiempoReal() {
        viewModelScope.launch {
            delay(8000) // Simula un nuevo evento a los 8 segundos
            val nuevoIncidente = IncidenteVial(
                id = UUID.randomUUID().toString(),
                tipo = TipoIncidente.INUNDACION,
                ubicacion = "Calzada Ignacio Zaragoza",
                descripcion = "Encharcamiento profundo tras lluvia, circule con precaución.",
                tiempoReporte = "Ahora mismo",
                nivelSeveridad = "Alta"
            )
            _incidentes.value = listOf(nuevoIncidente) + _incidentes.value
            _notificacionActiva.value = NotificacionVial(
                id = UUID.randomUUID().toString(),
                mensaje = "NUEVO REPORTE: ${nuevoIncidente.tipo.titulo} en ${nuevoIncidente.ubicacion}",
                esCritica = true,
                hora = obtenerHoraActual()
            )
        }
    }

    fun descartarNotificacion() {
        _notificacionActiva.value = null
    }

    private fun obtenerHoraActual(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }
}
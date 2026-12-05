package com.practicas.proyectofinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.practicas.proyectofinal.IncidenteVial
import com.practicas.proyectofinal.NotificacionVial
import com.practicas.proyectofinal.TrafficViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                MonitorVialScreen()
            }
        }
    }
}

@Composable
fun MonitorVialScreen(viewModel: TrafficViewModel = viewModel()) {
    val incidentes by viewModel.incidentes.collectAsState()
    val notificacion by viewModel.notificacionActiva.collectAsState()
    val enLinea by viewModel.conexionActiva.collectAsState()
    var tabSeleccionada by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Column {
                // Encabezado de estado en tiempo real
                BarraEstadoTiempoReal(enLinea = enLinea)
                // Barra de notificaciones desplegable
                BarraNotificaciones(
                    notificacion = notificacion,
                    onCerrar = { viewModel.descartarNotificacion() }
                )
            }
        },
        bottomBar = {
            BarraMenuTiempoReal(
                tabSeleccionada = tabSeleccionada,
                totalIncidentes = incidentes.size,
                onTabSelected = { tabSeleccionada = it }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF4F6F8))
        ) {
            when (tabSeleccionada) {
                0 -> ListaIncidentesViales(incidentes = incidentes)
                1 -> VistaMapaSimulado(incidentes = incidentes)
                2 -> VistaReportarIncidente()
            }
        }
    }
}

@Composable
fun BarraEstadoTiempoReal(enLinea: Boolean) {
    Surface(
        color = Color(0xFF1A237E),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Monitor Vial",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (enLinea) Color(0xFF00E676) else Color.Red)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (enLinea) "EN VIVO" else "SIN CONEXIÓN",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun BarraNotificaciones(
    notificacion: NotificacionVial?,
    onCerrar: () -> Unit
) {
    AnimatedVisibility(
        visible = notificacion != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        notificacion?.let { notif ->
            Surface(
                color = if (notif.esCritica) Color(0xFFB71C1C) else Color(0xFF0277BD),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Alerta",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notif.mensaje,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Recibido: ${notif.hora}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onCerrar) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar notificación",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ListaIncidentesViales(incidentes: List<IncidenteVial>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Incidentes Activos (${incidentes.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )
        }
        items(incidentes, key = { it.id }) { incidente ->
            TarjetaIncidente(incidente = incidente)
        }
    }
}

@Composable
fun TarjetaIncidente(incidente: IncidenteVial) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indicador visual del tipo de incidente
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(incidente.tipo.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = incidente.tipo.icono,
                    contentDescription = incidente.tipo.titulo,
                    tint = incidente.tipo.color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = incidente.tipo.titulo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = incidente.tipo.color
                    )
                    Surface(
                        color = incidente.tipo.color.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Severidad: ${incidente.nivelSeveridad}",
                            color = incidente.tipo.color,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = incidente.ubicacion,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF212121)
                )
                Text(
                    text = incidente.descripcion,
                    fontSize = 13.sp,
                    color = Color(0xFF616161),
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Actualizado: ${incidente.tiempoReporte}",
                    fontSize = 11.sp,
                    color = Color(0xFF9E9E9E)
                )
            }
        }
    }
}

@Composable
fun BarraMenuTiempoReal(
    tabSeleccionada: Int,
    totalIncidentes: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = tabSeleccionada == 0,
            onClick = { onTabSelected(0) },
            icon = {
                BadgedBox(
                    badge = {
                        if (totalIncidentes > 0) {
                            Badge(containerColor = Color(0xFFD32F2F)) {
                                Text(text = totalIncidentes.toString(), color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Incidentes")
                }
            },
            label = { Text("Incidentes") }
        )

        NavigationBarItem(
            selected = tabSeleccionada == 1,
            onClick = { onTabSelected(1) },
            icon = { Icon(Icons.Default.Map, contentDescription = "Mapa") },
            label = { Text("Mapa en Vivo") }
        )

        NavigationBarItem(
            selected = tabSeleccionada == 2,
            onClick = { onTabSelected(2) },
            icon = { Icon(Icons.Default.AddAlert, contentDescription = "Reportar") },
            label = { Text("Reportar") }
        )
    }
}

@Composable
fun VistaMapaSimulado(incidentes: List<IncidenteVial>) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "Integración Google Maps SDK (${incidentes.size} marcadores activos)",
            color = Color.Gray
        )
    }
}

@Composable
fun VistaReportarIncidente() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Formulario de reporte ciudadano", color = Color.Gray)
    }
}
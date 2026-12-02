package com.example.MPAZ

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MPAZ.Model.SolicitudReserva
import com.example.MPAZ.ViewModel.ReservaViewModel
import com.example.MPAZ.ui.theme.*

class UsuarioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val correoUsuario = intent.getStringExtra("CORREO_USUARIO") ?: "docente@marcelapaz.cl"
        val nombreUsuario = intent.getStringExtra("NOMBRE_USUARIO") ?: "Docente MPAZ"

        setContent {
            EscuelaEscritoraMarcelaPazTheme {
                PanelDocenteScreen(
                    correoUsuario = correoUsuario,
                    nombreUsuario = nombreUsuario,
                    onCerrarSesion = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelDocenteScreen(
    correoUsuario: String,
    nombreUsuario: String,
    onCerrarSesion: () -> Unit,
    reservaViewModel: ReservaViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by reservaViewModel.uiState.collectAsState()
    var tabSeleccionada by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VerdePetroleoPrimario,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_marcela_paz),
                                contentDescription = "Logo",
                                modifier = Modifier.padding(3.dp).clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Portal Docente", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(nombreUsuario, fontSize = 12.sp, color = DoradoSuave)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        context.startActivity(Intent(context, VerEspaciosActivity::class.java))
                    }) {
                        Icon(Icons.Default.MeetingRoom, contentDescription = "Ver Salas")
                    }
                    IconButton(onClick = { reservaViewModel.refrescarDatos() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = tabSeleccionada == 0,
                    onClick = { tabSeleccionada = 0 },
                    icon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null) },
                    label = { Text("Solicitar Espacio") }
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 1,
                    onClick = { tabSeleccionada = 1 },
                    icon = { Icon(Icons.Default.EventNote, contentDescription = null) },
                    label = { Text("Mis Reservas") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (uiState.mensajeFeedback != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.esError) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                    ),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.mensajeFeedback!!,
                            color = if (uiState.esError) RojoRechazado else VerdeAprobado,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { reservaViewModel.limpiarMensaje() }) {
                            Text("OK")
                        }
                    }
                }
            }

            if (tabSeleccionada == 0) {
                FormularioNuevaReserva(
                    uiState = uiState,
                    onFechaCambiada = { reservaViewModel.verificarFechaFeriado(it) },
                    onEnviarReserva = { sala, modulo, fecha, motivo ->
                        reservaViewModel.registrarReserva(
                            sala = sala,
                            modulo = modulo,
                            fecha = fecha,
                            motivo = motivo,
                            correoUsuario = correoUsuario,
                            nombreUsuario = nombreUsuario
                        )
                    }
                )
            } else {
                val misReservas = uiState.reservas.filter {
                    it.correoSolicitante.equals(correoUsuario, ignoreCase = true)
                }
                ListaMisReservas(
                    reservas = misReservas,
                    cargando = uiState.cargando,
                    onCancelar = { reservaViewModel.eliminarSolicitud(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioNuevaReserva(
    uiState: com.example.MPAZ.ViewModel.ReservaUiState,
    onFechaCambiada: (String) -> Unit,
    onEnviarReserva: (com.example.MPAZ.Model.Puesto, com.example.MPAZ.Model.ModuloHorario, String, String) -> Unit
) {
    var salaSeleccionada by remember { mutableStateOf(uiState.salas.first()) }
    var moduloSeleccionado by remember { mutableStateOf(uiState.modulos.first()) }
    var expandirSalas by remember { mutableStateOf(false) }
    var expandirModulos by remember { mutableStateOf(false) }
    var fecha by remember { mutableStateOf("2026-12-03") }
    var motivo by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onFechaCambiada(fecha) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Nueva Solicitud de Espacio",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = VerdePetroleoOscuro
        )

        // Selector de Sala
        ExposedDropdownMenuBox(
            expanded = expandirSalas,
            onExpandedChange = { expandirSalas = !expandirSalas }
        ) {
            OutlinedTextField(
                value = salaSeleccionada.nombre,
                onValueChange = {},
                readOnly = true,
                label = { Text("Espacio o Sala") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirSalas) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = expandirSalas,
                onDismissRequest = { expandirSalas = false }
            ) {
                uiState.salas.forEach { sala ->
                    DropdownMenuItem(
                        text = { Text("${sala.nombre} (Cap: ${sala.capacidad})") },
                        onClick = {
                            salaSeleccionada = sala
                            expandirSalas = false
                        }
                    )
                }
            }
        }

        // Selector de Bloque Horario
        ExposedDropdownMenuBox(
            expanded = expandirModulos,
            onExpandedChange = { expandirModulos = !expandirModulos }
        ) {
            OutlinedTextField(
                value = "${moduloSeleccionado.etiqueta} • ${moduloSeleccionado.rangoHoras}",
                onValueChange = {},
                readOnly = true,
                label = { Text("Bloque Horario") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirModulos) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = expandirModulos,
                onDismissRequest = { expandirModulos = false }
            ) {
                uiState.modulos.forEach { mod ->
                    DropdownMenuItem(
                        text = { Text("${mod.etiqueta} (${mod.rangoHoras})") },
                        onClick = {
                            moduloSeleccionado = mod
                            expandirModulos = false
                        }
                    )
                }
            }
        }

        // Fecha + Validación con API Externa de Feriados
        OutlinedTextField(
            value = fecha,
            onValueChange = {
                fecha = it
                onFechaCambiada(it)
            },
            label = { Text("Fecha (AAAA-MM-DD)") },
            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.alertaFeriado != null) {
            Surface(
                color = DoradoSuave,
                border = BorderStroke(1.dp, DoradoLapizSecundario),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = NaranjaPendiente)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(uiState.alertaFeriado!!, fontSize = 12.sp, color = Color(0xFF4E3400))
                }
            }
        }

        OutlinedTextField(
            value = motivo,
            onValueChange = { motivo = it },
            label = { Text("Actividad pedagógica o asignatura") },
            placeholder = { Text("Ej: Taller de lectura 5° Básico") },
            minLines = 2,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onEnviarReserva(salaSeleccionada, moduloSeleccionado, fecha, motivo) },
            enabled = !uiState.cargando,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdePetroleoPrimario),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (uiState.cargando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
            } else {
                Icon(Icons.Default.Send, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Registrar Solicitud", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ListaMisReservas(
    reservas: List<SolicitudReserva>,
    cargando: Boolean,
    onCancelar: (String) -> Unit
) {
    if (cargando && reservas.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VerdePetroleoPrimario)
        }
        return
    }

    if (reservas.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Aún no tienes solicitudes registradas.", color = Color.Gray)
        }
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(reservas) { item ->
            val colorEstado = when (item.estadoActual) {
                "APROBADA" -> VerdeAprobado
                "RECHAZADA" -> RojoRechazado
                else -> NaranjaPendiente
            }
            OutlinedCard(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, colorEstado.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.nombreSala, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        AssistChip(
                            onClick = {},
                            label = { Text(item.estadoActual, fontSize = 11.sp, color = colorEstado) }
                        )
                    }
                    Text("Código: ${item.codigoReserva} • ${item.fechaSolicitud}", fontSize = 12.sp, color = Color.Gray)
                    Text(item.bloqueHorario, fontSize = 13.sp)
                    Text("Motivo: ${item.motivoUso}", fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))

                    if (item.estadoActual == "PENDIENTE") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onCancelar(item.codigoReserva) }) {
                                Text("Cancelar Solicitud", color = RojoRechazado, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
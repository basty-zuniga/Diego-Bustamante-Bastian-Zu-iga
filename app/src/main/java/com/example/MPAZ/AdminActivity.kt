package com.example.MPAZ

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MPAZ.Model.SolicitudReserva
import com.example.MPAZ.Model.Usuario
import com.example.MPAZ.ViewModel.ReservaViewModel
import com.example.MPAZ.ui.theme.*

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EscuelaEscritoraMarcelaPazTheme {
                PanelCoordinacionScreen(onCerrarSesion = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelCoordinacionScreen(
    onCerrarSesion: () -> Unit,
    reservaViewModel: ReservaViewModel = viewModel()
) {
    val uiState by reservaViewModel.uiState.collectAsState()
    var tabSeleccionada by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulEscolarTerciario,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_marcela_paz),
                                contentDescription = "Logo",
                                modifier = Modifier.padding(3.dp).clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Coordinación Académica", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { reservaViewModel.refrescarDatos() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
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
                    icon = { Icon(Icons.Default.EventAvailable, contentDescription = null) },
                    label = { Text("Solicitudes") }
                )
                NavigationBarItem(
                    selected = tabSeleccionada == 1,
                    onClick = { tabSeleccionada = 1 },
                    icon = { Icon(Icons.Default.ManageAccounts, contentDescription = null) },
                    label = { Text("Usuarios") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.mensajeFeedback != null) {
                Surface(
                    color = if (uiState.esError) Color(0xFFFFEBEE) else VerdePetroleoSuave,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.mensajeFeedback!!,
                            fontSize = 12.sp,
                            color = if (uiState.esError) RojoRechazado else VerdePetroleoOscuro,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { reservaViewModel.limpiarMensaje() }) { Text("Cerrar") }
                    }
                }
            }

            if (tabSeleccionada == 0) {
                SeccionGestionReservas(
                    reservas = uiState.reservas,
                    onAprobar = { reservaViewModel.gestionarEstado(it, "APROBADA") },
                    onRechazar = { reservaViewModel.gestionarEstado(it, "RECHAZADA") },
                    onEliminar = { reservaViewModel.eliminarSolicitud(it) }
                )
            } else {
                SeccionGestionUsuarios(
                    usuarios = uiState.usuarios,
                    onCrearUsuario = { nombre, correo, clave, perfil ->
                        reservaViewModel.registrarCuentaUsuario(nombre, correo, clave, perfil)
                    },
                    onEliminarUsuario = { correo ->
                        reservaViewModel.eliminarCuentaUsuario(correo)
                    }
                )
            }
        }
    }
}

@Composable
private fun SeccionGestionReservas(
    reservas: List<SolicitudReserva>,
    onAprobar: (String) -> Unit,
    onRechazar: (String) -> Unit,
    onEliminar: (String) -> Unit
) {
    var filtroEstado by remember { mutableStateOf("TODOS") }

    val pendientes = reservas.count { it.estadoActual == "PENDIENTE" }
    val aprobadas = reservas.count { it.estadoActual == "APROBADA" }
    val rechazadas = reservas.count { it.estadoActual == "RECHAZADA" }

    val listaFiltrada = when (filtroEstado) {
        "PENDIENTE" -> reservas.filter { it.estadoActual == "PENDIENTE" }
        "APROBADA" -> reservas.filter { it.estadoActual == "APROBADA" }
        "RECHAZADA" -> reservas.filter { it.estadoActual == "RECHAZADA" }
        else -> reservas
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TarjetaMetrica("Pendientes", pendientes.toString(), NaranjaPendiente, Modifier.weight(1f))
            TarjetaMetrica("Aprobadas", aprobadas.toString(), VerdeAprobado, Modifier.weight(1f))
            TarjetaMetrica("Rechazadas", rechazadas.toString(), RojoRechazado, Modifier.weight(1f))
            TarjetaMetrica("Total", reservas.size.toString(), VerdePetroleoPrimario, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("TODOS", "PENDIENTE", "APROBADA", "RECHAZADA").forEach { estado ->
                FilterChip(
                    selected = filtroEstado == estado,
                    onClick = { filtroEstado = estado },
                    label = { Text(estado, fontSize = 11.sp, maxLines = 1) }
                )
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(listaFiltrada) { reserva ->
                ElevatedCard(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(reserva.nombreSala, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                text = reserva.estadoActual,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = when (reserva.estadoActual) {
                                    "APROBADA" -> VerdeAprobado
                                    "RECHAZADA" -> RojoRechazado
                                    else -> NaranjaPendiente
                                }
                            )
                        }
                        Text("Docente: ${reserva.nombreSolicitante} (${reserva.correoSolicitante})", fontSize = 12.sp)
                        Text("Fecha: ${reserva.fechaSolicitud} • ${reserva.bloqueHorario}", fontSize = 12.sp, color = Color.Gray)
                        Text("Actividad: ${reserva.motivoUso}", fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onAprobar(reserva.codigoReserva) },
                                colors = ButtonDefaults.buttonColors(containerColor = VerdeAprobado),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Aprobar", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { onRechazar(reserva.codigoReserva) },
                                border = BorderStroke(1.dp, RojoRechazado),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = RojoRechazado, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Rechazar", color = RojoRechazado, fontSize = 12.sp)
                            }
                            IconButton(onClick = { onEliminar(reserva.codigoReserva) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeccionGestionUsuarios(
    usuarios: List<Usuario>,
    onCrearUsuario: (String, String, String, String) -> Unit,
    onEliminarUsuario: (String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var perfil by remember { mutableStateOf("DOCENTE") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            ElevatedCard(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Crear Nueva Cuenta Institucional",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = AzulEscolarTerciario
                    )
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre completo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo (@marcelapaz.cl)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = clave,
                        onValueChange = { clave = it },
                        label = { Text("Contraseña (mín. 6 caracteres)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = perfil == "DOCENTE", onClick = { perfil = "DOCENTE" })
                        Text("Docente", fontSize = 13.sp)
                        Spacer(Modifier.width(16.dp))
                        RadioButton(selected = perfil == "COORDINADOR", onClick = { perfil = "COORDINADOR" })
                        Text("Coordinador", fontSize = 13.sp)
                    }
                    Button(
                        onClick = {
                            onCrearUsuario(nombre, correo, clave, perfil)
                            nombre = ""
                            correo = ""
                            clave = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VerdePetroleoPrimario),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Registrar Cuenta")
                    }
                }
            }
        }

        item {
            Text(
                text = "Cuentas Registradas (${usuarios.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = VerdePetroleoOscuro
            )
        }

        items(usuarios) { user ->
            OutlinedCard(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.nombreCompleto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(user.correo, fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = user.perfil,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (user.perfil == "COORDINADOR") AzulEscolarTerciario else VerdePetroleoPrimario
                        )
                    }
                    if (user.correo != "admin@marcelapaz.cl") {
                        IconButton(onClick = { onEliminarUsuario(user.correo) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar usuario", tint = RojoRechazado)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaMetrica(titulo: String, valor: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(valor, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
            Text(titulo, fontSize = 10.sp, color = color, maxLines = 1)
        }
    }
}
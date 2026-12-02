package com.example.MPAZ

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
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

    LaunchedEffect(Unit) {
        reservaViewModel.refrescarDatos()
    }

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
                    IconButton(
                        onClick = { reservaViewModel.refrescarDatos(notificar = true) },
                        enabled = !uiState.cargando
                    ) {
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
            if (uiState.cargando) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = AzulEscolarTerciario
                )
            }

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
                    onCambiarClave = { correo, nuevaClave ->
                        reservaViewModel.cambiarClaveCuentaUsuario(correo, nuevaClave)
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
    val context = LocalContext.current
    var filtroEstado by remember { mutableStateOf("TODOS") }
    var solicitudDetalle by remember { mutableStateOf<SolicitudReserva?>(null) }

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
            items(
                items = listaFiltrada,
                key = { "${it.codigoReserva}_${it.estadoActual}" }
            ) { reserva ->
                ElevatedCard(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(reserva.nombreSala, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                if (reserva.esUrgente) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(color = RojoRechazado, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "URGENTE",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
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
                        Text("Actividad: ${reserva.motivoUso}", fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))

                        if (reserva.esUrgente && reserva.motivoUrgencia.isNotBlank()) {
                            Text(
                                text = "Urgencia: ${reserva.motivoUrgencia}",
                                fontSize = 12.sp,
                                color = RojoRechazado,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        if (!reserva.adjuntoNombre.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (reserva.adjuntoTipo == "PDF") Icons.Default.PictureAsPdf else Icons.Default.Image,
                                    contentDescription = null,
                                    tint = AzulEscolarTerciario,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Adjunto: ${reserva.adjuntoNombre}",
                                    fontSize = 12.sp,
                                    color = AzulEscolarTerciario,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { solicitudDetalle = reserva },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ver Detalle y Adjuntos", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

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

    solicitudDetalle?.let { sol ->
        AlertDialog(
            onDismissRequest = { solicitudDetalle = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Detalle de Solicitud",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (sol.esUrgente) {
                        Surface(color = RojoRechazado, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = "URGENTE",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("Código: ${sol.codigoReserva}", fontSize = 12.sp, color = Color.Gray)
                    Text("Estado: ${sol.estadoActual}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    HorizontalDivider()
                    Text("Docente: ${sol.nombreSolicitante}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Correo: ${sol.correoSolicitante}", fontSize = 12.sp, color = Color.Gray)
                    Text("Espacio: ${sol.nombreSala}", fontSize = 13.sp)
                    Text("Fecha y Bloque: ${sol.fechaSolicitud} • ${sol.bloqueHorario}", fontSize = 13.sp)
                    Text("Actividad: ${sol.motivoUso}", fontSize = 13.sp)

                    if (sol.esUrgente) {
                        Surface(
                            color = Color(0xFFFFEBEE),
                            border = BorderStroke(1.dp, RojoRechazado),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PriorityHigh, contentDescription = null, tint = RojoRechazado, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Motivo de Urgencia:", fontWeight = FontWeight.Bold, color = RojoRechazado, fontSize = 12.sp)
                                }
                                Text(
                                    text = sol.motivoUrgencia.ifBlank { "Sin motivo detallado" },
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider()
                    Text("Archivo / Evidencia Adjunta:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    if (sol.adjuntoRuta.isNullOrBlank()) {
                        Text("No se adjuntaron imágenes ni documentos PDF.", fontSize = 12.sp, color = Color.Gray)
                    } else if (sol.adjuntoTipo == "IMAGEN") {
                        val bitmap = remember(sol.adjuntoRuta) { BitmapFactory.decodeFile(sol.adjuntoRuta) }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Evidencia adjunta",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text("Archivo: ${sol.adjuntoNombre ?: "imagen.jpg"}", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                AdjuntosHelper.abrirArchivoExterno(context, sol.adjuntoRuta, "IMAGEN")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Abrir imagen completa", fontSize = 12.sp)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = RojoRechazado)
                            Spacer(Modifier.width(6.dp))
                            Text(sol.adjuntoNombre ?: "documento.pdf", fontSize = 13.sp)
                        }
                        Button(
                            onClick = {
                                AdjuntosHelper.abrirArchivoExterno(context, sol.adjuntoRuta, "PDF")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AzulEscolarTerciario),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Abrir PDF adjunto", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        onRechazar(sol.codigoReserva)
                        solicitudDetalle = null
                    }) {
                        Text("Rechazar", color = RojoRechazado)
                    }
                    Button(
                        onClick = {
                            onAprobar(sol.codigoReserva)
                            solicitudDetalle = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeAprobado)
                    ) {
                        Text("Aprobar")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { solicitudDetalle = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
private fun SeccionGestionUsuarios(
    usuarios: List<Usuario>,
    onCrearUsuario: (String, String, String, String) -> Unit,
    onCambiarClave: (String, String) -> Unit,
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

        items(items = usuarios, key = { it.correo }) { user ->
            TarjetaCuentaExpandible(
                user = user,
                onCambiarClave = { nuevaClave -> onCambiarClave(user.correo, nuevaClave) },
                onEliminarUsuario = { onEliminarUsuario(user.correo) }
            )
        }
    }
}

@Composable
private fun TarjetaCuentaExpandible(
    user: Usuario,
    onCambiarClave: (String) -> Unit,
    onEliminarUsuario: () -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    var editandoClave by remember { mutableStateOf(false) }
    var nuevaClave by remember { mutableStateOf("") }
    var verClave by remember { mutableStateOf(false) }

    val esCoordinador = user.perfil.equals("COORDINADOR", ignoreCase = true)
    val etiquetaCargo = if (esCoordinador) "Coordinador" else "Docente"
    val colorCargo = if (esCoordinador) AzulEscolarTerciario else VerdePetroleoPrimario

    OutlinedCard(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandido = !expandido }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Vista compacta: SOLO Nombre y Cargo
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colorCargo.copy(alpha = 0.14f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = colorCargo,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = user.nombreCompleto,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = etiquetaCargo,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorCargo
                        )
                    }
                }
                Icon(
                    imageVector = if (expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expandido) "Contraer" else "Ver detalles",
                    tint = Color.Gray
                )
            }

            // Vista desplegable al tocar la tarjeta
            AnimatedVisibility(visible = expandido) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider()
                    Text(
                        text = "Correo institucional: ${user.correo}",
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Perfil asignado: ${user.perfil}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    // Botón y formulario para cambiar contraseña
                    OutlinedButton(
                        onClick = {
                            editandoClave = !editandoClave
                            nuevaClave = ""
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (editandoClave) "Cancelar cambio de contraseña" else "Cambiar contraseña",
                            fontSize = 12.sp
                        )
                    }

                    if (editandoClave) {
                        OutlinedTextField(
                            value = nuevaClave,
                            onValueChange = { nuevaClave = it },
                            label = { Text("Nueva contraseña (mín. 6 caracteres)") },
                            singleLine = true,
                            visualTransformation = if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { verClave = !verClave }) {
                                    Icon(
                                        imageVector = if (verClave) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Mostrar u ocultar contraseña"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onCambiarClave(nuevaClave)
                                nuevaClave = ""
                                editandoClave = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colorCargo),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Guardar nueva contraseña", fontSize = 12.sp)
                        }
                    }

                    // Opción de eliminar cuenta (protegiendo admin@marcelapaz.cl)
                    if (user.correo != "admin@marcelapaz.cl") {
                        TextButton(
                            onClick = onEliminarUsuario,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = RojoRechazado, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Eliminar cuenta", color = RojoRechazado, fontSize = 12.sp)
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
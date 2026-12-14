package com.example.MPAZ

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MPAZ.Model.ModuloHorario
import com.example.MPAZ.Model.Puesto
import com.example.MPAZ.Model.SolicitudReserva
import com.example.MPAZ.ViewModel.ReservaUiState
import com.example.MPAZ.ViewModel.ReservaViewModel
import com.example.MPAZ.ui.theme.*
import java.io.File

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

    LaunchedEffect(Unit) {
        reservaViewModel.refrescarDatos()
    }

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
                    onEnviarReserva = { sala, modulo, fecha, motivo, urgente, motivoUrg, ruta, tipo, nombreAdj ->
                        reservaViewModel.registrarReserva(
                            sala = sala,
                            modulo = modulo,
                            fecha = fecha,
                            motivo = motivo,
                            correoUsuario = correoUsuario,
                            nombreUsuario = nombreUsuario,
                            esUrgente = urgente,
                            motivoUrgencia = motivoUrg,
                            adjuntoRuta = ruta,
                            adjuntoTipo = tipo,
                            adjuntoNombre = nombreAdj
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
    uiState: ReservaUiState,
    onFechaCambiada: (String) -> Unit,
    onEnviarReserva: (Puesto, ModuloHorario, String, String, Boolean, String, String?, String?, String?) -> Unit
) {
    val context = LocalContext.current
    var salaSeleccionada by remember { mutableStateOf(uiState.salas.first()) }
    var moduloSeleccionado by remember { mutableStateOf(uiState.modulos.first()) }
    var expandirSalas by remember { mutableStateOf(false) }
    var expandirModulos by remember { mutableStateOf(false) }
    var fecha by remember { mutableStateOf("2026-12-03") }
    var motivo by remember { mutableStateOf("") }

    // Estados de urgencia y archivos adjuntos
    var esUrgente by remember { mutableStateOf(false) }
    var motivoUrgencia by remember { mutableStateOf("") }
    var adjuntoRuta by remember { mutableStateOf<String?>(null) }
    var adjuntoTipo by remember { mutableStateOf<String?>(null) }
    var adjuntoNombre by remember { mutableStateOf<String?>(null) }
    var archivoCamaraActual by remember { mutableStateOf<File?>(null) }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && archivoCamaraActual != null) {
            adjuntoRuta = archivoCamaraActual!!.absolutePath
            adjuntoTipo = "IMAGEN"
            adjuntoNombre = archivoCamaraActual!!.name
        }
    }

    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            val (archivo, uri) = AdjuntosHelper.crearArchivoTemporalCamara(context)
            archivoCamaraActual = archivo
            launcherCamara.launch(uri)
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            AdjuntosHelper.copiarUriAInterno(context, it, "jpg")?.let { (ruta, tipo, nombre) ->
                adjuntoRuta = ruta
                adjuntoTipo = tipo
                adjuntoNombre = nombre
            }
        }
    }

    val launcherPdf = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            AdjuntosHelper.copiarUriAInterno(context, it, "pdf")?.let { (ruta, tipo, nombre) ->
                adjuntoRuta = ruta
                adjuntoTipo = tipo
                adjuntoNombre = nombre
            }
        }
    }

    LaunchedEffect(Unit) { onFechaCambiada(fecha) }

    LaunchedEffect(uiState.mensajeFeedback) {
        if (uiState.mensajeFeedback != null && !uiState.esError) {
            motivo = ""
            esUrgente = false
            motivoUrgencia = ""
            adjuntoRuta = null
            adjuntoTipo = null
            adjuntoNombre = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Nueva Solicitud de Espacio",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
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

        // SECCIÓN URGENCIA (Adaptada para alto contraste en Modo Claro y Modo Oscuro)
        val colorTextoUrgencia = if (esUrgente) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }

        Surface(
            color = if (esUrgente) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
            border = BorderStroke(
                1.dp,
                if (esUrgente) RojoRechazado else MaterialTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.PriorityHigh,
                            contentDescription = null,
                            tint = colorTextoUrgencia
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Solicitud Urgente",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colorTextoUrgencia
                        )
                    }
                    Switch(
                        checked = esUrgente,
                        onCheckedChange = {
                            esUrgente = it
                            if (!it) motivoUrgencia = ""
                        }
                    )
                }

                if (esUrgente) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motivoUrgencia,
                        onValueChange = { motivoUrgencia = it },
                        label = { Text("Motivo de la urgencia *") },
                        placeholder = { Text("Explica por qué requiere atención prioritaria...") },
                        minLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedBorderColor = RojoRechazado,
                            unfocusedBorderColor = RojoRechazado.copy(alpha = 0.7f),
                            cursorColor = RojoRechazado
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // SECCIÓN ADJUNTOS (CÁMARA, GALERÍA Y PDF)
        Text(
            text = "Adjuntar respaldo (Imagen, Cámara o PDF)",
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    val permisoOk = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (permisoOk) {
                        val (archivo, uri) = AdjuntosHelper.crearArchivoTemporalCamara(context)
                        archivoCamaraActual = archivo
                        launcherCamara.launch(uri)
                    } else {
                        launcherPermisoCamara.launch(Manifest.permission.CAMERA)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cámara", fontSize = 12.sp, maxLines = 1)
            }

            OutlinedButton(
                onClick = { launcherGaleria.launch("image/*") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Galería", fontSize = 12.sp, maxLines = 1)
            }

            OutlinedButton(
                onClick = { launcherPdf.launch(arrayOf("application/pdf")) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("PDF", fontSize = 12.sp, maxLines = 1)
            }
        }

        if (adjuntoRuta != null) {
            OutlinedCard(
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(8.dp)
                ) {
                    if (adjuntoTipo == "IMAGEN") {
                        val bitmap = remember(adjuntoRuta) { BitmapFactory.decodeFile(adjuntoRuta) }
                        bitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Vista previa",
                                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(6.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    } else {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = RojoRechazado,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(adjuntoTipo ?: "ARCHIVO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VerdePetroleoPrimario)
                        Text(adjuntoNombre ?: "", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    TextButton(onClick = {
                        adjuntoRuta = null
                        adjuntoTipo = null
                        adjuntoNombre = null
                    }) {
                        Text("Quitar", color = RojoRechazado, fontSize = 12.sp)
                    }
                }
            }
        }

        Button(
            onClick = {
                onEnviarReserva(
                    salaSeleccionada,
                    moduloSeleccionado,
                    fecha,
                    motivo,
                    esUrgente,
                    motivoUrgencia,
                    adjuntoRuta,
                    adjuntoTipo,
                    adjuntoNombre
                )
            },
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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(item.nombreSala, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            if (item.esUrgente) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(color = RojoRechazado, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        "URGENTE",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text(item.estadoActual, fontSize = 11.sp, color = colorEstado) }
                        )
                    }
                    Text("Código: ${item.codigoReserva} • ${item.fechaSolicitud}", fontSize = 12.sp, color = Color.Gray)
                    Text(item.bloqueHorario, fontSize = 13.sp)
                    Text("Motivo: ${item.motivoUso}", fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    if (item.esUrgente && item.motivoUrgencia.isNotBlank()) {
                        Text(
                            "Motivo urgencia: ${item.motivoUrgencia}",
                            fontSize = 12.sp,
                            color = RojoRechazado,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!item.adjuntoNombre.isNullOrBlank()) {
                        Text(
                            "Adjunto: ${item.adjuntoNombre}",
                            fontSize = 12.sp,
                            color = VerdePetroleoPrimario
                        )
                    }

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
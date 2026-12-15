package com.example.MPAZ

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MPAZ.ViewModel.LoginViewModel
import com.example.MPAZ.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EscuelaEscritoraMarcelaPazTheme {
                LoginScreen()
            }
        }
    }
}

@Composable
fun LoginScreen(loginViewModel: LoginViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by loginViewModel.uiState.collectAsState()

    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }

    var mostrarRecuperar by remember { mutableStateOf(false) }
    var mensajeExitoLocal by remember { mutableStateOf<String?>(null) }

    // Navegación según los 4 roles institucionales
    LaunchedEffect(uiState.usuarioAutenticado) {
        val usuario = uiState.usuarioAutenticado ?: return@LaunchedEffect
        val perfil = usuario.perfil.uppercase()
        val destino = if (perfil == "COORDINADOR" || perfil == "DIRECTIVO") {
            Intent(context, AdminActivity::class.java)
        } else {
            Intent(context, UsuarioActivity::class.java)
        }
        destino.putExtra("CORREO_USUARIO", usuario.correo)
        destino.putExtra("NOMBRE_USUARIO", usuario.nombreCompleto)
        destino.putExtra("PERFIL_USUARIO", perfil)
        context.startActivity(destino)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabecera Institucional
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(VerdePetroleoOscuro, VerdePetroleoPrimario)
                    ),
                    shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
                )
                .padding(top = 40.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(112.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_marcela_paz),
                        contentDescription = "Escudo Escuela Escritora Marcela Paz",
                        modifier = Modifier
                            .padding(10.dp)
                            .clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Escuela Escritora Marcela Paz",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Sistema de Gestión de Espacios Pedagógicos",
                    color = DoradoSuave,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta de Inicio de Sesión
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ingreso Institucional",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        mensajeExitoLocal = null
                        loginViewModel.limpiarError()
                    },
                    label = { Text("Correo institucional") },
                    placeholder = { Text("usuario@marcelapaz.cl") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = clave,
                    onValueChange = {
                        clave = it
                        mensajeExitoLocal = null
                        loginViewModel.limpiarError()
                    },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { claveVisible = !claveVisible }) {
                            Icon(
                                imageVector = if (claveVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Mostrar contraseña"
                            )
                        }
                    },
                    visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Alerta animada de error
                AnimatedVisibility(visible = uiState.mensajeError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.mensajeError ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Alerta animada de confirmación de recuperación de clave
                AnimatedVisibility(visible = mensajeExitoLocal != null) {
                    Surface(
                        color = Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mensajeExitoLocal ?: "",
                            color = VerdeAprobado,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        mensajeExitoLocal = null
                        loginViewModel.iniciarSesion(correo, clave)
                    },
                    enabled = !uiState.cargando,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VerdePetroleoPrimario),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (uiState.cargando) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                    } else {
                        Text("Ingresar al Sistema", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }
                }

                // Recuperación de contraseña y aviso de alta exclusiva por Coordinación
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextButton(onClick = { mostrarRecuperar = true }) {
                        Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("¿Olvidaste tu contraseña? Recuperar clave", fontSize = 12.sp)
                    }
                    Text(
                        text = "La creación de nuevas cuentas es gestionada exclusivamente por Coordinación Académica.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4 Perfiles de demostración para la defensa
        Text(
            text = "Accesos rápidos por rol (4 perfiles):",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        correo = "diego@marcelapaz.cl"
                        clave = "123456"
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("1. Docente", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        correo = "admin@marcelapaz.cl"
                        clave = "admin123"
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("2. Coordinador", fontSize = 12.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        correo = "directivo@marcelapaz.cl"
                        clave = "dir123"
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("3. Directivo", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        correo = "encargado@marcelapaz.cl"
                        clave = "sala123"
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("4. Encargado Sala", fontSize = 12.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (mostrarRecuperar) {
        DialogoRecuperarClave(
            correoInicial = correo,
            onDismiss = { mostrarRecuperar = false },
            onRecuperar = { correoRec, nuevaClave ->
                loginViewModel.recuperarClave(correoRec, nuevaClave)
                correo = correoRec.trim()
                clave = nuevaClave.trim()
                mensajeExitoLocal = "Contraseña restablecida para $correo."
                mostrarRecuperar = false
            }
        )
    }
}

@Composable
private fun DialogoRecuperarClave(
    correoInicial: String,
    onDismiss: () -> Unit,
    onRecuperar: (String, String) -> Unit
) {
    var correo by remember { mutableStateOf(correoInicial) }
    var nuevaClave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var errorForm by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recuperar Contraseña", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Ingresa tu correo institucional para restablecer tu clave de acceso.",
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it; errorForm = null },
                    label = { Text("Correo institucional") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevaClave,
                    onValueChange = { nuevaClave = it; errorForm = null },
                    label = { Text("Nueva contraseña") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmarClave,
                    onValueChange = { confirmarClave = it; errorForm = null },
                    label = { Text("Confirmar contraseña") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorForm != null) {
                    Text(errorForm!!, color = RojoRechazado, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        !correo.contains("@") -> errorForm = "Ingresa un correo registrado válido."
                        nuevaClave.trim().length < 6 -> errorForm = "Mínimo 6 caracteres."
                        nuevaClave != confirmarClave -> errorForm = "Las contraseñas no coinciden."
                        else -> onRecuperar(correo.trim(), nuevaClave.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VerdePetroleoPrimario)
            ) {
                Text("Restablecer", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
package com.example.MPAZ

import com.example.MPAZ.Data.ReservaRepository
import com.example.MPAZ.Data.remote.CuentaUsuarioDto
import com.example.MPAZ.Data.remote.FeriadoChileDto
import com.example.MPAZ.Data.remote.FeriadosApiService
import com.example.MPAZ.Data.remote.LoginRequestDto
import com.example.MPAZ.Data.remote.MpazApiService
import com.example.MPAZ.Data.remote.ReservaEspacioDto
import com.example.MPAZ.Logic.ValidadorReserva
import com.example.MPAZ.ViewModel.LoginViewModel
import com.example.MPAZ.ViewModel.ReservaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class MpazUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- 1. PRUEBAS DE VALIDACIÓN DE CREDENCIALES ---
    @Test
    fun validarCredenciales_correoVacio_retornaError() {
        val error = ValidadorReserva.validarCredenciales("", "123456")
        assertEquals("Debe ingresar su correo institucional.", error)
    }

    @Test
    fun validarCredenciales_formatoInvalido_retornaError() {
        val error = ValidadorReserva.validarCredenciales("usuariomarcelapaz", "123456")
        assertEquals("Formato de correo inválido.", error)
    }

    @Test
    fun validarCredenciales_claveCorta_retornaError() {
        val error = ValidadorReserva.validarCredenciales("diego@marcelapaz.cl", "123")
        assertEquals("La contraseña debe tener al menos 6 caracteres.", error)
    }

    @Test
    fun validarCredenciales_datosCorrectos_retornaNull() {
        val error = ValidadorReserva.validarCredenciales("diego@marcelapaz.cl", "123456")
        assertNull(error)
    }

    // --- 2. PRUEBAS DE VALIDACIÓN DE FORMULARIO Y FECHAS ---
    @Test
    fun validarFormatoFecha_fechasValidasEInvalidas() {
        assertTrue(ValidadorReserva.validarFormatoFecha("2026-12-10"))
        assertFalse(ValidadorReserva.validarFormatoFecha("10-12-2026"))
        assertFalse(ValidadorReserva.validarFormatoFecha("2026-15-40"))
        assertFalse(ValidadorReserva.validarFormatoFecha(""))
    }

    @Test
    fun validarFormularioReserva_motivoCorto_retornaError() {
        val error = ValidadorReserva.validarFormularioReserva("SALA-CRA", "M1", "2026-12-10", "abc")
        assertNotNull(error)
    }

    @Test
    fun validarFormularioReserva_camposValidos_retornaNull() {
        val error = ValidadorReserva.validarFormularioReserva(
            "SALA-CRA",
            "M1",
            "2026-12-10",
            "Taller de lectura 5° Básico"
        )
        assertNull(error)
    }

    @Test
    fun buscarFeriadoEnFecha_detectaFeriadoCorrectamente() {
        val feriados = listOf(
            FeriadoChileDto("Inmaculada Concepción", "2026-12-08", "Religioso", "1"),
            FeriadoChileDto("Navidad", "2026-12-25", "Religioso", "1")
        )
        val encontrado = ValidadorReserva.buscarFeriadoEnFecha("2026-12-08", feriados)
        assertNotNull(encontrado)
        assertEquals("Inmaculada Concepción", encontrado?.nombre)
        assertNull(ValidadorReserva.buscarFeriadoEnFecha("2026-12-10", feriados))
    }

    // --- 3. PRUEBAS DE REPOSITORIO Y GESTIÓN DE USUARIOS ---
    @Test
    fun repositorio_catalogoSalasYModulos_noEstanVacios() {
        val repo = ReservaRepository(FakeMpazApi(), FakeFeriadosApi(), null)
        assertEquals(4, repo.obtenerCatalogoSalas().size)
        assertEquals(4, repo.obtenerModulosHorarios().size)
    }

    @Test
    fun repositorio_crearYEliminarUsuario_funcionaCorrectamente() {
        val repo = ReservaRepository(FakeMpazApi(), FakeFeriadosApi(), null)
        val creacion = repo.crearUsuario("Profesora Ana", "ana@marcelapaz.cl", "clave123", "DOCENTE")
        assertTrue(creacion.isSuccess)
        assertTrue(repo.listarUsuarios().any { it.correo == "ana@marcelapaz.cl" })

        val eliminacion = repo.eliminarUsuario("ana@marcelapaz.cl")
        assertTrue(eliminacion.isSuccess)
        assertFalse(repo.listarUsuarios().any { it.correo == "ana@marcelapaz.cl" })
    }

    @Test
    fun repositorio_eliminarAdminPrincipal_estaProtegido() {
        val repo = ReservaRepository(FakeMpazApi(), FakeFeriadosApi(), null)
        val res = repo.eliminarUsuario("admin@marcelapaz.cl")
        assertTrue(res.isFailure)
    }

    // --- 4. PRUEBAS DE VIEWMODELS (LOGIN Y RESERVAS) ---
    @Test
    fun loginViewModel_credencialesValidas_autenticaUsuario() = runTest {
        val repo = ReservaRepository(FakeMpazApi(), FakeFeriadosApi(), null)
        val vm = LoginViewModel(repo)

        vm.iniciarSesion("diego@marcelapaz.cl", "123456")
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.usuarioAutenticado)
        assertEquals("DOCENTE", vm.uiState.value.usuarioAutenticado?.perfil)
        assertNull(vm.uiState.value.mensajeError)
    }

    @Test
    fun loginViewModel_credencialesInvalidas_muestraError() = runTest {
        val repo = ReservaRepository(FakeMpazApi(), FakeFeriadosApi(), null)
        val vm = LoginViewModel(repo)

        vm.iniciarSesion("noexiste@marcelapaz.cl", "wrongpass")
        advanceUntilIdle()

        assertNull(vm.uiState.value.usuarioAutenticado)
        assertNotNull(vm.uiState.value.mensajeError)
    }

    @Test
    fun reservaViewModel_registrarAprobarYEliminarReserva_actualizaEstado() = runTest {
        val fakeApi = FakeMpazApi()
        val repo = ReservaRepository(fakeApi, FakeFeriadosApi(), null)
        val vm = ReservaViewModel(repo)
        advanceUntilIdle()

        val sala = repo.obtenerCatalogoSalas().first()
        val modulo = repo.obtenerModulosHorarios().first()

        vm.registrarReserva(
            sala = sala,
            modulo = modulo,
            fecha = "2026-12-15",
            motivo = "Evaluación semestral de lenguaje",
            correoUsuario = "diego@marcelapaz.cl",
            nombreUsuario = "Diego Bustamante"
        )
        advanceUntilIdle()

        assertFalse(vm.uiState.value.esError)
        assertTrue(vm.uiState.value.reservas.any { it.fechaSolicitud == "2026-12-15" })

        vm.gestionarEstado("RES-001", "APROBADA")
        advanceUntilIdle()
        assertEquals("APROBADA", vm.uiState.value.reservas.first { it.codigoReserva == "RES-001" }.estadoActual)

        vm.eliminarSolicitud("RES-001")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.reservas.none { it.codigoReserva == "RES-001" })
    }

    @Test
    fun reservaViewModel_verificarFechaFeriado_activaAlerta() = runTest {
        val repo = ReservaRepository(FakeMpazApi(), FakeFeriadosApi(), null)
        val vm = ReservaViewModel(repo)
        advanceUntilIdle()

        vm.verificarFechaFeriado("2026-12-25")
        assertTrue(vm.uiState.value.alertaFeriado?.contains("Navidad") == true)
    }

    // --- FAKES PARA AISLAR RED EN PRUEBAS UNITARIAS ---
    private class FakeMpazApi : MpazApiService {
        private val db = mutableListOf(
            ReservaEspacioDto(
                codigoReserva = "RES-001",
                salaId = "SALA-CRA",
                nombreSala = "Biblioteca CRA Marcela Paz",
                bloqueHorario = "Bloque 1",
                fechaSolicitud = "2026-12-03",
                correoSolicitante = "diego@marcelapaz.cl",
                nombreSolicitante = "Diego Bustamante",
                motivoUso = "Lectura guiada",
                estadoActual = "PENDIENTE"
            )
        )

        override suspend fun login(request: LoginRequestDto): Response<CuentaUsuarioDto> {
            return if (request.correo == "diego@marcelapaz.cl" && request.clave == "123456") {
                Response.success(CuentaUsuarioDto(1, request.correo, "Diego Bustamante", "DOCENTE"))
            } else {
                Response.error(401, "No autorizado".toResponseBody())
            }
        }

        override suspend fun listarReservas(): Response<List<ReservaEspacioDto>> =
            Response.success(db.toList())

        override suspend fun listarReservasUsuario(correo: String): Response<List<ReservaEspacioDto>> {
            TODO("Not yet implemented")
        }

        override suspend fun crearReserva(reserva: ReservaEspacioDto): Response<ReservaEspacioDto> {
            val nueva = reserva.copy(codigoReserva = "RES-00${db.size + 1}")
            db.add(nueva)
            return Response.success(nueva)
        }

        override suspend fun cambiarEstado(codigo: String, estadoMap: Map<String, String>): Response<ReservaEspacioDto> {
            val idx = db.indexOfFirst { it.codigoReserva == codigo }
            if (idx == -1) return Response.error(404, "No existe".toResponseBody())
            val actualizada = db[idx].copy(estadoActual = estadoMap["estado"] ?: "PENDIENTE")
            db[idx] = actualizada
            return Response.success(actualizada)
        }

        override suspend fun eliminarReserva(codigo: String): Response<Unit> {
            db.removeAll { it.codigoReserva == codigo }
            return Response.success(Unit)
        }
    }

    private class FakeFeriadosApi : FeriadosApiService {
        override suspend fun obtenerFeriadosChile(): Response<List<FeriadoChileDto>> =
            Response.success(listOf(FeriadoChileDto("Navidad", "2026-12-25", "Religioso", "1")))
    }
}
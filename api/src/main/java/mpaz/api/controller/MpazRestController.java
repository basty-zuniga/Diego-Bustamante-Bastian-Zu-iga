package mpaz.api.controller;

import jakarta.annotation.PostConstruct;
import mpaz.api.model.CuentaUsuario;
import mpaz.api.model.ReservaEspacio;
import mpaz.api.repository.CuentaUsuarioRepository;
import mpaz.api.repository.ReservaEspacioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mpaz")
@CrossOrigin(origins = "*")
public class MpazRestController {

    private final CuentaUsuarioRepository usuarioRepo;
    private final ReservaEspacioRepository reservaRepo;

    public MpazRestController(CuentaUsuarioRepository usuarioRepo, ReservaEspacioRepository reservaRepo) {
        this.usuarioRepo = usuarioRepo;
        this.reservaRepo = reservaRepo;
    }

    @PostConstruct
    public void inicializarDatosBase() {
        if (usuarioRepo.count() == 0) {
            usuarioRepo.save(new CuentaUsuario("admin@marcelapaz.cl", "admin123", "Coordinación Académica", "COORDINADOR"));
            usuarioRepo.save(new CuentaUsuario("diego@marcelapaz.cl", "123456", "Diego Bustamante", "DOCENTE"));
            usuarioRepo.save(new CuentaUsuario("bastian@marcelapaz.cl", "123456", "Bastián Zúñiga", "DOCENTE"));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> verificarEstado() {
        return ResponseEntity.ok(Map.of(
                "servicio", "Microservicio Escuela Marcela Paz",
                "estado", "ACTIVO"
        ));
    }

    @PostMapping("/auth/ingresar")
    public ResponseEntity<?> iniciarSesion(@RequestBody Map<String, String> credenciales) {
        String correo = credenciales.getOrDefault("correo", "").trim();
        String clave = credenciales.getOrDefault("clave", "").trim();

        return usuarioRepo.findByCorreoAndClave(correo, clave)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Credenciales institucionales inválidas")));
    }

    @GetMapping("/reservas")
    public List<ReservaEspacio> obtenerTodasLasReservas() {
        return reservaRepo.findAll();
    }

    @GetMapping("/reservas/usuario/{correo}")
    public List<ReservaEspacio> obtenerReservasPorUsuario(@PathVariable String correo) {
        return reservaRepo.findByCorreoSolicitante(correo);
    }

    @PostMapping("/reservas")
    public ResponseEntity<?> crearReserva(@RequestBody ReservaEspacio nueva) {
        boolean ocupado = reservaRepo.existsBySalaIdAndFechaSolicitudAndBloqueHorarioAndEstadoActual(
                nueva.getSalaId(), nueva.getFechaSolicitud(), nueva.getBloqueHorario(), "APROBADA"
        );
        if (ocupado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "El espacio ya está aprobado para otro docente en ese bloque."));
        }
        if (nueva.getCodigoReserva() == null || nueva.getCodigoReserva().isBlank()) {
            nueva.setCodigoReserva("RES-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        nueva.setEstadoActual("PENDIENTE");
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaRepo.save(nueva));
    }

    @PutMapping("/reservas/{codigo}/estado")
    public ResponseEntity<?> actualizarEstadoReserva(
            @PathVariable String codigo,
            @RequestBody Map<String, String> body
    ) {
        String nuevoEstado = body.get("estado");
        return reservaRepo.findById(codigo)
                .<ResponseEntity<?>>map(reserva -> {
                    reserva.setEstadoActual(nuevoEstado);
                    return ResponseEntity.ok(reservaRepo.save(reserva));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/reservas/{codigo}")
    public ResponseEntity<?> eliminarReserva(@PathVariable String codigo) {
        if (!reservaRepo.existsById(codigo)) {
            return ResponseEntity.notFound().build();
        }
        reservaRepo.deleteById(codigo);
        return ResponseEntity.ok(Map.of("mensaje", "Reserva eliminada correctamente"));
    }
}
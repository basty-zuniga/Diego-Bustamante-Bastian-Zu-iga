package mpaz.api.repository;

import mpaz.api.model.ReservaEspacio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservaEspacioRepository extends JpaRepository<ReservaEspacio, String> {
    List<ReservaEspacio> findByCorreoSolicitante(String correoSolicitante);
    boolean existsBySalaIdAndFechaSolicitudAndBloqueHorarioAndEstadoActual(
            String salaId, String fechaSolicitud, String bloqueHorario, String estadoActual
    );
}
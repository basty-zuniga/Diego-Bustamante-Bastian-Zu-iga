package mpaz.api.repository;

import mpaz.api.model.CuentaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CuentaUsuarioRepository extends JpaRepository<CuentaUsuario, Long> {
    Optional<CuentaUsuario> findByCorreoAndClave(String correo, String clave);
}
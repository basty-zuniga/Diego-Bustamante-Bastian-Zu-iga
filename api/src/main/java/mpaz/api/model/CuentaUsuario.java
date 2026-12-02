package mpaz.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cuentas_usuarios")
public class CuentaUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String correo;

    @Column(nullable = false)
    private String clave;

    @Column(nullable = false)
    private String nombreCompleto;

    @Column(nullable = false)
    private String perfil; // "DOCENTE" o "COORDINADOR"

    public CuentaUsuario() {}

    public CuentaUsuario(String correo, String clave, String nombreCompleto, String perfil) {
        this.correo = correo;
        this.clave = clave;
        this.nombreCompleto = nombreCompleto;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
}
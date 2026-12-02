package mpaz.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "reservas_espacios")
public class ReservaEspacio {

    @Id
    private String codigoReserva;

    private String salaId;
    private String nombreSala;
    private String bloqueHorario;
    private String fechaSolicitud;
    private String correoSolicitante;
    private String nombreSolicitante;
    private String motivoUso;
    private String estadoActual; // "PENDIENTE", "APROBADA", "RECHAZADA"

    public ReservaEspacio() {}

    public String getCodigoReserva() { return codigoReserva; }
    public void setCodigoReserva(String codigoReserva) { this.codigoReserva = codigoReserva; }
    public String getSalaId() { return salaId; }
    public void setSalaId(String salaId) { this.salaId = salaId; }
    public String getNombreSala() { return nombreSala; }
    public void setNombreSala(String nombreSala) { this.nombreSala = nombreSala; }
    public String getBloqueHorario() { return bloqueHorario; }
    public void setBloqueHorario(String bloqueHorario) { this.bloqueHorario = bloqueHorario; }
    public String getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(String fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public String getCorreoSolicitante() { return correoSolicitante; }
    public void setCorreoSolicitante(String correoSolicitante) { this.correoSolicitante = correoSolicitante; }
    public String getNombreSolicitante() { return nombreSolicitante; }
    public void setNombreSolicitante(String nombreSolicitante) { this.nombreSolicitante = nombreSolicitante; }
    public String getMotivoUso() { return motivoUso; }
    public void setMotivoUso(String motivoUso) { this.motivoUso = motivoUso; }
    public String getEstadoActual() { return estadoActual; }
    public void setEstadoActual(String estadoActual) { this.estadoActual = estadoActual; }
}
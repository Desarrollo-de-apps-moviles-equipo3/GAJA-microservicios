package com.gaja.reservas.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_email", nullable = false)
    private String usuarioEmail;

    @Column(nullable = false)
    private String espacio;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "horario", nullable = false)
    private String horario;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(name = "motivo_rechazo", length = 200)
    private String motivoRechazo;

    @Column(name = "afectada_por_bloqueo", nullable = false, columnDefinition = "boolean default false")
    private boolean afectadaPorBloqueo = false;

    @Column(name = "motivo_bloqueo", length = 200)
    private String motivoBloqueo;

    @Column(name = "recordatorio_alerta_enviado", nullable = false, columnDefinition = "boolean default false")
    private boolean recordatorioAlertaEnviado = false;

    @Column(name = "recordatorio_correo_enviado", nullable = false, columnDefinition = "boolean default false")
    private boolean recordatorioCorreoEnviado = false;

    /** Oculta la reserva solo en la lista de su dueño; el administrador conserva el historial. */
    @Column(name = "oculta_para_usuario", nullable = false, columnDefinition = "boolean default false")
    private boolean ocultaParaUsuario = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReserva estado = EstadoReserva.PENDIENTE;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    public Reserva() {
    }

    @PrePersist
    public void alCrear() {
        if (creadaEn == null) {
            creadaEn = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }

    public String getEspacio() {
        return espacio;
    }

    public void setEspacio(String espacio) {
        this.espacio = espacio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    public boolean isAfectadaPorBloqueo() {
        return afectadaPorBloqueo;
    }

    public void setAfectadaPorBloqueo(boolean afectadaPorBloqueo) {
        this.afectadaPorBloqueo = afectadaPorBloqueo;
    }

    public String getMotivoBloqueo() {
        return motivoBloqueo;
    }

    public void setMotivoBloqueo(String motivoBloqueo) {
        this.motivoBloqueo = motivoBloqueo;
    }

    public boolean isRecordatorioAlertaEnviado() {
        return recordatorioAlertaEnviado;
    }

    public void setRecordatorioAlertaEnviado(boolean recordatorioAlertaEnviado) {
        this.recordatorioAlertaEnviado = recordatorioAlertaEnviado;
    }

    public boolean isRecordatorioCorreoEnviado() {
        return recordatorioCorreoEnviado;
    }

    public void setRecordatorioCorreoEnviado(boolean recordatorioCorreoEnviado) {
        this.recordatorioCorreoEnviado = recordatorioCorreoEnviado;
    }

    public boolean isOcultaParaUsuario() {
        return ocultaParaUsuario;
    }

    public void setOcultaParaUsuario(boolean ocultaParaUsuario) {
        this.ocultaParaUsuario = ocultaParaUsuario;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }
}

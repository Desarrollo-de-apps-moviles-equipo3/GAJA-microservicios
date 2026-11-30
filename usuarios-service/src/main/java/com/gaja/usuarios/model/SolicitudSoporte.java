package com.gaja.usuarios.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "solicitud_soporte")
public class SolicitudSoporte {
    public enum Estado { NUEVA, EN_REVISION, RESUELTA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private String correo;

    @Column(nullable = false, length = 80)
    private String categoria;

    @Column(length = 100)
    private String asunto;

    private Long reservaId;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado = Estado.NUEVA;

    @Column(length = 500)
    private String respuesta;

    @Column(nullable = false)
    private Instant creadaEn = Instant.now();

    protected SolicitudSoporte() {}

    public SolicitudSoporte(Long usuarioId, String correo, String asunto, String categoria,
                             String descripcion, Long reservaId) {
        this.usuarioId = usuarioId;
        this.correo = correo;
        this.asunto = asunto;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.reservaId = reservaId;
    }

    public void responder(String respuesta) {
        this.respuesta = respuesta;
        this.estado = Estado.EN_REVISION;
    }

    public void resolver() {
        this.estado = Estado.RESUELTA;
    }

    public Long getId() { return id; }
    public String getCorreo() { return correo; }
    public String getAsunto() { return asunto == null ? categoria : asunto; }
    public Long getReservaId() { return reservaId; }
    public String getCategoria() { return categoria; }
    public String getDescripcion() { return descripcion; }
    public Estado getEstado() { return estado; }
    public String getRespuesta() { return respuesta; }
    public Instant getCreadaEn() { return creadaEn; }
}

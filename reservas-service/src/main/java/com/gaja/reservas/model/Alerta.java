package com.gaja.reservas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_email", nullable = false)
    private String usuarioEmail;

    @Column(name = "reserva_id")
    private Long reservaId;

    @Column(nullable = false, length = 500)
    private String mensaje;

    @Column(nullable = false)
    private boolean leida = false;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @JsonIgnore
    @Enumerated(EnumType.STRING)
    private TipoPushReserva pushTipo;

    @JsonIgnore
    private Instant pushProximoIntento;

    @JsonIgnore
    private Instant pushHasta;

    public TipoPushReserva getPushTipo() { return pushTipo; }
    public Instant getPushProximoIntento() { return pushProximoIntento; }
    public Instant getPushHasta() { return pushHasta; }

    public void prepararPush(TipoPushReserva tipo, Instant ahora, Instant hasta) {
        pushTipo = tipo;
        pushProximoIntento = ahora;
        pushHasta = hasta;
    }

    public Alerta() {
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

    public Long getReservaId() {
        return reservaId;
    }

    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public boolean isLeida() {
        return leida;
    }

    public void setLeida(boolean leida) {
        this.leida = leida;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }
}
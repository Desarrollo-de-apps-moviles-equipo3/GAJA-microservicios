package com.gaja.reservas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dispositivos_push", indexes = @Index(columnList = "usuario_email"))
public class DispositivoPush {

    @Id
    private UUID vinculo;

    @Column(name = "usuario_email", nullable = false, updatable = false)
    private String usuarioEmail;

    @Column(nullable = false, length = 1024)
    private String token;

    @Column(nullable = false)
    private Instant actualizadoEn;

    protected DispositivoPush() { }

    public DispositivoPush(UUID vinculo, String email, String token, Instant actualizadoEn) {
        this.vinculo = vinculo;
        this.usuarioEmail = email;
        this.token = token;
        this.actualizadoEn = actualizadoEn;
    }

    public void renovar(String token, Instant actualizadoEn) {
        this.token = token;
        this.actualizadoEn = actualizadoEn;
    }

    public UUID getVinculo() { return vinculo; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public String getToken() { return token; }
}

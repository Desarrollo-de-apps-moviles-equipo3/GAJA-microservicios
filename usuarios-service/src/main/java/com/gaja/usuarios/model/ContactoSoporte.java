package com.gaja.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Datos de contacto de soporte que ve el usuario. Siempre hay una sola fila (id 1). */
@Entity
@Table(name = "contacto_soporte")
public class ContactoSoporte {

    @Id
    private Long id = 1L;

    @Column(nullable = false, length = 120)
    private String correo;

    @Column(nullable = false, length = 40)
    private String telefono;

    @Column(nullable = false, length = 120)
    private String horario;

    protected ContactoSoporte() {}

    public ContactoSoporte(String correo, String telefono, String horario) {
        this.correo = correo;
        this.telefono = telefono;
        this.horario = horario;
    }

    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getHorario() { return horario; }

    public void actualizar(String correo, String telefono, String horario) {
        this.correo = correo;
        this.telefono = telefono;
        this.horario = horario;
    }
}
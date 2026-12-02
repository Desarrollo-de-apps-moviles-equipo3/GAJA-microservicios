package com.gaja.espacios.security;

public record AuthUser(Long id, String email, String rol) {

    public static final String ADMIN = "Administrador";

    public boolean esAdmin() {
        return ADMIN.equals(rol);
    }
}

package com.gaja.usuarios.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lo usan espacios y reservas para saber si una sesión sigue vigente.
 * No hace nada por sí mismo: el AuthInterceptor ya responde 401 si el token no sirve o la sesión
 * fue cerrada. Si la petición llega hasta aquí, la sesión está vigente.
 */
@RestController
@RequestMapping("/api/sesion")
public class SesionController {

    @GetMapping("/vigente")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vigente() {
        // Sin cuerpo: 204 significa "sigue vigente".
    }
}

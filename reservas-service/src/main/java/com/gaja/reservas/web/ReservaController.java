package com.gaja.reservas.web;

import com.gaja.reservas.security.AuthContext;

import com.gaja.reservas.security.RequiereAdmin;

import com.gaja.reservas.dto.CrearReservaRequest;
import com.gaja.reservas.dto.AgendaReservaResponse;
import com.gaja.reservas.dto.ReglasReservaResponse;
import com.gaja.reservas.dto.ActualizarReglasReservaRequest;
import com.gaja.reservas.model.Reserva;
import com.gaja.reservas.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import com.gaja.reservas.dto.ActualizarEstadoRequest;
import com.gaja.reservas.dto.ActualizarAfectacionBloqueoRequest;
import com.gaja.reservas.model.EstadoReserva;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @RequiereAdmin
    @GetMapping
    public List<Reserva> listar(
            @RequestParam(required = false) EstadoReserva estado
    ) {
        return reservaService.listar(estado);
    }

    @GetMapping("/reglas")
    public ReglasReservaResponse obtenerReglas() {
        return reservaService.obtenerReglas();
    }

    @RequiereAdmin
    @PutMapping("/reglas")
    public ReglasReservaResponse actualizarReglas(
            @Valid @RequestBody ActualizarReglasReservaRequest request
    ) {
        return reservaService.actualizarReglas(request);
    }

    @PostMapping
    public ResponseEntity<Reserva> crear(
            @Valid @RequestBody CrearReservaRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        AuthContext.exigirMismoCorreoOAdmin(request.getUsuarioEmail());
        Reserva reservaCreada = reservaService.crearReserva(request, authorization);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reservaCreada);
    }

    @GetMapping("/usuario")
    public List<Reserva> listarPorUsuario(
            @RequestParam String email
    ) {
        AuthContext.exigirMismoCorreoOAdmin(email);
        return reservaService.listarPorUsuario(email);
    
    }

    @GetMapping("/disponibilidad")
    public List<String> listarHorariosOcupados(
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate fecha,

        @RequestParam
        String espacio
    ) {
        return reservaService.listarHorariosOcupados(fecha, espacio);
    }

    @GetMapping("/agenda")
    public List<AgendaReservaResponse> listarAgenda(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return reservaService.listarAgenda(desde, hasta);
    }
    
    @PatchMapping("/{id}/cancelar")
    public Reserva cancelar(
        @PathVariable Long id,
        @RequestParam String email
    ) {
        AuthContext.exigirMismoCorreoOAdmin(email);
        return reservaService.cancelarReserva(id, email);

    }

    @PatchMapping("/{id}/ocultar")
    public Reserva ocultarParaUsuario(
            @PathVariable Long id,
            @RequestParam String email
    ) {
        AuthContext.exigirMismoCorreoOAdmin(email);
        return reservaService.ocultarParaUsuario(id, email);
    }


    @RequiereAdmin
    @PatchMapping("/{id}/estado")
    public Reserva actualizarEstado(    
        @PathVariable Long id,
        @Valid @RequestBody ActualizarEstadoRequest request
    ) {
        return reservaService.actualizarEstado(
                id,
                request.getEstado(),
                request.getMotivoRechazo()
        );
    }

    @RequiereAdmin
    @PatchMapping("/{id}/afectacion-bloqueo")
    public Reserva actualizarAfectacionPorBloqueo(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarAfectacionBloqueoRequest request
    ) {
        return reservaService.actualizarAfectacionPorBloqueo(
                id,
                request.afectada(),
                request.motivoBloqueo()
        );
    }

}

package com.gaja.reservas.service;

import java.time.LocalDate;
import java.util.List;

/** Consulta los bloqueos del servicio de espacios antes de aceptar una reserva. */
public interface BloqueosClient {
    List<String> horariosBloqueados(LocalDate fecha, String espacioNombre, String authorization);
}

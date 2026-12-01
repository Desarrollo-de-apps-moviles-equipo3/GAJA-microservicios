package com.gaja.reservas.service;

import com.gaja.reservas.dto.ReporteDemandaResponse;
import com.gaja.reservas.dto.ReporteGrupoResponse;
import com.gaja.reservas.dto.ReporteReservasResponse;
import com.gaja.reservas.model.EstadoReserva;
import com.gaja.reservas.model.Reserva;
import com.gaja.reservas.repo.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReportesService {

    private static final DateTimeFormatter HORA_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final List<EstadoReserva> ACTIVAS =
            List.of(EstadoReserva.PENDIENTE, EstadoReserva.APROBADA);

    private final ReservaRepository reservaRepository;

    public ReportesService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @Transactional(readOnly = true)
    public ReporteReservasResponse generar(String periodo, LocalDate fecha, String agrupacion) {
        String periodoNormalizado = normalizarPeriodo(periodo);
        String agrupacionNormalizada = normalizarAgrupacion(agrupacion);
        LocalDate referencia = fecha == null ? LocalDate.now(java.time.ZoneId.of("America/Santiago")) : fecha;
        RangoFechas rango = rango(periodoNormalizado, referencia);
        List<Reserva> reservas = reservaRepository
                .findByFechaBetweenOrderByFechaAscHorarioAsc(rango.desde(), rango.hasta());

        Function<Reserva, String> clave = agrupacionNormalizada.equals("ESPACIO")
                ? Reserva::getEspacio
                : Reserva::getUsuarioEmail;
        List<ReporteGrupoResponse> grupos = reservas.stream()
                .collect(Collectors.groupingBy(clave, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> resumenGrupo(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(ReporteGrupoResponse::total).reversed()
                        .thenComparing(ReporteGrupoResponse::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();

        Map<LocalTime, Long> demanda = new TreeMap<>();
        reservas.stream()
                .filter(reserva -> ACTIVAS.contains(reserva.getEstado()))
                .forEach(reserva -> acumularDemanda(reserva, demanda));
        List<ReporteDemandaResponse> horas = demanda.entrySet().stream()
                .map(entry -> new ReporteDemandaResponse(entry.getKey().format(HORA_FORMAT), entry.getValue()))
                .sorted(Comparator.comparingLong(ReporteDemandaResponse::reservas).reversed()
                        .thenComparing(ReporteDemandaResponse::hora))
                .toList();

        return new ReporteReservasResponse(
                periodoNormalizado,
                agrupacionNormalizada,
                rango.desde(),
                rango.hasta(),
                reservas.size(),
                contar(reservas, EstadoReserva.PENDIENTE),
                contar(reservas, EstadoReserva.APROBADA),
                contar(reservas, EstadoReserva.RECHAZADA),
                contar(reservas, EstadoReserva.CANCELADA),
                grupos,
                horas
        );
    }

    private ReporteGrupoResponse resumenGrupo(String nombre, List<Reserva> reservas) {
        return new ReporteGrupoResponse(
                nombre,
                reservas.size(),
                contar(reservas, EstadoReserva.PENDIENTE),
                contar(reservas, EstadoReserva.APROBADA),
                contar(reservas, EstadoReserva.RECHAZADA),
                contar(reservas, EstadoReserva.CANCELADA)
        );
    }

    private long contar(List<Reserva> reservas, EstadoReserva estado) {
        return reservas.stream().filter(reserva -> reserva.getEstado() == estado).count();
    }

    private void acumularDemanda(Reserva reserva, Map<LocalTime, Long> demanda) {
        try {
            String[] partes = reserva.getHorario().split("-");
            if (partes.length != 2) return;
            LocalDateTime inicio = LocalDateTime.of(reserva.getFecha(), LocalTime.parse(partes[0].trim()));
            LocalDateTime fin = LocalDateTime.of(reserva.getFecha(), LocalTime.parse(partes[1].trim()));
            for (LocalDateTime hora = inicio.withMinute(0).withSecond(0).withNano(0);
                 hora.isBefore(fin);
                 hora = hora.plusHours(1)) {
                demanda.merge(hora.toLocalTime(), 1L, Long::sum);
            }
        } catch (RuntimeException ignored) {
            // Un horario antiguo mal formado no debe inutilizar todo el reporte.
        }
    }

    private RangoFechas rango(String periodo, LocalDate fecha) {
        return switch (periodo) {
            case "DIARIO" -> new RangoFechas(fecha, fecha);
            case "SEMANAL" -> {
                LocalDate lunes = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                yield new RangoFechas(lunes, lunes.plusDays(6));
            }
            case "ANUAL" -> new RangoFechas(fecha.withDayOfYear(1), fecha.withDayOfYear(1).plusYears(1).minusDays(1));
            default -> new RangoFechas(fecha.withDayOfMonth(1), fecha.with(TemporalAdjusters.lastDayOfMonth()));
        };
    }

    private String normalizarPeriodo(String value) {
        if (value == null || value.isBlank()) return "MENSUAL";
        String normalized = value.trim().toUpperCase(java.util.Locale.ROOT);
        if (normalized.equals("DIARIO") || normalized.equals("SEMANAL")
                || normalized.equals("MENSUAL") || normalized.equals("ANUAL")) return normalized;
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Período no válido. Usa DIARIO, SEMANAL, MENSUAL o ANUAL");
    }

    private String normalizarAgrupacion(String value) {
        if (value == null || value.isBlank()) return "USUARIO";
        String normalized = value.trim().toUpperCase(java.util.Locale.ROOT);
        if (normalized.equals("USUARIO") || normalized.equals("ESPACIO")) return normalized;
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Agrupación no válida. Usa USUARIO o ESPACIO");
    }

    private record RangoFechas(LocalDate desde, LocalDate hasta) { }
}

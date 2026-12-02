package com.gaja.reservas.web;

import com.gaja.reservas.dto.ReporteReservasResponse;
import com.gaja.reservas.security.RequiereAdmin;
import com.gaja.reservas.service.ReportePdfService;
import com.gaja.reservas.service.ReportesService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reportes/reservas")
public class ReportesController {

    private final ReportesService reportesService;
    private final ReportePdfService pdfService;

    public ReportesController(ReportesService reportesService, ReportePdfService pdfService) {
        this.reportesService = reportesService;
        this.pdfService = pdfService;
    }

    /** Ejemplo: /api/reportes/reservas?periodo=MENSUAL&fecha=2026-11-30&agrupacion=USUARIO */
    @RequiereAdmin
    @GetMapping
    public ReporteReservasResponse obtener(
            @RequestParam(defaultValue = "MENSUAL") String periodo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "USUARIO") String agrupacion
    ) {
        return reportesService.generar(periodo, fecha, agrupacion);
    }

    /** Descarga un PDF del mismo reporte que entrega la ruta JSON. */
    @RequiereAdmin
    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarPdf(
            @RequestParam(defaultValue = "MENSUAL") String periodo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "USUARIO") String agrupacion
    ) {
        ReporteReservasResponse reporte = reportesService.generar(periodo, fecha, agrupacion);
        String filename = "gaja-reporte-" + reporte.agrupacion().toLowerCase(java.util.Locale.ROOT)
                + "-" + reporte.desde() + "-" + reporte.hasta() + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdfService.generar(reporte));
    }
}

package com.gaja.reservas.service;

import com.gaja.reservas.dto.ReporteDemandaResponse;
import com.gaja.reservas.dto.ReporteGrupoResponse;
import com.gaja.reservas.dto.ReporteReservasResponse;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Genera un PDF sencillo con las herramientas del JDK, sin añadir dependencias externas. */
@Service
public class ReportePdfService {

    public byte[] generar(ReporteReservasResponse reporte) {
        List<String> lineas = new ArrayList<>();
        lineas.add("GAJA - Reporte de reservas");
        lineas.add("Periodo: " + reporte.periodo() + "   Desde: " + reporte.desde() + "   Hasta: " + reporte.hasta());
        lineas.add("Agrupacion: " + reporte.agrupacion());
        lineas.add("");
        lineas.add("Resumen general");
        lineas.add("Total: " + reporte.totalReservas() + " | Pendientes: " + reporte.pendientes()
                + " | Aprobadas: " + reporte.aprobadas() + " | Rechazadas: " + reporte.rechazadas()
                + " | Canceladas: " + reporte.canceladas());
        lineas.add("");
        lineas.add(reporte.agrupacion().equals("ESPACIO") ? "Detalle por espacio" : "Detalle por usuario");
        if (reporte.agrupaciones().isEmpty()) {
            lineas.add("No hay reservas en el periodo seleccionado.");
        } else {
            for (ReporteGrupoResponse grupo : reporte.agrupaciones()) {
                lineas.add("- " + grupo.nombre());
                lineas.add("  Total " + grupo.total() + ", pendientes " + grupo.pendientes()
                        + ", aprobadas " + grupo.aprobadas() + ", rechazadas " + grupo.rechazadas()
                        + ", canceladas " + grupo.canceladas());
            }
        }
        lineas.add("");
        lineas.add("Horas de mayor demanda (pendientes y aprobadas)");
        if (reporte.horariosMayorDemanda().isEmpty()) {
            lineas.add("No hay reservas activas en el periodo seleccionado.");
        } else {
            for (ReporteDemandaResponse hora : reporte.horariosMayorDemanda()) {
                lineas.add(hora.hora() + " - " + hora.reservas() + " reserva(s)");
            }
        }

        return crearPdf(lineas);
    }

    private byte[] crearPdf(List<String> lineas) {
        List<String> renglones = lineas.stream()
                .flatMap(linea -> envolver(linea, 88).stream())
                .toList();
        List<List<String>> paginas = new ArrayList<>();
        for (int inicio = 0; inicio < renglones.size(); inicio += 48) {
            paginas.add(renglones.subList(inicio, Math.min(inicio + 48, renglones.size())));
        }
        if (paginas.isEmpty()) paginas.add(List.of("Reporte sin contenido"));

        int fontId = 3 + paginas.size() * 2;
        byte[][] objetos = new byte[fontId + 1][];
        StringBuilder referenciasPaginas = new StringBuilder();
        for (int i = 0; i < paginas.size(); i++) {
            int pageId = 3 + i * 2;
            int streamId = pageId + 1;
            referenciasPaginas.append(pageId).append(" 0 R ");
            objetos[pageId] = iso("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 " + fontId + " 0 R >> >> /Contents " + streamId + " 0 R >>");

            byte[] contenido = contenidoPagina(paginas.get(i));
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            escribir(stream, iso("<< /Length " + contenido.length + " >>\nstream\n"));
            escribir(stream, contenido);
            escribir(stream, iso("\nendstream"));
            objetos[streamId] = stream.toByteArray();
        }
        objetos[1] = iso("<< /Type /Catalog /Pages 2 0 R >>");
        objetos[2] = iso("<< /Type /Pages /Kids [" + referenciasPaginas + "] /Count " + paginas.size() + " >>");
        objetos[fontId] = iso("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        escribir(pdf, iso("%PDF-1.4\n% GAJA\n"));
        long[] offsets = new long[fontId + 1];
        for (int id = 1; id <= fontId; id++) {
            offsets[id] = pdf.size();
            escribir(pdf, iso(id + " 0 obj\n"));
            escribir(pdf, objetos[id]);
            escribir(pdf, iso("\nendobj\n"));
        }

        long xrefOffset = pdf.size();
        escribir(pdf, iso("xref\n0 " + (fontId + 1) + "\n0000000000 65535 f \n"));
        for (int id = 1; id <= fontId; id++) {
            escribir(pdf, iso(String.format(java.util.Locale.ROOT, "%010d 00000 n \n", offsets[id])));
        }
        escribir(pdf, iso("trailer\n<< /Size " + (fontId + 1) + " /Root 1 0 R >>\nstartxref\n"
                + xrefOffset + "\n%%EOF"));
        return pdf.toByteArray();
    }

    private byte[] contenidoPagina(List<String> lineas) {
        ByteArrayOutputStream contenido = new ByteArrayOutputStream();
        int y = 800;
        for (String linea : lineas) {
            String texto = linea.replace("—", "-").replace("–", "-").replace("•", "-");
            escribir(contenido, iso("BT /F1 10 Tf 1 0 0 1 45 " + y + " Tm (" + escapar(texto) + ") Tj ET\n"));
            y -= 15;
        }
        return contenido.toByteArray();
    }

    private List<String> envolver(String texto, int limite) {
        if (texto.isBlank() || texto.length() <= limite) return List.of(texto);
        List<String> partes = new ArrayList<>();
        String restante = texto;
        while (restante.length() > limite) {
            int corte = restante.lastIndexOf(' ', limite);
            if (corte < 1) corte = limite;
            partes.add(restante.substring(0, corte));
            restante = "  " + restante.substring(corte).trim();
        }
        partes.add(restante);
        return partes;
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                .replace("\r", " ").replace("\n", " ");
    }

    private byte[] iso(String texto) {
        return texto.getBytes(StandardCharsets.ISO_8859_1);
    }

    private void escribir(ByteArrayOutputStream output, byte[] bytes) {
        try {
            output.write(bytes);
        } catch (IOException impossible) {
            throw new IllegalStateException("No se pudo crear el PDF", impossible);
        }
    }
}

package com.gaja.usuarios.web;

import com.gaja.usuarios.model.SolicitudSoporte;
import com.gaja.usuarios.security.AuthContext;
import com.gaja.usuarios.security.RequiereAdmin;
import com.gaja.usuarios.service.SoporteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/soporte")
public class SoporteController {
    public record CrearRequest(
            @NotBlank @Size(max = 100) String asunto,
            @NotBlank @Size(max = 80) String categoria,
            @NotBlank @Size(max = 1000) String descripcion,
            @Positive Long reservaId) {}

    public record ResponderRequest(@NotBlank @Size(max = 500) String respuesta) {}

    public record SolicitudResponse(Long id, String correo, String asunto, String categoria, String descripcion,
                                    Long reservaId, SolicitudSoporte.Estado estado, String respuesta, Instant creadaEn) {
        static SolicitudResponse de(SolicitudSoporte solicitud) {
            return new SolicitudResponse(solicitud.getId(), solicitud.getCorreo(), solicitud.getAsunto(),
                    solicitud.getCategoria(), solicitud.getDescripcion(), solicitud.getReservaId(),
                    solicitud.getEstado(), solicitud.getRespuesta(), solicitud.getCreadaEn());
        }
    }

    private final SoporteService soporte;

    public SoporteController(SoporteService soporte) {
        this.soporte = soporte;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudResponse crear(@Valid @RequestBody CrearRequest req) {
        return SolicitudResponse.de(soporte.crear(AuthContext.actual(), req.asunto(), req.categoria(),
                req.descripcion(), req.reservaId()));
    }

    @GetMapping("/mias")
    public List<SolicitudResponse> propias() {
        return soporte.propias(AuthContext.actual().id()).stream().map(SolicitudResponse::de).toList();
    }

    @RequiereAdmin
    @GetMapping
    public List<SolicitudResponse> todas() {
        return soporte.todas().stream().map(SolicitudResponse::de).toList();
    }

    @RequiereAdmin
    @PatchMapping("/{id}/respuesta")
    public SolicitudResponse responder(@PathVariable Long id, @Valid @RequestBody ResponderRequest req) {
        return SolicitudResponse.de(soporte.responder(id, req.respuesta()));
    }

    @RequiereAdmin
    @PatchMapping("/{id}/resolver")
    public SolicitudResponse resolver(@PathVariable Long id) {
        return SolicitudResponse.de(soporte.resolver(id));
    }
}

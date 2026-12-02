package com.gaja.reservas.web;

import com.gaja.reservas.security.AuthContext;
import com.gaja.reservas.service.DispositivoPushService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/alertas/dispositivos")
public class DispositivoPushController {
    private final DispositivoPushService dispositivos;

    public DispositivoPushController(DispositivoPushService dispositivos) {
        this.dispositivos = dispositivos;
    }

    @PutMapping("/{vinculo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void registrar(@PathVariable UUID vinculo, @Valid @RequestBody RegistroPush registro) {
        dispositivos.registrar(AuthContext.actual().email(), vinculo, registro.token());
    }

    @DeleteMapping("/{vinculo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desvincular(@PathVariable UUID vinculo) {
        dispositivos.desvincular(AuthContext.actual().email(), vinculo);
    }

    public record RegistroPush(@NotBlank @Size(max = 1024) String token) { }
}

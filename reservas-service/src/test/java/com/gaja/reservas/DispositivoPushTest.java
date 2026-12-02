package com.gaja.reservas;

import com.gaja.reservas.model.TipoPushReserva;
import com.gaja.reservas.repo.AlertaRepository;
import com.gaja.reservas.repo.DispositivoPushRepository;
import com.gaja.reservas.service.AlertaService;
import com.gaja.reservas.service.DispositivoPushService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DispositivoPushTest {
    @Autowired DispositivoPushRepository dispositivos;
    @Autowired DispositivoPushService registro;
    @Autowired AlertaService alertas;
    @Autowired AlertaRepository cola;

    @Test
    void renuevaElTokenDelMismoDispositivoYLoRetiraAlCerrarSesion() {
        UUID vinculo = UUID.randomUUID();
        registro.registrar("Usuario@example.com", vinculo, "token-inicial");
        registro.registrar("usuario@example.com", vinculo, "token-renovado");

        var encontrados = dispositivos.findByUsuarioEmailAndActualizadoEnAfter(
                "usuario@example.com", Instant.now().minusSeconds(60));
        assertThat(encontrados).singleElement().satisfies(dispositivo -> {
            assertThat(dispositivo.getVinculo()).isEqualTo(vinculo);
            assertThat(dispositivo.getToken()).isEqualTo("token-renovado");
        });

        registro.desvincular("usuario@example.com", vinculo);
        assertThat(dispositivos.findById(vinculo)).isEmpty();
    }

    @Test
    void soloLasAlertasMarcadasQuedanPendientesDePush() {
        Instant fin = Instant.now().plusSeconds(900);
        alertas.crearAlerta("usuario@example.com", 1L, "Alerta interna");
        var recordatorio = alertas.crearAlertaPush("usuario@example.com", 2L, "Reserva próxima",
                TipoPushReserva.RECORDATORIO, fin);

        var pendientes = cola.findByPushProximoIntentoLessThanEqualOrderByPushProximoIntentoAscIdAsc(
                Instant.now(), PageRequest.of(0, 10));

        assertThat(pendientes).singleElement().satisfies(alerta -> {
            assertThat(alerta.getId()).isEqualTo(recordatorio.getId());
            assertThat(alerta.getPushTipo()).isEqualTo(TipoPushReserva.RECORDATORIO);
            assertThat(alerta.getPushHasta()).isEqualTo(fin);
        });
    }
}

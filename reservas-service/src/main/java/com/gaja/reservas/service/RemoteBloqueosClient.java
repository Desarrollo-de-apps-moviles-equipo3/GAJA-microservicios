package com.gaja.reservas.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

/** Cliente interno que consulta los bloqueos vigentes en espacios-service. */
@Component
public class RemoteBloqueosClient implements BloqueosClient {

    private static final ParameterizedTypeReference<List<BloqueoResponse>> BLOQUEOS_TYPE =
            new ParameterizedTypeReference<>() { };

    private final RestClient client;

    public RemoteBloqueosClient(
            RestClient.Builder builder,
            @Value("${espacios.service.url}") String espaciosServiceUrl) {
        this.client = builder.baseUrl(espaciosServiceUrl).build();
    }

    @Override
    public List<String> horariosBloqueados(LocalDate fecha, String espacioNombre, String authorization) {
        try {
            List<BloqueoResponse> response = client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/bloqueos")
                            .queryParam("fecha", fecha)
                            .queryParam("espacioNombre", espacioNombre)
                            .build())
                    .headers(headers -> {
                        if (authorization != null && !authorization.isBlank()) {
                            headers.set("Authorization", authorization);
                        }
                    })
                    .retrieve()
                    .body(BLOQUEOS_TYPE);
            return response == null ? List.of() : response.stream().map(BloqueoResponse::timeSlot).toList();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 401 || exception.getStatusCode().value() == 403) {
                throw new ResponseStatusException(exception.getStatusCode(),
                        "No se pudo autorizar la consulta de disponibilidad", exception);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo verificar si el horario está bloqueado", exception);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo verificar si el horario está bloqueado", exception);
        }
    }

    private record BloqueoResponse(String timeSlot) { }
}

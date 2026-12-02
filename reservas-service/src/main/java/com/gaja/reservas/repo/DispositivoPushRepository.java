package com.gaja.reservas.repo;

import com.gaja.reservas.model.DispositivoPush;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DispositivoPushRepository extends JpaRepository<DispositivoPush, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<DispositivoPush> findByVinculo(UUID vinculo);

    List<DispositivoPush> findByUsuarioEmailAndActualizadoEnAfter(String email, Instant limite);
    long deleteByVinculoAndUsuarioEmail(UUID vinculo, String email);
    long deleteByVinculoAndToken(UUID vinculo, String token);
    long deleteByActualizadoEnBefore(Instant limite);
}

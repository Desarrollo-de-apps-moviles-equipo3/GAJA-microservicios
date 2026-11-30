package com.gaja.usuarios.repo;

import com.gaja.usuarios.model.SolicitudSoporte;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface SolicitudSoporteRepository extends JpaRepository<SolicitudSoporte, Long> {
    List<SolicitudSoporte> findByUsuarioIdOrderByIdDesc(Long usuarioId);
    List<SolicitudSoporte> findAllByOrderByIdDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SolicitudSoporte> findOneById(Long id);
}

package com.gaja.reservas.repo;

import com.gaja.reservas.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByUsuarioEmailOrderByCreadaEnDesc(String usuarioEmail);

    Optional<Alerta> findByIdAndUsuarioEmail(Long id, String usuarioEmail);

    long countByUsuarioEmailAndLeidaFalse(String usuarioEmail);

    List<Alerta> findByPushProximoIntentoLessThanEqualOrderByPushProximoIntentoAscIdAsc(
            Instant ahora, Pageable pagina);

    @Modifying
    @Transactional
    @Query("update Alerta a set a.pushProximoIntento = :proximo where a.id = :id and a.pushProximoIntento = :anterior")
    int programarSiguienteIntento(@Param("id") Long id, @Param("anterior") Instant anterior,
                                  @Param("proximo") Instant proximo);

    
}
package com.isabella.proyectoLogiTrack.repository;

import com.isabella.proyectoLogiTrack.model.Movimiento;
import com.isabella.proyectoLogiTrack.model.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository
        extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByTipo(TipoMovimiento tipo);

    List<Movimiento> findByPersonaId(Long personaId);

    List<Movimiento> findByBodegaOrigenId(Long bodegaId);

    List<Movimiento> findByBodegaDestinoId(Long bodegaId);

    List<Movimiento> findByFechaBetween(
            LocalDateTime desde, LocalDateTime hasta
    );
}

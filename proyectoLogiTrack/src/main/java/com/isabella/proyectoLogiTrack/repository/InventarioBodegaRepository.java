package com.isabella.proyectoLogiTrack.repository;

import com.isabella.proyectoLogiTrack.model.InventarioBodega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventarioBodegaRepository
        extends JpaRepository<InventarioBodega, Long> {

    List<InventarioBodega> findByProductoId(Long productoId);

    Optional<InventarioBodega> findByBodegaIdAndProductoId(
            Long bodegaId, Long productoId
    );

    boolean existsByBodegaIdAndProductoId(
            Long bodegaId, Long productoId
    );

    List<InventarioBodega> findByCantidadLessThan(Integer limite);

    List<InventarioBodega> findByBodegaId(Long bodegaId);
}

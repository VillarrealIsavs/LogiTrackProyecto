package com.isabella.proyectoLogiTrack.repository;

import com.isabella.proyectoLogiTrack.model.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BodegaRepository extends JpaRepository<Bodega, Long> {

    List<Bodega> findByCiudadIgnoreCase(String ciudad);

    List<Bodega> findByNombreContainingIgnoreCase(String texto);

    boolean existsByNombreIgnoreCaseAndCiudadIgnoreCase(
            String nombre, String ciudad
    );

    List<Bodega> findByEncargadoId(Long encargadoId);

    @Query("""
        SELECT b.id, b.nombre, COALESCE(SUM(i.cantidad), 0)
        FROM Bodega b
        LEFT JOIN InventarioBodega i ON i.bodega = b
        GROUP BY b.id, b.nombre
        ORDER BY b.nombre
    """)
    List<Object[]> obtenerStockTotalPorBodega();
}

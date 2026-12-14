package com.isabella.proyectoLogiTrack.repository;

import com.isabella.proyectoLogiTrack.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository
        extends JpaRepository<Venta, Long> {

    List<Venta> findByClienteId(Long clienteId);

    List<Venta> findByEmpleadoId(Long empleadoId);

    List<Venta> findByFechaBetween(
            LocalDateTime desde,
            LocalDateTime hasta
    );
}

package com.isabella.proyectoLogiTrack.repository;

import com.isabella.proyectoLogiTrack.model.EstadoSolicitud;
import com.isabella.proyectoLogiTrack.model.SolicitudRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitudRegistroRepository
        extends JpaRepository<SolicitudRegistro, Long> {

    List<SolicitudRegistro> findByEstado(EstadoSolicitud estado);

    boolean existsByDocumento(String documento);

    boolean existsByUsername(String username);

    List<SolicitudRegistro> findByEstadoOrderByFechaSolicitudAsc(
            EstadoSolicitud estado
    );
}

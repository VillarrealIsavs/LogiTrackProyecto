package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.response.AuditoriaDtoResponse;
import com.isabella.proyectoLogiTrack.model.Auditoria;
import org.springframework.stereotype.Component;

// Solo lectura: la auditoría la crea el service, no el cliente
@Component
public class AuditoriaMapper {

    public AuditoriaDtoResponse entityToDto(Auditoria a) {
        if (a == null) return null;
        return new AuditoriaDtoResponse(
                a.getId(),
                a.getTipoOperacion(),
                a.getFechaHora(),
                a.getPersona() != null ? a.getPersona().getId() : null,
                a.getPersona() != null ? a.getPersona().getNombre() + " " + a.getPersona().getApellido() : null,
                a.getEntidad(),
                a.getEntidadId(),
                a.getValoresAnteriores(),
                a.getValoresNuevos()
        );
    }
}
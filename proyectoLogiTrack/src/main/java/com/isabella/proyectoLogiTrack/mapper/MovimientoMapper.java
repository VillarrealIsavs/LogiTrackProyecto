
package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.request.MovimientoDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.DetalleMovimientoDtoResponse;
import com.isabella.proyectoLogiTrack.dto.response.MovimientoDtoResponse;
import com.isabella.proyectoLogiTrack.model.Bodega;
import com.isabella.proyectoLogiTrack.model.DetalleMovimiento;
import com.isabella.proyectoLogiTrack.model.Movimiento;
import com.isabella.proyectoLogiTrack.model.Persona;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MovimientoMapper {

    private final DetalleMovimientoMapper detalleMapper;

    public MovimientoMapper(DetalleMovimientoMapper detalleMapper) {
        this.detalleMapper = detalleMapper;
    }

    // Convertir entidad a DTO
    public MovimientoDtoResponse entityToDto(Movimiento movimiento) {

        if (movimiento == null) {
            return null;
        }

        List<DetalleMovimientoDtoResponse> detalles =
                movimiento.getDetalles().stream()
                        .map(detalleMapper::entityToDto)
                        .toList();

        return new MovimientoDtoResponse(
                movimiento.getId(),
                movimiento.getFecha(),
                movimiento.getTipo(),
                movimiento.getPersona().getId(),
                movimiento.getPersona().getNombre() + " "
                        + movimiento.getPersona().getApellido(),
                movimiento.getBodegaOrigen() != null
                        ? movimiento.getBodegaOrigen().getId() : null,
                movimiento.getBodegaOrigen() != null
                        ? movimiento.getBodegaOrigen().getNombre() : null,
                movimiento.getBodegaDestino() != null
                        ? movimiento.getBodegaDestino().getId() : null,
                movimiento.getBodegaDestino() != null
                        ? movimiento.getBodegaDestino().getNombre() : null,
                detalles
        );
    }

    // Convertir DTO a entidad
    public Movimiento DtoToEntity(
            MovimientoDtoRequest dto,
            Persona persona,
            Bodega origen,
            Bodega destino,
            List<DetalleMovimiento> detalles) {

        if (dto == null) {
            return null;
        }

        Movimiento movimiento = new Movimiento();

        movimiento.setTipo(dto.tipoMovimiento());
        movimiento.setPersona(persona);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);

        detalles.forEach(movimiento::agregarDetalle);

        return movimiento;
    }
}

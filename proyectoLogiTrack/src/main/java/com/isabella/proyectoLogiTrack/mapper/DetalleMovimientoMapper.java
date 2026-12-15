
package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.request.DetalleMovimientoDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.DetalleMovimientoDtoResponse;
import com.isabella.proyectoLogiTrack.model.DetalleMovimiento;
import com.isabella.proyectoLogiTrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class DetalleMovimientoMapper {

    // Convertir entidad a DTO
    public DetalleMovimientoDtoResponse entityToDto(
            DetalleMovimiento detalle) {

        if (detalle == null) {
            return null;
        }

        return new DetalleMovimientoDtoResponse(
                detalle.getId(),
                detalle.getMovimiento() != null
                        ? detalle.getMovimiento().getId() : null,
                detalle.getProducto() != null
                        ? detalle.getProducto().getId() : null,
                detalle.getProducto() != null
                        ? detalle.getProducto().getNombre() : null,
                detalle.getCantidad()
        );
    }

    // Convertir DTO a entidad
    public DetalleMovimiento DtoToEntity(
            DetalleMovimientoDtoRequest dto,
            Producto producto) {

        if (dto == null) {
            return null;
        }

        DetalleMovimiento detalle = new DetalleMovimiento();

        detalle.setProducto(producto);
        detalle.setCantidad(dto.cantidad());

        return detalle;
    }
}

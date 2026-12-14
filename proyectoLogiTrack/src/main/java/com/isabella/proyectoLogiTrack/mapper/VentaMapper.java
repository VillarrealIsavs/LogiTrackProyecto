package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.response.VentaDtoResponse;
import com.isabella.proyectoLogiTrack.dto.response.DetalleVentaDtoResponse;
import com.isabella.proyectoLogiTrack.model.Venta;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VentaMapper {

    private final DetalleVentaMapper detalleVentaMapper;

    public VentaMapper(DetalleVentaMapper detalleVentaMapper) {
        this.detalleVentaMapper = detalleVentaMapper;
    }

    public VentaDtoResponse entityToDto(Venta venta) {
        if (venta == null) return null;

        List<DetalleVentaDtoResponse> detalles =
                venta.getDetalles().stream()
                        .map(detalleVentaMapper::entityToDto)
                        .toList();

        return new VentaDtoResponse(
                venta.getId(),
                venta.getFecha(),
                venta.getCliente().getId(),
                venta.getCliente().getNombre() + " "
                        + venta.getCliente().getApellido(),
                venta.getEmpleado().getId(),
                venta.getEmpleado().getNombre() + " "
                        + venta.getEmpleado().getApellido(),
                venta.getTotal(),
                detalles
        );
    }
}

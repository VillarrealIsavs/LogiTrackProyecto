package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.response.DetalleVentaDtoResponse;
import com.isabella.proyectoLogiTrack.model.DetalleVenta;
import com.isabella.proyectoLogiTrack.model.Producto;
import com.isabella.proyectoLogiTrack.model.Venta;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DetalleVentaMapper {

    public DetalleVentaDtoResponse entityToDto(
            DetalleVenta detalle
    ) {
        if (detalle == null) return null;

        return new DetalleVentaDtoResponse(
                detalle.getId(),
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
        );
    }

    public DetalleVenta DtoToEntity(
            Integer cantidad,
            Producto producto,
            Venta venta
    ) {
        DetalleVenta detalle = new DetalleVenta();

        BigDecimal precio = producto.getPrecio();
        BigDecimal subtotal = precio.multiply(
                BigDecimal.valueOf(cantidad)
        );

        detalle.setCantidad(cantidad);
        detalle.setProducto(producto);
        detalle.setVenta(venta);
        detalle.setPrecioUnitario(precio);
        detalle.setSubtotal(subtotal);

        return detalle;
    }
}


package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.request.InventarioBodegaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.InventarioBodegaDtoResponse;
import com.isabella.proyectoLogiTrack.model.Bodega;
import com.isabella.proyectoLogiTrack.model.InventarioBodega;
import com.isabella.proyectoLogiTrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class InventarioBodegaMapper {

    // Convertir entidad a DTO
    public InventarioBodegaDtoResponse entityToDto(
            InventarioBodega inventario) {

        if (inventario == null) {
            return null;
        }

        return new InventarioBodegaDtoResponse(
                inventario.getId(),
                inventario.getBodega().getId(),
                inventario.getBodega().getNombre(),
                inventario.getProducto().getId(),
                inventario.getProducto().getNombre(),
                inventario.getCantidad()
        );
    }

    // Convertir DTO a entidad
    public InventarioBodega DtoToEntity(
            InventarioBodegaDtoRequest dto,
            Bodega bodega,
            Producto producto) {

        if (dto == null) {
            return null;
        }

        InventarioBodega inventario = new InventarioBodega();

        inventario.setBodega(bodega);
        inventario.setProducto(producto);
        inventario.setCantidad(dto.cantidad());

        return inventario;
    }

    // Actualizar entidad
    public void updateEntityToDto(
            InventarioBodega inventario,
            InventarioBodegaDtoRequest dto,
            Bodega bodega,
            Producto producto) {

        inventario.setBodega(bodega);
        inventario.setProducto(producto);
        inventario.setCantidad(dto.cantidad());
    }
}

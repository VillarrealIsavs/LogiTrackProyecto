package com.isabella.proyectoLogiTrack.mapper;

import com.isabella.proyectoLogiTrack.dto.request.ProductoDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.ProductoDtoResponse;
import com.isabella.proyectoLogiTrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public ProductoDtoResponse entityToDto(Producto producto) {
        if (producto == null) return null;

        return new ProductoDtoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getCategoria(),
                producto.getMarca(),
                producto.getTalla(),
                producto.getColor()
        );
    }

    public Producto DtoToEntity(ProductoDtoRequest dto) {
        if (dto == null) return null;

        Producto producto = new Producto();
        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setPrecio(dto.precio());
        producto.setCategoria(dto.categoria());
        producto.setMarca(dto.marca());
        producto.setTalla(dto.talla());
        producto.setColor(dto.color());

        return producto;
    }

    public void updateEntityToDto(
            Producto producto,
            ProductoDtoRequest dto
    ) {
        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setPrecio(dto.precio());
        producto.setCategoria(dto.categoria());
        producto.setMarca(dto.marca());
        producto.setTalla(dto.talla());
        producto.setColor(dto.color());
    }
}

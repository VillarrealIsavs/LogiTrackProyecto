package com.isabella.proyectoLogiTrack.repository;

import com.isabella.proyectoLogiTrack.model.Categoria;
import com.isabella.proyectoLogiTrack.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository
        extends JpaRepository<Producto, Long> {

    List<Producto> findByCategoria(Categoria categoria);

    List<Producto> findByMarcaContainingIgnoreCase(String marca);

    List<Producto> findByNombreContainingIgnoreCase(String texto);

    List<Producto> findByTallaIgnoreCase(String talla);

    List<Producto> findByColorIgnoreCase(String color);
}


package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.request.ProductoDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.ProductoDtoResponse;
import com.isabella.proyectoLogiTrack.exception.RecursoNoEncontradoException;
import com.isabella.proyectoLogiTrack.mapper.ProductoMapper;
import com.isabella.proyectoLogiTrack.model.Categoria;
import com.isabella.proyectoLogiTrack.model.Producto;
import com.isabella.proyectoLogiTrack.model.TipoOperacion;
import com.isabella.proyectoLogiTrack.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;
    private final AuditoriaService auditoriaService;

    // Registrar producto
    @Transactional
    public ProductoDtoResponse guardar(ProductoDtoRequest dto) {
        Producto producto = productoMapper.DtoToEntity(dto);

        Producto guardado = productoRepository.save(producto);

        ProductoDtoResponse respuesta = productoMapper.entityToDto(guardado);

        auditoriaService.registrar(
                TipoOperacion.INSERT,
                "PRODUCTO",
                guardado.getId(),
                null,
                respuesta
        );

        return respuesta;
    }

    // Listar productos
    public List<ProductoDtoResponse> listar() {
        return productoRepository.findAll()
                .stream()
                .map(productoMapper::entityToDto)
                .toList();
    }

    // Buscar producto por ID
    public ProductoDtoResponse buscarId(Long id) {
        Producto producto = buscarEntidad(id);
        return productoMapper.entityToDto(producto);
    }

    // Buscar productos por categoría
    public List<ProductoDtoResponse> buscarCategoria(Categoria categoria) {
        return productoRepository.findByCategoria(categoria)
                .stream()
                .map(productoMapper::entityToDto)
                .toList();
    }

    // Buscar productos por nombre
    public List<ProductoDtoResponse> buscarNombre(String texto) {
        return productoRepository.findByNombreContainingIgnoreCase(texto)
                .stream()
                .map(productoMapper::entityToDto)
                .toList();
    }

    // Buscar productos por marca
    public List<ProductoDtoResponse> buscarMarca(String marca) {
        return productoRepository.findByMarcaContainingIgnoreCase(marca)
                .stream()
                .map(productoMapper::entityToDto)
                .toList();
    }

    // Buscar productos por talla
    public List<ProductoDtoResponse> buscarTalla(String talla) {
        return productoRepository.findByTallaIgnoreCase(talla)
                .stream()
                .map(productoMapper::entityToDto)
                .toList();
    }

    // Buscar productos por color
    public List<ProductoDtoResponse> buscarColor(String color) {
        return productoRepository.findByColorIgnoreCase(color)
                .stream()
                .map(productoMapper::entityToDto)
                .toList();
    }

    // Actualizar producto
    @Transactional
    public ProductoDtoResponse actualizar(ProductoDtoRequest dto, Long id) {
        Producto producto = buscarEntidad(id);

        ProductoDtoResponse anterior = productoMapper.entityToDto(producto);

        productoMapper.updateEntityToDto(producto, dto);

        Producto actualizado = productoRepository.save(producto);

        ProductoDtoResponse respuesta = productoMapper.entityToDto(actualizado);

        auditoriaService.registrar(
                TipoOperacion.UPDATE,
                "PRODUCTO",
                actualizado.getId(),
                anterior,
                respuesta
        );

        return respuesta;
    }

    // Eliminar producto
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);

        ProductoDtoResponse anterior = productoMapper.entityToDto(producto);

        productoRepository.delete(producto);

        auditoriaService.registrar(
                TipoOperacion.DELETE,
                "PRODUCTO",
                id,
                anterior,
                null
        );
    }

    // Buscar producto en la base de datos
    private Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Producto no encontrado: " + id
                        )
                );
    }
}

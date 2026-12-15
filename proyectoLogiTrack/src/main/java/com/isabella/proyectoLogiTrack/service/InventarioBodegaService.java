
package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.request.InventarioBodegaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.InventarioBodegaDtoResponse;
import com.isabella.proyectoLogiTrack.exception.BusinessRuleException;
import com.isabella.proyectoLogiTrack.exception.RecursoNoEncontradoException;
import com.isabella.proyectoLogiTrack.mapper.InventarioBodegaMapper;
import com.isabella.proyectoLogiTrack.model.Bodega;
import com.isabella.proyectoLogiTrack.model.InventarioBodega;
import com.isabella.proyectoLogiTrack.model.Producto;
import com.isabella.proyectoLogiTrack.model.TipoOperacion;
import com.isabella.proyectoLogiTrack.repository.BodegaRepository;
import com.isabella.proyectoLogiTrack.repository.InventarioBodegaRepository;
import com.isabella.proyectoLogiTrack.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventarioBodegaService {

    private final InventarioBodegaRepository inventarioRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioBodegaMapper inventarioMapper;
    private final AuditoriaService auditoriaService;

    // Registrar inventario
    @Transactional
    public InventarioBodegaDtoResponse guardar(
            InventarioBodegaDtoRequest dto) {

        if (inventarioRepository.existsByBodegaIdAndProductoId(
                dto.bodegaId(), dto.productoId())) {

            throw new BusinessRuleException(
                    "Este producto ya tiene un registro en esa bodega"
            );
        }

        Bodega bodega = buscarBodega(dto.bodegaId());
        Producto producto = buscarProducto(dto.productoId());

        InventarioBodega inventario =
                inventarioMapper.DtoToEntity(dto, bodega, producto);

        InventarioBodega guardado =
                inventarioRepository.save(inventario);

        InventarioBodegaDtoResponse respuesta =
                inventarioMapper.entityToDto(guardado);

        auditoriaService.registrar(
                TipoOperacion.INSERT,
                "INVENTARIO_BODEGA",
                guardado.getId(),
                null,
                respuesta
        );

        return respuesta;
    }

    // Listar todo el inventario
    public List<InventarioBodegaDtoResponse> listar() {
        return inventarioRepository.findAll()
                .stream()
                .map(inventarioMapper::entityToDto)
                .toList();
    }

    // Buscar inventario por ID
    public InventarioBodegaDtoResponse buscarId(Long id) {
        return inventarioMapper.entityToDto(buscarEntidad(id));
    }

    // Consultar inventario de una bodega
    public List<InventarioBodegaDtoResponse> buscarPorBodega(
            Long bodegaId) {

        if (!bodegaRepository.existsById(bodegaId)) {
            throw new RecursoNoEncontradoException(
                    "Bodega no encontrada: " + bodegaId
            );
        }

        return inventarioRepository.findByBodegaId(bodegaId)
                .stream()
                .map(inventarioMapper::entityToDto)
                .toList();
    }

    // Consultar inventario de un producto
    public List<InventarioBodegaDtoResponse> buscarPorProducto(
            Long productoId) {

        if (!productoRepository.existsById(productoId)) {
            throw new RecursoNoEncontradoException(
                    "Producto no encontrado: " + productoId
            );
        }

        return inventarioRepository.findByProductoId(productoId)
                .stream()
                .map(inventarioMapper::entityToDto)
                .toList();
    }

    // Buscar productos con pocas existencias
    public List<InventarioBodegaDtoResponse> buscarStockBajo(
            Integer limite) {

        if (limite == null || limite < 0) {
            throw new BusinessRuleException(
                    "El límite debe ser cero o un número positivo"
            );
        }

        return inventarioRepository.findByCantidadLessThan(limite)
                .stream()
                .map(inventarioMapper::entityToDto)
                .toList();
    }

    // Actualizar inventario
    @Transactional
    public InventarioBodegaDtoResponse actualizar(
            InventarioBodegaDtoRequest dto,
            Long id) {

        InventarioBodega inventario = buscarEntidad(id);

        InventarioBodega existente =
                inventarioRepository.findByBodegaIdAndProductoId(
                        dto.bodegaId(), dto.productoId()
                ).orElse(null);

        if (existente != null && !existente.getId().equals(id)) {
            throw new BusinessRuleException(
                    "Este producto ya tiene un registro en esa bodega"
            );
        }

        InventarioBodegaDtoResponse anterior =
                inventarioMapper.entityToDto(inventario);

        Bodega bodega = buscarBodega(dto.bodegaId());
        Producto producto = buscarProducto(dto.productoId());

        inventarioMapper.updateEntityToDto(
                inventario, dto, bodega, producto
        );

        InventarioBodega actualizado =
                inventarioRepository.save(inventario);

        InventarioBodegaDtoResponse respuesta =
                inventarioMapper.entityToDto(actualizado);

        auditoriaService.registrar(
                TipoOperacion.UPDATE,
                "INVENTARIO_BODEGA",
                actualizado.getId(),
                anterior,
                respuesta
        );

        return respuesta;
    }

    // Eliminar inventario
    @Transactional
    public void eliminar(Long id) {

        InventarioBodega inventario = buscarEntidad(id);

        InventarioBodegaDtoResponse anterior =
                inventarioMapper.entityToDto(inventario);

        inventarioRepository.delete(inventario);

        auditoriaService.registrar(
                TipoOperacion.DELETE,
                "INVENTARIO_BODEGA",
                id,
                anterior,
                null
        );
    }

    // Buscar inventario por ID
    private InventarioBodega buscarEntidad(Long id) {
        return inventarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Inventario no encontrado: " + id
                        )
                );
    }

    // Buscar bodega
    private Bodega buscarBodega(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Bodega no encontrada: " + id
                        )
                );
    }

    // Buscar producto
    private Producto buscarProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Producto no encontrado: " + id
                        )
                );
    }
}

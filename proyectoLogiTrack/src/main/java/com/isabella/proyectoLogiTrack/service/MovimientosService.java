
package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.request.MovimientoDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.MovimientoDtoResponse;
import com.isabella.proyectoLogiTrack.exception.BusinessRuleException;
import com.isabella.proyectoLogiTrack.exception.RecursoNoEncontradoException;
import com.isabella.proyectoLogiTrack.mapper.DetalleMovimientoMapper;
import com.isabella.proyectoLogiTrack.mapper.MovimientoMapper;
import com.isabella.proyectoLogiTrack.model.*;
import com.isabella.proyectoLogiTrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientosService {

    private final MovimientoRepository movimientoRepository;
    private final AdministradorRepository administradorRepository;
    private final EmpleadoRepository empleadoRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioBodegaRepository inventarioRepository;
    private final MovimientoMapper movimientoMapper;
    private final DetalleMovimientoMapper detalleMapper;
    private final AuditoriaService auditoriaService;

    // Registrar movimiento
    @Transactional
    public MovimientoDtoResponse guardar(MovimientoDtoRequest dto) {

        Persona persona = obtenerUsuarioAutenticado();

        Bodega origen = obtenerBodega(dto.bodegaOrigenId());
        Bodega destino = obtenerBodega(dto.bodegaDestinoId());

        // Validar que el empleado utilice su propia bodega
        if (persona instanceof Empleado empleado) {

            Long bodegaEmpleado = empleado.getBodega().getId();

            if (dto.tipoMovimiento() == TipoMovimiento.ENTRADA
                    && !bodegaEmpleado.equals(destino.getId())) {
                throw new BusinessRuleException(
                        "Solo puedes recibir productos en tu propia bodega"
                );
            }

            if (dto.tipoMovimiento() == TipoMovimiento.SALIDA
                    && !bodegaEmpleado.equals(origen.getId())) {
                throw new BusinessRuleException(
                        "Solo puedes retirar productos de tu propia bodega"
                );
            }

            if (dto.tipoMovimiento() == TipoMovimiento.TRANSFERENCIA
                    && !bodegaEmpleado.equals(origen.getId())) {
                throw new BusinessRuleException(
                        "Solo puedes transferir productos desde tu propia bodega"
                );
            }
        }

        List<DetalleMovimiento> detalles = dto.detalles()
                .stream()
                .map(detalle -> detalleMapper.DtoToEntity(
                        detalle,
                        obtenerProducto(detalle.productoId())
                ))
                .toList();

        // Actualizar las existencias
        for (DetalleMovimiento detalle : detalles) {
            aplicarAlInventario(
                    dto.tipoMovimiento(),
                    origen,
                    destino,
                    detalle.getProducto(),
                    detalle.getCantidad()
            );
        }

        Movimiento movimiento = movimientoMapper.DtoToEntity(
                dto,
                persona,
                origen,
                destino,
                detalles
        );

        Movimiento guardado = movimientoRepository.save(movimiento);

        MovimientoDtoResponse respuesta =
                movimientoMapper.entityToDto(guardado);

        auditoriaService.registrar(
                TipoOperacion.INSERT,
                "MOVIMIENTO",
                guardado.getId(),
                null,
                respuesta
        );

        return respuesta;
    }

    // Obtener usuario autenticado
    private Persona obtenerUsuarioAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new BusinessRuleException(
                    "No se pudo identificar al usuario autenticado"
            );
        }

        String username = authentication.getName();

        boolean esAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean esEmpleado = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO"));

        if (esAdmin) {
            return administradorRepository.findByUsername(username)
                    .orElseThrow(() ->
                            new RecursoNoEncontradoException(
                                    "No se encontró el administrador autenticado"
                            )
                    );
        }

        if (esEmpleado) {
            return empleadoRepository.findByUsername(username)
                    .orElseThrow(() ->
                            new RecursoNoEncontradoException(
                                    "No se encontró el empleado autenticado"
                            )
                    );
        }

        throw new BusinessRuleException(
                "El usuario no tiene un rol válido para registrar movimientos"
        );
    }

    // Listar movimientos
    public List<MovimientoDtoResponse> listar() {
        return movimientoRepository.findAll()
                .stream()
                .map(movimientoMapper::entityToDto)
                .toList();
    }

    // Buscar movimiento por ID
    public MovimientoDtoResponse buscarId(Long id) {
        return movimientoRepository.findById(id)
                .map(movimientoMapper::entityToDto)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Movimiento no encontrado: " + id
                        )
                );
    }

    // Buscar por tipo
    public List<MovimientoDtoResponse> buscarTipo(
            TipoMovimiento tipo) {

        return movimientoRepository.findByTipo(tipo)
                .stream()
                .map(movimientoMapper::entityToDto)
                .toList();
    }

    // Buscar por persona
    public List<MovimientoDtoResponse> buscarPersona(Long personaId) {

        return movimientoRepository.findByPersonaId(personaId)
                .stream()
                .map(movimientoMapper::entityToDto)
                .toList();
    }

    // Buscar por bodega de origen
    public List<MovimientoDtoResponse> buscarBodegaOrigen(
            Long bodegaId) {

        return movimientoRepository.findByBodegaOrigenId(bodegaId)
                .stream()
                .map(movimientoMapper::entityToDto)
                .toList();
    }

    // Buscar por bodega de destino
    public List<MovimientoDtoResponse> buscarBodegaDestino(
            Long bodegaId) {

        return movimientoRepository.findByBodegaDestinoId(bodegaId)
                .stream()
                .map(movimientoMapper::entityToDto)
                .toList();
    }

    // Buscar por fechas
    public List<MovimientoDtoResponse> buscarFechas(
            LocalDateTime desde,
            LocalDateTime hasta) {

        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new BusinessRuleException(
                    "El rango de fechas no es válido"
            );
        }

        return movimientoRepository.findByFechaBetween(desde, hasta)
                .stream()
                .map(movimientoMapper::entityToDto)
                .toList();
    }

    // Aplicar movimiento al inventario
    private void aplicarAlInventario(
            TipoMovimiento tipo,
            Bodega origen,
            Bodega destino,
            Producto producto,
            int cantidad) {

        if (cantidad <= 0) {
            throw new BusinessRuleException(
                    "La cantidad debe ser mayor que cero"
            );
        }

        switch (tipo) {

            case ENTRADA ->
                    sumar(destino, producto, cantidad);

            case SALIDA ->
                    restar(origen, producto, cantidad);

            case TRANSFERENCIA -> {
                restar(origen, producto, cantidad);
                sumar(destino, producto, cantidad);
            }
        }
    }

    // Sumar existencias
    private void sumar(
            Bodega bodega,
            Producto producto,
            int cantidad) {

        InventarioBodega inventario = inventarioRepository
                .findByBodegaIdAndProductoId(
                        bodega.getId(),
                        producto.getId()
                )
                .orElseGet(() -> {
                    InventarioBodega nuevo = new InventarioBodega();
                    nuevo.setBodega(bodega);
                    nuevo.setProducto(producto);
                    nuevo.setCantidad(0);
                    return nuevo;
                });

        inventario.setCantidad(inventario.getCantidad() + cantidad);

        inventarioRepository.save(inventario);
    }

    // Restar existencias
    private void restar(
            Bodega bodega,
            Producto producto,
            int cantidad) {

        InventarioBodega inventario = inventarioRepository
                .findByBodegaIdAndProductoId(
                        bodega.getId(),
                        producto.getId()
                )
                .orElseThrow(() ->
                        new BusinessRuleException(
                                "No existe inventario de "
                                        + producto.getNombre()
                                        + " en la bodega "
                                        + bodega.getNombre()
                        )
                );

        if (inventario.getCantidad() < cantidad) {
            throw new BusinessRuleException(
                    "Stock insuficiente de "
                            + producto.getNombre()
                            + ". Disponible: "
                            + inventario.getCantidad()
                            + ", solicitado: " + cantidad
            );
        }

        inventario.setCantidad(inventario.getCantidad() - cantidad);

        inventarioRepository.save(inventario);
    }

    // Buscar bodega
    private Bodega obtenerBodega(Long id) {

        if (id == null) {
            return null;
        }

        return bodegaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Bodega no encontrada: " + id
                        )
                );
    }

    // Buscar producto
    private Producto obtenerProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Producto no encontrado: " + id
                        )
                );
    }
}

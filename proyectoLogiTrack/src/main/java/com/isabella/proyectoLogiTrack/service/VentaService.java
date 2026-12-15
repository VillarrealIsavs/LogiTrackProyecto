package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.request.VentaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.VentaDtoResponse;
import com.isabella.proyectoLogiTrack.exception.BusinessRuleException;
import com.isabella.proyectoLogiTrack.exception.RecursoNoEncontradoException;
import com.isabella.proyectoLogiTrack.mapper.DetalleVentaMapper;
import com.isabella.proyectoLogiTrack.mapper.VentaMapper;
import com.isabella.proyectoLogiTrack.model.*;
import com.isabella.proyectoLogiTrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final AdministradorRepository administradorRepository;
    private final ProductoRepository productoRepository;
    private final InventarioBodegaRepository inventarioRepository;
    private final VentaMapper ventaMapper;
    private final DetalleVentaMapper detalleVentaMapper;
    private final AuditoriaService auditoriaService;

    // Registrar venta
    @Transactional
    public VentaDtoResponse guardar(VentaDtoRequest dto) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessRuleException("Debes iniciar sesión");
        }

        boolean esEmpleado = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO"));

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Empleado empleado;

        // El empleado autenticado realiza su propia venta
        if (esEmpleado) {
            empleado = empleadoRepository
                    .findByUsername(authentication.getName())
                    .orElseThrow(() ->
                            new RecursoNoEncontradoException(
                                    "Empleado no encontrado"
                            )
                    );

            // El administrador selecciona al empleado
        } else if (esAdmin) {

            if (dto.empleadoId() == null) {
                throw new BusinessRuleException(
                        "Debes seleccionar un empleado para la venta"
                );
            }

            empleado = empleadoRepository.findById(dto.empleadoId())
                    .orElseThrow(() ->
                            new RecursoNoEncontradoException(
                                    "Empleado no encontrado: " + dto.empleadoId()
                            )
                    );

        } else {
            throw new BusinessRuleException(
                    "No tienes permiso para registrar ventas"
            );
        }

        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Cliente no encontrado: " + dto.clienteId()
                        )
                );

        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setCliente(cliente);
        venta.setEmpleado(empleado);

        BigDecimal total = BigDecimal.ZERO;

        // Registrar detalles y descontar inventario
        for (var detalleDto : dto.detalles()) {

            Producto producto = productoRepository
                    .findById(detalleDto.productoId())
                    .orElseThrow(() ->
                            new RecursoNoEncontradoException(
                                    "Producto no encontrado: "
                                            + detalleDto.productoId()
                            )
                    );

            InventarioBodega inventario = inventarioRepository
                    .findByBodegaIdAndProductoId(
                            empleado.getBodega().getId(),
                            producto.getId()
                    )
                    .orElseThrow(() ->
                            new BusinessRuleException(
                                    "El producto " + producto.getNombre()
                                            + " no está registrado en el inventario"
                            )
                    );

            if (inventario.getCantidad() < detalleDto.cantidad()) {
                throw new BusinessRuleException(
                        "Stock insuficiente de " + producto.getNombre()
                                + ". Disponible: " + inventario.getCantidad()
                );
            }

            inventario.setCantidad(
                    inventario.getCantidad() - detalleDto.cantidad()
            );

            inventarioRepository.save(inventario);

            DetalleVenta detalle = detalleVentaMapper.DtoToEntity(
                    detalleDto.cantidad(),
                    producto,
                    venta
            );

            venta.getDetalles().add(detalle);

            total = total.add(detalle.getSubtotal());
        }

        venta.setTotal(total);

        Venta guardada = ventaRepository.save(venta);

        VentaDtoResponse respuesta = ventaMapper.entityToDto(guardada);

        auditoriaService.registrar(
                TipoOperacion.INSERT,
                "VENTA",
                guardada.getId(),
                null,
                respuesta
        );

        return respuesta;
    }

    // Listar ventas
    public List<VentaDtoResponse> listar() {
        return ventaRepository.findAll()
                .stream()
                .map(ventaMapper::entityToDto)
                .toList();
    }

    // Buscar venta por ID
    public VentaDtoResponse buscarId(Long id) {
        return ventaRepository.findById(id)
                .map(ventaMapper::entityToDto)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Venta no encontrada: " + id
                        )
                );
    }

    // Buscar ventas por cliente
    public List<VentaDtoResponse> buscarCliente(Long clienteId) {
        return ventaRepository.findByClienteId(clienteId)
                .stream()
                .map(ventaMapper::entityToDto)
                .toList();
    }

    // Buscar ventas por empleado
    public List<VentaDtoResponse> buscarEmpleado(Long empleadoId) {
        return ventaRepository.findByEmpleadoId(empleadoId)
                .stream()
                .map(ventaMapper::entityToDto)
                .toList();
    }

    // Buscar ventas por fechas
    public List<VentaDtoResponse> buscarFechas(
            LocalDateTime desde,
            LocalDateTime hasta) {

        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new BusinessRuleException(
                    "El rango de fechas no es válido"
            );
        }

        return ventaRepository.findByFechaBetween(desde, hasta)
                .stream()
                .map(ventaMapper::entityToDto)
                .toList();
    }
}

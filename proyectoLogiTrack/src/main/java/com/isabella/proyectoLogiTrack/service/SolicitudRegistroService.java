
package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.request.AprobarSolicitudRequest;
import com.isabella.proyectoLogiTrack.dto.request.RechazarSolicitudRequest;
import com.isabella.proyectoLogiTrack.dto.response.SolicitudRegistroDtoResponse;
import com.isabella.proyectoLogiTrack.exception.BusinessRuleException;
import com.isabella.proyectoLogiTrack.exception.RecursoNoEncontradoException;
import com.isabella.proyectoLogiTrack.model.*;
import com.isabella.proyectoLogiTrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SolicitudRegistroService {

    private final SolicitudRegistroRepository solicitudRepository;
    private final EmpleadoRepository empleadoRepository;
    private final AdministradorRepository administradorRepository;
    private final BodegaRepository bodegaRepository;
    private final PersonaRepository personaRepository;
    private final AuditoriaService auditoriaService;

    // Listar todas las solicitudes
    public List<SolicitudRegistroDtoResponse> listar() {
        return solicitudRepository.findAll()
                .stream()
                .map(this::convertirDto)
                .toList();
    }

    // Listar solicitudes pendientes
    public List<SolicitudRegistroDtoResponse> listarPendientes() {
        return solicitudRepository
                .findByEstadoOrderByFechaSolicitudAsc(EstadoSolicitud.PENDIENTE)
                .stream()
                .map(this::convertirDto)
                .toList();
    }

    // Buscar solicitud por ID
    public SolicitudRegistroDtoResponse buscarId(Long id) {
        SolicitudRegistro solicitud = buscarSolicitud(id);
        return convertirDto(solicitud);
    }

    // Aprobar solicitud y crear empleado
    @Transactional
    public SolicitudRegistroDtoResponse aprobar(
            Long id,
            AprobarSolicitudRequest dto) {

        SolicitudRegistro solicitud = buscarSolicitud(id);

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new BusinessRuleException(
                    "La solicitud ya fue revisada"
            );
        }

        Bodega bodega = bodegaRepository.findById(dto.bodegaId())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Bodega no encontrada: " + dto.bodegaId()
                        )
                );

        if (personaRepository.existsByDocumento(solicitud.getDocumento())) {
            throw new BusinessRuleException(
                    "El documento ya está registrado"
            );
        }

        if (empleadoRepository.existsByUsername(solicitud.getUsername())
                || administradorRepository.existsByUsername(solicitud.getUsername())) {
            throw new BusinessRuleException(
                    "El nombre de usuario ya está registrado"
            );
        }

        Empleado empleado = new Empleado();
        empleado.setNombre(solicitud.getNombre());
        empleado.setApellido(solicitud.getApellido());
        empleado.setDocumento(solicitud.getDocumento());
        empleado.setUsername(solicitud.getUsername());

        // La contraseña ya está encriptada en la solicitud
        empleado.setPassword(solicitud.getPasswordHash());
        empleado.setBodega(bodega);

        empleadoRepository.save(empleado);

        solicitud.setEstado(EstadoSolicitud.APROBADA);
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setRevisadoPor(obtenerAdministrador());

        solicitudRepository.save(solicitud);

        SolicitudRegistroDtoResponse respuesta = convertirDto(solicitud);

        auditoriaService.registrar(
                TipoOperacion.UPDATE,
                "SOLICITUD_REGISTRO",
                solicitud.getId(),
                EstadoSolicitud.PENDIENTE,
                respuesta
        );

        return respuesta;
    }

    // Rechazar solicitud
    @Transactional
    public SolicitudRegistroDtoResponse rechazar(
            Long id,
            RechazarSolicitudRequest dto) {

        SolicitudRegistro solicitud = buscarSolicitud(id);

        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new BusinessRuleException(
                    "La solicitud ya fue revisada"
            );
        }

        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
        solicitud.setFechaRevision(LocalDateTime.now());
        solicitud.setMotivoRechazo(
                dto.motivo() == null ? null : dto.motivo().trim()
        );
        solicitud.setRevisadoPor(obtenerAdministrador());

        solicitudRepository.save(solicitud);

        SolicitudRegistroDtoResponse respuesta = convertirDto(solicitud);

        auditoriaService.registrar(
                TipoOperacion.UPDATE,
                "SOLICITUD_REGISTRO",
                solicitud.getId(),
                EstadoSolicitud.PENDIENTE,
                respuesta
        );

        return respuesta;
    }

    // Buscar solicitud
    private SolicitudRegistro buscarSolicitud(Long id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Solicitud no encontrada: " + id
                        )
                );
    }

    // Obtener administrador autenticado
    private Administrador obtenerAdministrador() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return administradorRepository.findByUsername(username)
                .orElseThrow(() ->
                        new BusinessRuleException(
                                "No se encontró el administrador autenticado"
                        )
                );
    }

    // Convertir entidad a respuesta
    private SolicitudRegistroDtoResponse convertirDto(
            SolicitudRegistro solicitud) {

        return new SolicitudRegistroDtoResponse(
                solicitud.getId(),
                solicitud.getNombre(),
                solicitud.getApellido(),
                solicitud.getDocumento(),
                solicitud.getUsername(),
                solicitud.getFechaSolicitud(),
                solicitud.getEstado()
        );
    }
}

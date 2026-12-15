
package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.request.BodegaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.BodegaDtoResponse;
import com.isabella.proyectoLogiTrack.exception.BusinessRuleException;
import com.isabella.proyectoLogiTrack.exception.RecursoNoEncontradoException;
import com.isabella.proyectoLogiTrack.mapper.BodegaMapper;
import com.isabella.proyectoLogiTrack.model.Bodega;
import com.isabella.proyectoLogiTrack.model.Persona;
import com.isabella.proyectoLogiTrack.model.TipoOperacion;
import com.isabella.proyectoLogiTrack.repository.BodegaRepository;
import com.isabella.proyectoLogiTrack.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BodegaService {

    private final BodegaRepository bodegaRepository;
    private final PersonaRepository personaRepository;
    private final BodegaMapper bodegaMapper;
    private final AuditoriaService auditoriaService;

    // Registrar bodega
    @Transactional
    public BodegaDtoResponse guardar(BodegaDtoRequest dto) {

        if (bodegaRepository.existsByNombreIgnoreCaseAndCiudadIgnoreCase(
                dto.nombre(), dto.ciudad())) {
            throw new BusinessRuleException(
                    "Ya existe una bodega con ese nombre en esa ciudad"
            );
        }

        Persona encargado = buscarPersonaEncargada(dto.encargadoId());

        Bodega bodega = bodegaMapper.DtoToEntity(dto, encargado);
        Bodega guardada = bodegaRepository.save(bodega);

        BodegaDtoResponse respuesta = bodegaMapper.entityToDto(guardada);

        auditoriaService.registrar(
                TipoOperacion.INSERT,
                "BODEGA",
                guardada.getId(),
                null,
                respuesta
        );

        return respuesta;
    }

    // Listar todas las bodegas
    public List<BodegaDtoResponse> listar() {
        return bodegaRepository.findAll()
                .stream()
                .map(bodegaMapper::entityToDto)
                .toList();
    }

    // Buscar bodega por ID
    public BodegaDtoResponse buscarId(Long id) {
        return bodegaMapper.entityToDto(buscarEntidad(id));
    }

    // Buscar bodegas por ciudad
    public List<BodegaDtoResponse> buscarCiudad(String ciudad) {
        return bodegaRepository.findByCiudadIgnoreCase(ciudad)
                .stream()
                .map(bodegaMapper::entityToDto)
                .toList();
    }

    // Buscar bodegas por nombre
    public List<BodegaDtoResponse> buscarNombre(String texto) {
        return bodegaRepository.findByNombreContainingIgnoreCase(texto)
                .stream()
                .map(bodegaMapper::entityToDto)
                .toList();
    }

    // Buscar bodegas por encargado
    public List<BodegaDtoResponse> buscarEncargado(Long encargadoId) {
        return bodegaRepository.findByEncargadoId(encargadoId)
                .stream()
                .map(bodegaMapper::entityToDto)
                .toList();
    }

    // Actualizar bodega
    @Transactional
    public BodegaDtoResponse actualizar(BodegaDtoRequest dto, Long id) {

        Bodega bodega = buscarEntidad(id);

        if ((!bodega.getNombre().equalsIgnoreCase(dto.nombre())
                || !bodega.getCiudad().equalsIgnoreCase(dto.ciudad()))
                && bodegaRepository.existsByNombreIgnoreCaseAndCiudadIgnoreCase(
                dto.nombre(), dto.ciudad())) {

            throw new BusinessRuleException(
                    "Ya existe una bodega con ese nombre en esa ciudad"
            );
        }

        BodegaDtoResponse anterior = bodegaMapper.entityToDto(bodega);

        Persona encargado = buscarPersonaEncargada(dto.encargadoId());

        bodegaMapper.updateEntityToDto(bodega, dto, encargado);

        Bodega actualizada = bodegaRepository.save(bodega);

        BodegaDtoResponse respuesta = bodegaMapper.entityToDto(actualizada);

        auditoriaService.registrar(
                TipoOperacion.UPDATE,
                "BODEGA",
                actualizada.getId(),
                anterior,
                respuesta
        );

        return respuesta;
    }

    // Eliminar bodega
    @Transactional
    public void eliminar(Long id) {

        Bodega bodega = buscarEntidad(id);
        BodegaDtoResponse anterior = bodegaMapper.entityToDto(bodega);

        bodegaRepository.delete(bodega);

        auditoriaService.registrar(
                TipoOperacion.DELETE,
                "BODEGA",
                id,
                anterior,
                null
        );
    }

    // Buscar bodega en la base de datos
    private Bodega buscarEntidad(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Bodega no encontrada: " + id
                        )
                );
    }

    // Buscar encargado
    private Persona buscarPersonaEncargada(Long encargadoId) {

        if (encargadoId == null) {
            return null;
        }

        return personaRepository.findById(encargadoId)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No se encontró la persona encargada: " + encargadoId
                        )
                );
    }
}

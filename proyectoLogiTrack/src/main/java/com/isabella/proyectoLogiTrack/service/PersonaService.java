
package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.request.PersonaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.PersonaDtoResponse;
import com.isabella.proyectoLogiTrack.exception.RecursoDuplicadoException;
import com.isabella.proyectoLogiTrack.exception.RecursoNoEncontradoException;
import com.isabella.proyectoLogiTrack.mapper.PersonaMapper;
import com.isabella.proyectoLogiTrack.model.Persona;
import com.isabella.proyectoLogiTrack.model.TipoOperacion;
import com.isabella.proyectoLogiTrack.model.TipoPersona;
import com.isabella.proyectoLogiTrack.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonaService {

    private final PersonaRepository personaRepository;
    private final PersonaMapper personaMapper;
    private final AuditoriaService auditoriaService;

    // Listar personas
    public List<PersonaDtoResponse> listar() {
        return personaRepository.findAll()
                .stream()
                .map(personaMapper::entityToDto)
                .toList();
    }

    // Buscar persona por ID
    public PersonaDtoResponse buscarId(Long id) {
        return personaMapper.entityToDto(buscarEntidad(id));
    }

    // Buscar personas por tipo
    public List<PersonaDtoResponse> buscarTipo(TipoPersona tipo) {
        return personaRepository.findByTipoPersona(tipo)
                .stream()
                .map(personaMapper::entityToDto)
                .toList();
    }

    // Actualizar datos personales
    @Transactional
    public PersonaDtoResponse actualizar(Long id, PersonaDtoRequest dto) {
        Persona persona = buscarEntidad(id);

        if (!persona.getDocumento().equals(dto.documento())
                && personaRepository.existsByDocumento(dto.documento())) {
            throw new RecursoDuplicadoException(
                    "Ya existe una persona con ese documento"
            );
        }

        PersonaDtoResponse anterior = personaMapper.entityToDto(persona);

        personaMapper.updateEntityToDto(persona, dto);

        Persona actualizada = personaRepository.save(persona);
        PersonaDtoResponse respuesta = personaMapper.entityToDto(actualizada);

        auditoriaService.registrar(
                TipoOperacion.UPDATE,
                "PERSONA",
                actualizada.getId(),
                anterior,
                respuesta
        );

        return respuesta;
    }

    // Buscar persona en la base de datos
    private Persona buscarEntidad(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Persona no encontrada: " + id
                        )
                );
    }
}


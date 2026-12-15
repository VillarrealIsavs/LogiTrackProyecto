package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.request.PersonaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.PersonaDtoResponse;
import com.isabella.proyectoLogiTrack.model.TipoPersona;
import com.isabella.proyectoLogiTrack.service.PersonaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
@RequiredArgsConstructor
public class PersonaController {

    private final PersonaService personaService;

    // Listar personas
    @GetMapping
    public ResponseEntity<List<PersonaDtoResponse>> listar() {
        return ResponseEntity.ok(personaService.listar());
    }

    // Buscar persona por ID
    @GetMapping("/{id}")
    public ResponseEntity<PersonaDtoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(personaService.buscarId(id));
    }

    // Buscar personas por tipo
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<PersonaDtoResponse>> buscarTipo(
            @PathVariable TipoPersona tipo) {
        return ResponseEntity.ok(personaService.buscarTipo(tipo));
    }

    // Actualizar datos personales
    @PutMapping("/{id}")
    public ResponseEntity<PersonaDtoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PersonaDtoRequest dto) {
        return ResponseEntity.ok(personaService.actualizar(id, dto));
    }
}

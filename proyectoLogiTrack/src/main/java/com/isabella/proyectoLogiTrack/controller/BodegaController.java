
package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.request.BodegaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.BodegaDtoResponse;
import com.isabella.proyectoLogiTrack.service.BodegaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bodega")
@RequiredArgsConstructor
public class BodegaController {

    private final BodegaService bodegaService;

    // Registrar bodega
    @PostMapping
    public ResponseEntity<BodegaDtoResponse> guardar(
            @Valid @RequestBody BodegaDtoRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bodegaService.guardar(dto));
    }

    // Listar bodegas
    @GetMapping
    public ResponseEntity<List<BodegaDtoResponse>> listar() {
        return ResponseEntity.ok(bodegaService.listar());
    }

    // Buscar bodega por ID
    @GetMapping("/{id}")
    public ResponseEntity<BodegaDtoResponse> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(bodegaService.buscarId(id));
    }

    // Buscar bodegas por ciudad
    @GetMapping("/filtroCiudad")
    public ResponseEntity<List<BodegaDtoResponse>> buscarCiudad(
            @RequestParam String ciudad) {

        return ResponseEntity.ok(
                bodegaService.buscarCiudad(ciudad)
        );
    }

    // Buscar bodegas por nombre
    @GetMapping("/filtroNombre")
    public ResponseEntity<List<BodegaDtoResponse>> buscarNombre(
            @RequestParam String texto) {

        return ResponseEntity.ok(
                bodegaService.buscarNombre(texto)
        );
    }

    // Buscar bodegas por encargado
    @GetMapping("/filtroEncargado")
    public ResponseEntity<List<BodegaDtoResponse>> buscarEncargado(
            @RequestParam Long encargadoId) {

        return ResponseEntity.ok(
                bodegaService.buscarEncargado(encargadoId)
        );
    }

    // Actualizar bodega
    @PutMapping("/{id}")
    public ResponseEntity<BodegaDtoResponse> actualizar(
            @Valid @RequestBody BodegaDtoRequest dto,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bodegaService.actualizar(dto, id)
        );
    }

    // Eliminar bodega
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        bodegaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}


package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.request.MovimientoDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.MovimientoDtoResponse;
import com.isabella.proyectoLogiTrack.model.TipoMovimiento;
import com.isabella.proyectoLogiTrack.service.MovimientosService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/movimiento")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientosService movimientoService;

    // Registrar movimiento
    @PostMapping
    public ResponseEntity<MovimientoDtoResponse> guardar(
            @Valid @RequestBody MovimientoDtoRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimientoService.guardar(dto));
    }

    // Listar movimientos
    @GetMapping
    public ResponseEntity<List<MovimientoDtoResponse>> listar() {
        return ResponseEntity.ok(movimientoService.listar());
    }

    // Buscar movimiento por ID
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoDtoResponse> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(movimientoService.buscarId(id));
    }

    // Filtrar por tipo
    @GetMapping("/filtroTipo")
    public ResponseEntity<List<MovimientoDtoResponse>> buscarTipo(
            @RequestParam TipoMovimiento tipo) {

        return ResponseEntity.ok(
                movimientoService.buscarTipo(tipo)
        );
    }

    // Filtrar por persona
    @GetMapping("/filtroPersona")
    public ResponseEntity<List<MovimientoDtoResponse>> buscarPersona(
            @RequestParam Long personaId) {

        return ResponseEntity.ok(
                movimientoService.buscarPersona(personaId)
        );
    }

    // Filtrar por bodega de origen
    @GetMapping("/filtroOrigen")
    public ResponseEntity<List<MovimientoDtoResponse>> buscarOrigen(
            @RequestParam Long bodegaId) {

        return ResponseEntity.ok(
                movimientoService.buscarBodegaOrigen(bodegaId)
        );
    }

    // Filtrar por bodega de destino
    @GetMapping("/filtroDestino")
    public ResponseEntity<List<MovimientoDtoResponse>> buscarDestino(
            @RequestParam Long bodegaId) {

        return ResponseEntity.ok(
                movimientoService.buscarBodegaDestino(bodegaId)
        );
    }

    // Filtrar por fechas
    @GetMapping("/filtroFechas")
    public ResponseEntity<List<MovimientoDtoResponse>> buscarFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime desde,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime hasta) {

        return ResponseEntity.ok(
                movimientoService.buscarFechas(desde, hasta)
        );
    }
}


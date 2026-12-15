
package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.request.InventarioBodegaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.InventarioBodegaDtoResponse;
import com.isabella.proyectoLogiTrack.service.InventarioBodegaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
public class InventarioBodegaController {

    private final InventarioBodegaService inventarioService;

    // Registrar inventario
    @PostMapping
    public ResponseEntity<InventarioBodegaDtoResponse> guardar(
            @Valid @RequestBody InventarioBodegaDtoRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventarioService.guardar(dto));
    }

    // Listar inventario
    @GetMapping
    public ResponseEntity<List<InventarioBodegaDtoResponse>> listar() {
        return ResponseEntity.ok(inventarioService.listar());
    }

    // Buscar inventario por ID
    @GetMapping("/{id}")
    public ResponseEntity<InventarioBodegaDtoResponse> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(inventarioService.buscarId(id));
    }

    // Consultar inventario por bodega
    @GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<InventarioBodegaDtoResponse>> buscarPorBodega(
            @PathVariable Long bodegaId) {

        return ResponseEntity.ok(
                inventarioService.buscarPorBodega(bodegaId)
        );
    }

    // Consultar inventario por producto
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<InventarioBodegaDtoResponse>> buscarPorProducto(
            @PathVariable Long productoId) {

        return ResponseEntity.ok(
                inventarioService.buscarPorProducto(productoId)
        );
    }

    // Consultar productos con stock bajo
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<InventarioBodegaDtoResponse>> buscarStockBajo(
            @RequestParam Integer limite) {

        return ResponseEntity.ok(
                inventarioService.buscarStockBajo(limite)
        );
    }

    // Actualizar inventario
    @PutMapping("/{id}")
    public ResponseEntity<InventarioBodegaDtoResponse> actualizar(
            @Valid @RequestBody InventarioBodegaDtoRequest dto,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                inventarioService.actualizar(dto, id)
        );
    }

    // Eliminar inventario
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        inventarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

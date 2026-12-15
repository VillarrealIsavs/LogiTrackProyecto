
package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.request.ProductoDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.ProductoDtoResponse;
import com.isabella.proyectoLogiTrack.model.Categoria;
import com.isabella.proyectoLogiTrack.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/producto")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    // Registrar producto
    @PostMapping
    public ResponseEntity<ProductoDtoResponse> guardar(
            @Valid @RequestBody ProductoDtoRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.guardar(dto));
    }

    // Listar productos
    @GetMapping
    public ResponseEntity<List<ProductoDtoResponse>> listar() {
        return ResponseEntity.ok(productoService.listar());
    }

    // Buscar producto por ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductoDtoResponse> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(productoService.buscarId(id));
    }

    // Buscar por categoría
    @GetMapping("/filtroCategoria")
    public ResponseEntity<List<ProductoDtoResponse>> buscarCategoria(
            @RequestParam Categoria categoria) {

        return ResponseEntity.ok(
                productoService.buscarCategoria(categoria)
        );
    }

    // Buscar por nombre
    @GetMapping("/filtroNombre")
    public ResponseEntity<List<ProductoDtoResponse>> buscarNombre(
            @RequestParam String texto) {

        return ResponseEntity.ok(
                productoService.buscarNombre(texto)
        );
    }

    // Buscar por marca
    @GetMapping("/filtroMarca")
    public ResponseEntity<List<ProductoDtoResponse>> buscarMarca(
            @RequestParam String marca) {

        return ResponseEntity.ok(
                productoService.buscarMarca(marca)
        );
    }

    // Buscar por talla
    @GetMapping("/filtroTalla")
    public ResponseEntity<List<ProductoDtoResponse>> buscarTalla(
            @RequestParam String talla) {

        return ResponseEntity.ok(
                productoService.buscarTalla(talla)
        );
    }

    // Buscar por color
    @GetMapping("/filtroColor")
    public ResponseEntity<List<ProductoDtoResponse>> buscarColor(
            @RequestParam String color) {

        return ResponseEntity.ok(
                productoService.buscarColor(color)
        );
    }

    // Actualizar producto
    @PutMapping("/{id}")
    public ResponseEntity<ProductoDtoResponse> actualizar(
            @Valid @RequestBody ProductoDtoRequest dto,
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productoService.actualizar(dto, id)
        );
    }

    // Eliminar producto
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        productoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}

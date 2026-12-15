
package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.request.VentaDtoRequest;
import com.isabella.proyectoLogiTrack.dto.response.VentaDtoResponse;
import com.isabella.proyectoLogiTrack.service.VentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/venta")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;

    // Registrar venta
    @PostMapping
    public ResponseEntity<VentaDtoResponse> guardar(
            @Valid @RequestBody VentaDtoRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ventaService.guardar(dto));
    }

    // Listar ventas
    @GetMapping
    public ResponseEntity<List<VentaDtoResponse>> listar() {
        return ResponseEntity.ok(ventaService.listar());
    }

    // Buscar venta por ID
    @GetMapping("/{id}")
    public ResponseEntity<VentaDtoResponse> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(ventaService.buscarId(id));
    }

    // Buscar ventas por cliente
    @GetMapping("/filtroCliente")
    public ResponseEntity<List<VentaDtoResponse>> buscarCliente(
            @RequestParam Long clienteId) {

        return ResponseEntity.ok(
                ventaService.buscarCliente(clienteId)
        );
    }

    // Buscar ventas por empleado
    @GetMapping("/filtroEmpleado")
    public ResponseEntity<List<VentaDtoResponse>> buscarEmpleado(
            @RequestParam Long empleadoId) {

        return ResponseEntity.ok(
                ventaService.buscarEmpleado(empleadoId)
        );
    }

    // Buscar ventas por fechas
    @GetMapping("/filtroFechas")
    public ResponseEntity<List<VentaDtoResponse>> buscarFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime desde,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime hasta) {

        return ResponseEntity.ok(
                ventaService.buscarFechas(desde, hasta)
        );
    }
}

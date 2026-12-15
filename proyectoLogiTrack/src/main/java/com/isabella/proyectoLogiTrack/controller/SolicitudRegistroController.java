
package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.request.AprobarSolicitudRequest;
import com.isabella.proyectoLogiTrack.dto.request.RechazarSolicitudRequest;
import com.isabella.proyectoLogiTrack.dto.response.SolicitudRegistroDtoResponse;
import com.isabella.proyectoLogiTrack.service.SolicitudRegistroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes-registro")
@RequiredArgsConstructor
public class SolicitudRegistroController {

    private final SolicitudRegistroService solicitudService;

    // Listar todas las solicitudes
    @GetMapping
    public ResponseEntity<List<SolicitudRegistroDtoResponse>> listar() {
        return ResponseEntity.ok(solicitudService.listar());
    }

    // Listar solicitudes pendientes
    @GetMapping("/pendientes")
    public ResponseEntity<List<SolicitudRegistroDtoResponse>> pendientes() {
        return ResponseEntity.ok(solicitudService.listarPendientes());
    }

    // Buscar solicitud por ID
    @GetMapping("/{id}")
    public ResponseEntity<SolicitudRegistroDtoResponse> buscar(
            @PathVariable Long id) {

        return ResponseEntity.ok(solicitudService.buscarId(id));
    }

    // Aprobar solicitud
    @PutMapping("/{id}/aprobar")
    public ResponseEntity<SolicitudRegistroDtoResponse> aprobar(
            @PathVariable Long id,
            @Valid @RequestBody AprobarSolicitudRequest dto) {

        return ResponseEntity.ok(
                solicitudService.aprobar(id, dto)
        );
    }

    // Rechazar solicitud
    @PutMapping("/{id}/rechazar")
    public ResponseEntity<SolicitudRegistroDtoResponse> rechazar(
            @PathVariable Long id,
            @Valid @RequestBody RechazarSolicitudRequest dto) {

        return ResponseEntity.ok(
                solicitudService.rechazar(id, dto)
        );
    }
}

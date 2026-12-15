package com.isabella.proyectoLogiTrack.controller;

import com.isabella.proyectoLogiTrack.dto.response.ReporteGeneralDtoResponse;
import com.isabella.proyectoLogiTrack.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    // Consultar reporte general
    @GetMapping("/general")
    public ResponseEntity<ReporteGeneralDtoResponse> generarReporteGeneral() {
        return ResponseEntity.ok(
                reporteService.generarReporteGeneral()
        );
    }
}

package com.isabella.proyectoLogiTrack.service;

import com.isabella.proyectoLogiTrack.dto.response.ReporteGeneralDtoResponse;
import com.isabella.proyectoLogiTrack.model.Bodega;
import com.isabella.proyectoLogiTrack.model.Movimiento;
import com.isabella.proyectoLogiTrack.model.Producto;
import com.isabella.proyectoLogiTrack.repository.BodegaRepository;
import com.isabella.proyectoLogiTrack.repository.InventarioBodegaRepository;
import com.isabella.proyectoLogiTrack.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService {

    private final BodegaRepository bodegaRepository;
    private final InventarioBodegaRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;

    // Generar reporte general
    public ReporteGeneralDtoResponse generarReporteGeneral() {

        Map<Long, Long> stockPorBodega = new HashMap<>();

        inventarioRepository.findAll().forEach(inventario -> {
            Long bodegaId = inventario.getBodega().getId();

            stockPorBodega.put(
                    bodegaId,
                    stockPorBodega.getOrDefault(bodegaId, 0L)
                            + inventario.getCantidad()
            );
        });

        List<ReporteGeneralDtoResponse.StockBodega> stock =
                bodegaRepository.findAll()
                        .stream()
                        .map(bodega -> new ReporteGeneralDtoResponse.StockBodega(
                                bodega.getId(),
                                bodega.getNombre(),
                                stockPorBodega.getOrDefault(bodega.getId(), 0L)
                        ))
                        .toList();

        Map<Long, Long> cantidadesMovidas = new HashMap<>();
        Map<Long, Producto> productos = new HashMap<>();

        List<Movimiento> movimientos = movimientoRepository.findAll();

        movimientos.forEach(movimiento ->
                movimiento.getDetalles().forEach(detalle -> {
                    Long productoId = detalle.getProducto().getId();

                    cantidadesMovidas.put(
                            productoId,
                            cantidadesMovidas.getOrDefault(productoId, 0L)
                                    + detalle.getCantidad()
                    );

                    productos.put(productoId, detalle.getProducto());
                })
        );

        List<ReporteGeneralDtoResponse.ProductoMovido> masMovidos =
                cantidadesMovidas.entrySet()
                        .stream()
                        .sorted(Map.Entry.<Long, Long>comparingByValue(
                                Comparator.reverseOrder()))
                        .limit(10)
                        .map(entry -> new ReporteGeneralDtoResponse.ProductoMovido(
                                entry.getKey(),
                                productos.get(entry.getKey()).getNombre(),
                                entry.getValue()
                        ))
                        .toList();

        return new ReporteGeneralDtoResponse(stock, masMovidos);
    }
}

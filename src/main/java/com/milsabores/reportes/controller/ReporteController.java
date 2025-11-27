package com.milsabores.reportes.controller;

import com.milsabores.reportes.dto.*;
import com.milsabores.reportes.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Reportes", description = "API para reportes y estadísticas del sistema")
@SecurityRequirement(name = "bearerAuth")
public class ReporteController {
    
    private final ReporteService reporteService;
    
    @GetMapping("/sales/summary")
    @Operation(
        summary = "Resumen de ventas", 
        description = "Obtiene un resumen general de las ventas incluyendo total, total del mes, cantidad y promedio"
    )
    public ResponseEntity<ResumenVentasDTO> obtenerResumenVentas() {
        ResumenVentasDTO resumen = reporteService.obtenerResumenVentas();
        return ResponseEntity.ok(resumen);
    }
    
    @GetMapping("/products/top")
    @Operation(
        summary = "Productos más vendidos", 
        description = "Obtiene el TOP 5 de productos más vendidos con nombres y cantidades"
    )
    public ResponseEntity<List<ProductoMasVendidoDTO>> obtenerProductosMasVendidos() {
        List<ProductoMasVendidoDTO> productos = reporteService.obtenerProductosMasVendidos();
        return ResponseEntity.ok(productos);
    }
    
    @GetMapping("/sales/by-category")
    @Operation(
        summary = "Ventas por categoría", 
        description = "Obtiene las ventas agrupadas por categoría con totales por cada una"
    )
    public ResponseEntity<List<VentaPorCategoriaDTO>> obtenerVentasPorCategoria() {
        List<VentaPorCategoriaDTO> ventas = reporteService.obtenerVentasPorCategoria();
        return ResponseEntity.ok(ventas);
    }
    
    @GetMapping("/clients/top")
    @Operation(
        summary = "Mejores clientes", 
        description = "Obtiene los clientes que más han comprado ordenados por total de compras"
    )
    public ResponseEntity<List<MejorClienteDTO>> obtenerMejoresClientes() {
        List<MejorClienteDTO> clientes = reporteService.obtenerMejoresClientes();
        return ResponseEntity.ok(clientes);
    }
    
    @GetMapping("/stock/status")
    @Operation(
        summary = "Estado del stock", 
        description = "Obtiene productos con stock crítico (<5) y productos agotados"
    )
    public ResponseEntity<EstadoStockDTO> obtenerEstadoStock() {
        EstadoStockDTO estado = reporteService.obtenerEstadoStock();
        return ResponseEntity.ok(estado);
    }
}
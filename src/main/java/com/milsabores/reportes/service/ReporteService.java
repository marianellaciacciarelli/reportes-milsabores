package com.milsabores.reportes.service;

import com.milsabores.reportes.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {
    
    private final VentaClientService ventaClientService;
    private final ProductoClientService productoClientService;
    
    public ResumenVentasDTO obtenerResumenVentas() {
        List<VentaDTO> todasLasVentas = ventaClientService.obtenerTodasLasVentas();
        
        // Calcular totales generales
        BigDecimal totalGeneral = todasLasVentas.stream()
                .map(VentaDTO::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int cantidadVentas = todasLasVentas.size();
        
        // Calcular total del mes actual
        LocalDateTime inicioMes = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime finMes = LocalDateTime.now().with(TemporalAdjusters.lastDayOfMonth());
        
        BigDecimal totalMes = todasLasVentas.stream()
                .filter(venta -> venta.getFecha().isAfter(inicioMes) && 
                               venta.getFecha().isBefore(finMes))
                .map(VentaDTO::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calcular promedio
        BigDecimal promedioVenta = cantidadVentas > 0 ? 
                totalGeneral.divide(BigDecimal.valueOf(cantidadVentas), 2, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO;
        
        return new ResumenVentasDTO(totalGeneral, totalMes, cantidadVentas, promedioVenta);
    }
    
    public List<ProductoMasVendidoDTO> obtenerProductosMasVendidos() {
        List<VentaDTO> ventas = ventaClientService.obtenerTodasLasVentas();
        List<ProductoDTO> productos = productoClientService.obtenerTodosLosProductos();
        
        // Crear mapa de productos por ID para lookup rápido
        Map<Long, ProductoDTO> productosMap = productos.stream()
                .collect(Collectors.toMap(ProductoDTO::getId, p -> p));
        
        // Calcular ventas por producto
        Map<Long, Integer> ventasPorProducto = new HashMap<>();
        
        for (VentaDTO venta : ventas) {
            if (venta.getDetalles() != null) {
                for (DetalleVentaDTO detalle : venta.getDetalles()) {
                    ventasPorProducto.merge(detalle.getProductoId(), detalle.getCantidad(), Integer::sum);
                }
            }
        }
        
        // Ordenar y tomar TOP 5
        return ventasPorProducto.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(5)
                .map(entry -> {
                    ProductoDTO producto = productosMap.get(entry.getKey());
                    return new ProductoMasVendidoDTO(
                        entry.getKey(),
                        producto != null ? producto.getNombre() : "Producto no encontrado",
                        entry.getValue()
                    );
                })
                .collect(Collectors.toList());
    }
    
    public List<VentaPorCategoriaDTO> obtenerVentasPorCategoria() {
        List<VentaDTO> ventas = ventaClientService.obtenerTodasLasVentas();
        List<ProductoDTO> productos = productoClientService.obtenerTodosLosProductos();
        
        // Crear mapa de productos por ID
        Map<Long, ProductoDTO> productosMap = productos.stream()
                .collect(Collectors.toMap(ProductoDTO::getId, p -> p));
        
        // Calcular ventas por categoría
        Map<String, BigDecimal> ventasPorCategoria = new HashMap<>();
        Map<String, Integer> cantidadPorCategoria = new HashMap<>();
        
        for (VentaDTO venta : ventas) {
            if (venta.getDetalles() != null) {
                for (DetalleVentaDTO detalle : venta.getDetalles()) {
                    ProductoDTO producto = productosMap.get(detalle.getProductoId());
                    if (producto != null) {
                        String categoria = producto.getCategoriaNombre();
                        ventasPorCategoria.merge(categoria, detalle.getSubtotal(), BigDecimal::add);
                        cantidadPorCategoria.merge(categoria, detalle.getCantidad(), Integer::sum);
                    }
                }
            }
        }
        
        return ventasPorCategoria.entrySet().stream()
                .map(entry -> new VentaPorCategoriaDTO(
                    entry.getKey(),
                    entry.getValue(),
                    cantidadPorCategoria.getOrDefault(entry.getKey(), 0)
                ))
                .sorted((a, b) -> b.getTotalVentas().compareTo(a.getTotalVentas()))
                .collect(Collectors.toList());
    }
    
    public List<MejorClienteDTO> obtenerMejoresClientes() {
        List<VentaDTO> ventas = ventaClientService.obtenerTodasLasVentas();
        
        // Agrupar por cliente y sumar totales
        Map<String, BigDecimal> ventasPorCliente = ventas.stream()
                .collect(Collectors.groupingBy(
                    VentaDTO::getNombreCliente,
                    Collectors.reducing(BigDecimal.ZERO, VentaDTO::getTotal, BigDecimal::add)
                ));
        
        // Contar número de compras por cliente
        Map<String, Long> comprasPorCliente = ventas.stream()
                .collect(Collectors.groupingBy(VentaDTO::getNombreCliente, Collectors.counting()));
        
        return ventasPorCliente.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(10)
                .map(entry -> new MejorClienteDTO(
                    entry.getKey(),
                    entry.getValue(),
                    comprasPorCliente.get(entry.getKey()).intValue()
                ))
                .collect(Collectors.toList());
    }
    
    public EstadoStockDTO obtenerEstadoStock() {
        List<ProductoDTO> productos = productoClientService.obtenerTodosLosProductos();
        
        List<ProductoStockDTO> stockCritico = productos.stream()
                .filter(p -> p.getStock() > 0 && p.getStock() < 5)
                .map(this::mapearAProductoStock)
                .collect(Collectors.toList());
        
        List<ProductoStockDTO> agotados = productos.stream()
                .filter(p -> p.getStock() == 0)
                .map(this::mapearAProductoStock)
                .collect(Collectors.toList());
        
        return new EstadoStockDTO(
            stockCritico,
            agotados,
            stockCritico.size(),
            agotados.size()
        );
    }
    
    private ProductoStockDTO mapearAProductoStock(ProductoDTO producto) {
        return new ProductoStockDTO(
            producto.getId(),
            producto.getNombre(),
            producto.getStock(),
            producto.getCategoriaNombre()
        );
    }
}
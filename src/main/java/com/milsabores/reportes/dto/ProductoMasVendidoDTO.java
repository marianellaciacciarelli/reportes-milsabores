package com.milsabores.reportes.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoMasVendidoDTO {
    private Long productoId;
    private String nombreProducto;
    private Integer cantidadVendida;
}
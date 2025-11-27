package com.milsabores.reportes.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VentaPorCategoriaDTO {
    private String categoria;
    private BigDecimal totalVentas;
    private Integer cantidadProductos;
}
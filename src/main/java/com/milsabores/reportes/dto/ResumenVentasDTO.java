package com.milsabores.reportes.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumenVentasDTO {
    private BigDecimal totalVentas;
    private BigDecimal totalMes;
    private Integer cantidadVentas;
    private BigDecimal promedioVenta;
}
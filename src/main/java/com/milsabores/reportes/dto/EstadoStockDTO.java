package com.milsabores.reportes.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoStockDTO {
    private List<ProductoStockDTO> productosStockCritico;
    private List<ProductoStockDTO> productosAgotados;
    private Integer totalProductosCriticos;
    private Integer totalProductosAgotados;
}
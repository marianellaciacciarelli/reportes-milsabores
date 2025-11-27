package com.milsabores.reportes.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MejorClienteDTO {
    private String nombreCliente;
    private BigDecimal totalCompras;
    private Integer numeroCompras;
}
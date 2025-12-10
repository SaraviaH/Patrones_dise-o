package com.dijkstra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoVehiculoResponseDTO {
    private Integer id;
    private String nombre;
    private BigDecimal capacidadMaxKg;
    private BigDecimal consumoLitrosKm;
    private BigDecimal velocidadPromedioKmh;
    private Boolean activo;
}
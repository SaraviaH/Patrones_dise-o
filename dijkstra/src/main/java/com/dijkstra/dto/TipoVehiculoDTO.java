package com.dijkstra.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // Solo incluir campos no nulos
public class TipoVehiculoDTO {
    private String nombre;
    private BigDecimal capacidadMaxKg;
    private BigDecimal consumoLitrosKm;
    private BigDecimal velocidadPromedioKmh;
    private Boolean activo;
}
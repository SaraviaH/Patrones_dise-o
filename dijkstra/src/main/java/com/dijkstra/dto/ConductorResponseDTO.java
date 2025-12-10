package com.dijkstra.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ConductorResponseDTO {
    private Integer id;
    private UsuarioResponseDTO usuario;
    private VehiculoResponseDTO vehiculo;
    private String licencia;
    private String estado;
    private BigDecimal calificacion;
    private Integer totalEntregas;
}
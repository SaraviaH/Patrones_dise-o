package com.dijkstra.dto;

import lombok.Data;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class ConductorDTO {
    @JsonProperty("usuarioId")
    private Integer usuarioId;
    
    @JsonProperty("vehiculoId")
    private Integer vehiculoId;
    
    @JsonProperty("licencia")
    private String licencia;
    
    @JsonProperty("estado")
    private String estado;
    
    @JsonProperty("calificacion")
    private BigDecimal calificacion;
    
    @JsonProperty("totalEntregas")
    private Integer totalEntregas;
}
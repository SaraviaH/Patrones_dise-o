package com.dijkstra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CajaRequestDTO {
    
    @JsonProperty("peso")
    private BigDecimal peso;
    
    @JsonProperty("alto")
    private BigDecimal alto;
    
    @JsonProperty("ancho")
    private BigDecimal ancho;
    
    @JsonProperty("profundidad")
    private BigDecimal profundidad;
    
    @JsonProperty("contenidos")
    private List<ContenidoCajaRequestDTO> contenidos;
}
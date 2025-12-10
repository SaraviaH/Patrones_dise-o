package com.dijkstra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnvioRequestDTO {
    
    @JsonProperty("clienteId")
    private Integer clienteId;
    
    @JsonProperty("zonaEntregaId")
    private Integer zonaEntregaId;
    
    private String observaciones;
    
    private List<CajaRequestDTO> cajas;
}
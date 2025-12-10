// VehiculoDTO actualizado
package com.dijkstra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class VehiculoDTO {
    private Integer id;
    
    @JsonProperty("tipoVehiculoId")
    private Integer tipoVehiculoId;  // Asegurar que coincide con el JSON
    
    private String placa;
    private String marca;
    private String modelo;
    private String estado;
    private Boolean activo;
}
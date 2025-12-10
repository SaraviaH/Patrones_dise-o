// src/main/java/com/dijkstra/dto/ZonaRequest.java
package com.dijkstra.dto;

import com.dijkstra.model.Zona;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ZonaRequest {
    
    @NotBlank(message = "El nombre de la zona es obligatorio")
    private String nombre;
    
    @NotNull(message = "El tipo de zona es obligatorio")
    private Zona.TipoZona tipo;
    
    @NotNull(message = "La latitud es obligatoria")
    private Double latitud;
    
    @NotNull(message = "La longitud es obligatoria")
    private Double longitud;
}


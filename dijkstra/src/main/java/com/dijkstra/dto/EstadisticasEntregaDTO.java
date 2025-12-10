// src/main/java/com/dijkstra/dto/EstadisticasEntregaDTO.java
package com.dijkstra.dto;

import lombok.Data;

@Data
public class EstadisticasEntregaDTO {
    private Long totalEntregas;
    private Long pendientes;
    private Long enCamino;
}
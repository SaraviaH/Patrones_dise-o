package com.dijkstra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RutaDTO {
    private Integer id;
    private String nombre;
    
    @JsonProperty("zona_origen_id")
    private Integer zonaOrigenId;
    
    @JsonProperty("zona_destino_id")
    private Integer zonaDestinoId;
    
    private String origenNombre;
    private String destinoNombre;
    private Double distancia;
    private Integer tiempoEstimado;
    private String geometria;
    private String datosRuta;
    private Integer numeroPuntos;
    
    @JsonProperty("bbox_min_lat")
    private Double bboxMinLat;
    
    @JsonProperty("bbox_min_lng")
    private Double bboxMinLng;
    
    @JsonProperty("bbox_max_lat")
    private Double bboxMaxLat;
    
    @JsonProperty("bbox_max_lng")
    private Double bboxMaxLng;
    
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    
    // Campos para respuesta completa
    private Object geometriaParsed;
    private Object datosRutaParsed;
}
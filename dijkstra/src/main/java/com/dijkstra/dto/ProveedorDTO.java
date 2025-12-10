package com.dijkstra.dto;

import lombok.Data;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
@Data
public class ProveedorDTO {
    private Integer id;
    private String nombre;
    
    @JsonProperty("contactoNombre")  // Agregar esta anotación
    private String contactoNombre;
    
    @JsonProperty("contactoEmail")
    private String contactoEmail;
    
    @JsonProperty("contactoTelefono")
    private String contactoTelefono;
    
    private String direccion;
    
    @JsonProperty("tiempoCoordinacion")
    private Integer tiempoCoordinacion;
    
    private Boolean activo;
    
    @JsonProperty("marcaIds")  // Agregar esta anotación
    private List<Integer> marcaIds;
    
    private List<MarcaDTO> marcas;
}
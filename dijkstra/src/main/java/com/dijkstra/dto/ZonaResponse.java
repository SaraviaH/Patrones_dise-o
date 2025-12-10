// src/main/java/com/dijkstra/dto/ZonaResponse.java
package com.dijkstra.dto;

import com.dijkstra.model.Zona;
import lombok.Data;

@Data
public class ZonaResponse {
    private Integer id;
    private String nombre;
    private String codigo;
    private Zona.TipoZona tipo;
    private Double latitud;
    private Double longitud;
    private Boolean activo;

    public ZonaResponse(Zona zona) {
        this.id = zona.getId();
        this.nombre = zona.getNombre();
        this.codigo = zona.getCodigo();
        this.tipo = zona.getTipo();
        this.latitud = zona.getLatitud();
        this.longitud = zona.getLongitud();
        this.activo = zona.getActivo();
    }
}
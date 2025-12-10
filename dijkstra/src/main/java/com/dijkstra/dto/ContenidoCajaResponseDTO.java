package com.dijkstra.dto;

import com.dijkstra.model.ContenidoCaja;
import lombok.Data;

@Data
public class ContenidoCajaResponseDTO {
    private Integer id;
    private MarcaDTO marca;
    private Integer cantidad;
    private String descripcion;

    public ContenidoCajaResponseDTO(ContenidoCaja contenido) {
        this.id = contenido.getId();
        this.marca = new MarcaDTO(contenido.getMarca());
        this.cantidad = contenido.getCantidad();
        this.descripcion = contenido.getDescripcion();
    }
}
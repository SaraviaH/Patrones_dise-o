package com.dijkstra.dto;

import com.dijkstra.model.Marca;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarcaDTO {
    private Integer id;
    private String nombre;
    private String descripcion;
    private Boolean activo;

    // Constructor que recibe Marca
    public MarcaDTO(Marca marca) {
        this.id = marca.getId();
        this.nombre = marca.getNombre();
        this.descripcion = marca.getDescripcion();
        this.activo = marca.getActivo();
    }
}
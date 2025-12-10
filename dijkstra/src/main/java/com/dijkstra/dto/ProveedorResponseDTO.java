package com.dijkstra.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProveedorResponseDTO {
    private Integer id;
    private String nombre;
    private String contactoNombre;
    private String contactoEmail;
    private String contactoTelefono;
    private String direccion;
    private Integer tiempoCoordinacion;
    private Boolean activo;
    private LocalDateTime fechaRegistro;
    private List<MarcaDTO> marcas;
    private String tiempoCoordinacionTexto;
}
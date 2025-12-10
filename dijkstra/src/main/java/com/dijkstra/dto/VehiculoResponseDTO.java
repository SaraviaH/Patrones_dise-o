package com.dijkstra.dto;

import lombok.Data;

@Data
public class VehiculoResponseDTO {
    private Integer id;
    private TipoVehiculoResponseDTO tipoVehiculo;
    private String placa;
    private String marca;
    private String modelo;
    private String estado;
    private Boolean activo;
}
package com.dijkstra.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "VEHICULOS")
public class Vehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "TIPO_VEHICULO_ID", nullable = false)
    private TipoVehiculo tipoVehiculo;

    @Column(nullable = false, unique = true, length = 10)
    private String placa;

    @Column(length = 50)
    private String marca;

    @Column(length = 50)
    private String modelo;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.DISPONIBLE;

    @Column(nullable = false)
    private Boolean activo = true;

    public enum Estado {
        DISPONIBLE, EN_RUTA, MANTENIMIENTO
    }
}
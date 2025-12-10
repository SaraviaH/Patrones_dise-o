package com.dijkstra.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "TIPOS_VEHICULO")
public class TipoVehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(name = "CAPACIDAD_MAX_KG", nullable = false, precision = 8, scale = 2)
    private BigDecimal capacidadMaxKg;

    @Column(name = "CONSUMO_LITROS_KM", nullable = false, precision = 5, scale = 3)
    private BigDecimal consumoLitrosKm;

    @Column(name = "VELOCIDAD_PROMEDIO_KMH", precision = 5, scale = 2)
    private BigDecimal velocidadPromedioKmh;

    @Column(nullable = false)
    private Boolean activo = true;
}
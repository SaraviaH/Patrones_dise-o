package com.dijkstra.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "conductores")
@Data
public class Conductor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "vehiculo_id")
    private Vehiculo vehiculo;

    @Column(nullable = false, unique = true, length = 20)
    private String licencia;

    @Column(nullable = false, length = 20)
    private String estado = "DISPONIBLE";

    @Column(precision = 3, scale = 2)
    private BigDecimal calificacion = BigDecimal.valueOf(5.00);

    @Column(name = "total_entregas")
    private Integer totalEntregas = 0;
}
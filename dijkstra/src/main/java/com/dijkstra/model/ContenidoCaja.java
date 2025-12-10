package com.dijkstra.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "contenidos_caja")
@Data
public class ContenidoCaja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "caja_id", nullable = false)
    private Caja caja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marca_id", nullable = false)
    private Marca marca;

    @Column(nullable = false)
    private Integer cantidad = 1;

    @Column(columnDefinition = "TEXT")
    private String descripcion;
}
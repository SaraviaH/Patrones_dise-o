package com.dijkstra.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cajas")
@Data
public class Caja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "envio_id", nullable = false)
    private Envio envio;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal peso; // en kg

    @Column(precision = 5, scale = 2)
    private BigDecimal alto; // en cm

    @Column(precision = 5, scale = 2)
    private BigDecimal ancho; // en cm

    @Column(precision = 5, scale = 2)
    private BigDecimal profundidad; // en cm

    @Column(precision = 10, scale = 2)
    private BigDecimal volumen; // en cm³

    @OneToMany(mappedBy = "caja", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContenidoCaja> contenidos = new ArrayList<>();
}
package com.dijkstra.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "rutas")
@Data
public class Ruta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "zona_origen_id")
    private Integer zonaOrigenId;

    @Column(name = "zona_destino_id")
    private Integer zonaDestinoId;

    @Column(name = "origen_nombre")
    private String origenNombre;

    @Column(name = "destino_nombre")
    private String destinoNombre;

    // ✅ CAMBIAR: Usar columnDefinition NUMERIC en lugar de DECIMAL
    @Column(name = "distancia", columnDefinition = "NUMERIC(10,2)")
    private Double distancia;

    @Column(name = "tiempo_estimado")
    private Integer tiempoEstimado;

    @Column(columnDefinition = "TEXT")
    private String geometria;

    @Column(name = "datos_ruta", columnDefinition = "TEXT")
    private String datosRuta;

    @Column(name = "numero_puntos")
    private Integer numeroPuntos;

    // ✅ CAMBIAR: Usar NUMERIC en lugar de DECIMAL
    @Column(name = "bbox_min_lat", columnDefinition = "NUMERIC(10,6)")
    private Double bboxMinLat;

    @Column(name = "bbox_min_lng", columnDefinition = "NUMERIC(10,6)")
    private Double bboxMinLng;

    @Column(name = "bbox_max_lat", columnDefinition = "NUMERIC(10,6)")
    private Double bboxMaxLat;

    @Column(name = "bbox_max_lng", columnDefinition = "NUMERIC(10,6)")
    private Double bboxMaxLng;

    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean activo = true;

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    // Relaciones opcionales
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zona_origen_id", insertable = false, updatable = false)
    private Zona zonaOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zona_destino_id", insertable = false, updatable = false)
    private Zona zonaDestino;
}
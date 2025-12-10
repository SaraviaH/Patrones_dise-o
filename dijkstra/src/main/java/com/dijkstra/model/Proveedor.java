package com.dijkstra.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@Table(name = "proveedores")
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(name = "contacto_nombre", length = 150)
    private String contactoNombre;

    @Column(name = "contacto_email", length = 150)
    private String contactoEmail;

    @Column(name = "contacto_telefono", length = 20)
    private String contactoTelefono;

    @Column(columnDefinition = "TEXT")
    private String direccion;

    @Column(name = "tiempo_coordinacion", nullable = false)
    private Integer tiempoCoordinacion = 24; // en horas

    @Column(nullable = false)
    private Boolean activo = true;

    @CreationTimestamp
    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    @ManyToMany
    @JoinTable(
        name = "proveedor_marca",
        joinColumns = @JoinColumn(name = "proveedor_id"),
        inverseJoinColumns = @JoinColumn(name = "marca_id")
    )
    private Set<Marca> marcas = new HashSet<>();
}
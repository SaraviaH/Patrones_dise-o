// src/main/java/com/dijkstra/model/Zona.java
package com.dijkstra.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "zonas")
@Data
public class Zona {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre de la zona es obligatorio")
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(unique = true, length = 10)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoZona tipo = TipoZona.ENTREGA;

    @NotNull(message = "La latitud es obligatoria")
    @DecimalMin(value = "-90.0", message = "La latitud debe ser mayor o igual a -90")
    @DecimalMax(value = "90.0", message = "La latitud debe ser menor o igual a 90")
    @Column(columnDefinition = "NUMERIC(10,8)")  // ✅ CAMBIO: NUMERIC en lugar de DECIMAL
    private Double latitud;

    @NotNull(message = "La longitud es obligatoria")
    @DecimalMin(value = "-180.0", message = "La longitud debe ser mayor o igual a -180")
    @DecimalMax(value = "180.0", message = "La longitud debe ser menor o igual a 180")
    @Column(columnDefinition = "NUMERIC(11,8)")  // ✅ CAMBIO: NUMERIC en lugar de DECIMAL
    private Double longitud;

    @Column(nullable = false)
    private Boolean activo = true;

    public enum TipoZona {
        ALMACEN, ENTREGA
    }

    @PrePersist
    public void generarCodigo() {
        if (this.codigo == null) {
            String prefix = this.tipo == TipoZona.ALMACEN ? "ALM" : "ENT";
            this.codigo = prefix + String.format("%02d", this.id != null ? this.id : 0);
        }
    }
}
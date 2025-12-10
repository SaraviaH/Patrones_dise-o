package com.dijkstra.dto;

import com.dijkstra.model.Caja;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class CajaResponseDTO {
    private Integer id;
    private BigDecimal peso;
    private BigDecimal alto;
    private BigDecimal ancho;
    private BigDecimal profundidad;
    private BigDecimal volumen;
    private List<ContenidoCajaResponseDTO> contenidos;

    public CajaResponseDTO(Caja caja) {
        this.id = caja.getId();
        this.peso = caja.getPeso();
        this.alto = caja.getAlto();
        this.ancho = caja.getAncho();
        this.profundidad = caja.getProfundidad();
        this.volumen = caja.getVolumen();
        this.contenidos = caja.getContenidos().stream()
                .map(ContenidoCajaResponseDTO::new)
                .collect(Collectors.toList());
    }
}
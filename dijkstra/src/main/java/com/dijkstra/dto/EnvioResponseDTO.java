package com.dijkstra.dto;

import com.dijkstra.model.Envio;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class EnvioResponseDTO {
    private Integer id;
    private UsuarioDTO cliente;
    private ZonaResponse zonaEntrega;
    private LocalDateTime fechaCreacion;
    private String estado;
    private Integer totalCajas;
    private BigDecimal pesoTotal;
    private String observaciones;
    private List<CajaResponseDTO> cajas;

    public EnvioResponseDTO(Envio envio) {
        this.id = envio.getId();
        this.cliente = new UsuarioDTO(envio.getCliente());
        this.zonaEntrega = new ZonaResponse(envio.getZonaEntrega());
        this.fechaCreacion = envio.getFechaCreacion();
        this.estado = envio.getEstado().toString();
        this.totalCajas = envio.getTotalCajas();
        this.pesoTotal = envio.getPesoTotal();
        this.observaciones = envio.getObservaciones();
        this.cajas = envio.getCajas().stream()
                .map(CajaResponseDTO::new)
                .collect(Collectors.toList());
    }
}
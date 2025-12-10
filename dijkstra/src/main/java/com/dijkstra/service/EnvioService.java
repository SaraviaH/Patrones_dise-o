package com.dijkstra.service;

import com.dijkstra.dto.*;
import com.dijkstra.model.*;
import com.dijkstra.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnvioService {

    private final EnvioRepository envioRepository;
    private final UsuarioRepository usuarioRepository;
    private final ZonaRepository zonaRepository;
    private final MarcaRepository marcaRepository;

    @Transactional
    public EnvioResponseDTO crearEnvio(EnvioRequestDTO envioRequest) {
        // Validar cliente
        Usuario cliente = usuarioRepository.findById(envioRequest.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // Validar zona
        Zona zonaEntrega = zonaRepository.findById(envioRequest.getZonaEntregaId())
                .orElseThrow(() -> new RuntimeException("Zona de entrega no encontrada"));

        // Crear el envío
        Envio envio = new Envio();
        envio.setCliente(cliente);
        envio.setZonaEntrega(zonaEntrega);
        envio.setObservaciones(envioRequest.getObservaciones());
        envio.setEstado(Envio.EstadoEnvio.PENDIENTE);

        // Procesar cajas
        BigDecimal pesoTotal = BigDecimal.ZERO;
        Integer totalCajas = 0;

        for (CajaRequestDTO cajaRequest : envioRequest.getCajas()) {
            Caja caja = new Caja();
            caja.setEnvio(envio);
            caja.setPeso(cajaRequest.getPeso());
            caja.setAlto(cajaRequest.getAlto());
            caja.setAncho(cajaRequest.getAncho());
            caja.setProfundidad(cajaRequest.getProfundidad());

            // Calcular volumen (alto * ancho * profundidad)
            if (cajaRequest.getAlto() != null && 
                cajaRequest.getAncho() != null && 
                cajaRequest.getProfundidad() != null) {
                
                BigDecimal volumen = cajaRequest.getAlto()
                        .multiply(cajaRequest.getAncho())
                        .multiply(cajaRequest.getProfundidad());
                caja.setVolumen(volumen);
            } else {
                caja.setVolumen(BigDecimal.ZERO);
            }

            // Procesar contenidos de la caja
            for (ContenidoCajaRequestDTO contenidoRequest : cajaRequest.getContenidos()) {
                ContenidoCaja contenido = new ContenidoCaja();
                contenido.setCaja(caja);

                Marca marca = marcaRepository.findById(contenidoRequest.getMarcaId())
                        .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
                contenido.setMarca(marca);

                contenido.setCantidad(contenidoRequest.getCantidad());
                contenido.setDescripcion(contenidoRequest.getDescripcion());

                caja.getContenidos().add(contenido);
            }

            envio.getCajas().add(caja);
            
            // Sumar al peso total
            if (cajaRequest.getPeso() != null) {
                pesoTotal = pesoTotal.add(cajaRequest.getPeso());
            }
            
            totalCajas++;
        }

        envio.setPesoTotal(pesoTotal);
        envio.setTotalCajas(totalCajas);

        Envio envioGuardado = envioRepository.save(envio);
        return new EnvioResponseDTO(envioGuardado);
    }

    public List<EnvioResponseDTO> obtenerEnviosPorCliente(Integer clienteId) {
        List<Envio> envios = envioRepository.findByClienteId(clienteId);
        return envios.stream()
                .map(EnvioResponseDTO::new)
                .collect(Collectors.toList());
    }

    public EnvioResponseDTO obtenerEnvioPorId(Integer id) {
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado"));
        return new EnvioResponseDTO(envio);
    }

    @Transactional
    public EnvioResponseDTO cancelarEnvio(Integer id) {
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado"));
        
        if (envio.getEstado() == Envio.EstadoEnvio.ENTREGADO) {
            throw new RuntimeException("No se puede cancelar un envío ya entregado");
        }
        
        if (envio.getEstado() == Envio.EstadoEnvio.CANCELADO) {
            throw new RuntimeException("El envío ya está cancelado");
        }
        
        envio.setEstado(Envio.EstadoEnvio.CANCELADO);
        Envio envioActualizado = envioRepository.save(envio);
        return new EnvioResponseDTO(envioActualizado);
    }
}
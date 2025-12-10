package com.dijkstra.controller;

import com.dijkstra.dto.EnvioRequestDTO;
import com.dijkstra.dto.EnvioResponseDTO;
import com.dijkstra.service.EnvioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class EnvioController {

    private final EnvioService envioService;

    @PostMapping("/envios")
    public ResponseEntity<EnvioResponseDTO> crearEnvio(@RequestBody EnvioRequestDTO envioRequest) {
        EnvioResponseDTO envioCreado = envioService.crearEnvio(envioRequest);
        return ResponseEntity.ok(envioCreado);
    }

    @GetMapping("/{clienteId}/envios")
    public ResponseEntity<List<EnvioResponseDTO>> obtenerEnviosPorCliente(@PathVariable Integer clienteId) {
        List<EnvioResponseDTO> envios = envioService.obtenerEnviosPorCliente(clienteId);
        return ResponseEntity.ok(envios);
    }

    @GetMapping("/envios/{id}")
    public ResponseEntity<EnvioResponseDTO> obtenerEnvioPorId(@PathVariable Integer id) {
        EnvioResponseDTO envio = envioService.obtenerEnvioPorId(id);
        return ResponseEntity.ok(envio);
    }

    @PatchMapping("/envios/{id}/cancelar")
    public ResponseEntity<EnvioResponseDTO> cancelarEnvio(@PathVariable Integer id) {
        EnvioResponseDTO envioCancelado = envioService.cancelarEnvio(id);
        return ResponseEntity.ok(envioCancelado);
    }
}
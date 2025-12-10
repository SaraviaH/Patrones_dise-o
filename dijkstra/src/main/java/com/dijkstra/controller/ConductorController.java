package com.dijkstra.controller;

import com.dijkstra.dto.ConductorDTO;
import com.dijkstra.dto.ConductorResponseDTO;
import com.dijkstra.service.ConductorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conductores")
@RequiredArgsConstructor
public class ConductorController {

    private final ConductorService conductorService;

    @PostMapping
    public ResponseEntity<?> crearConductor(@RequestBody ConductorDTO conductorDTO) {
        try {
            ConductorResponseDTO conductor = conductorService.crearConductor(conductorDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Conductor asignado exitosamente");
            response.put("conductor", conductor);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<ConductorResponseDTO>> obtenerTodosConductores() {
        List<ConductorResponseDTO> conductores = conductorService.obtenerTodosConductores();
        return ResponseEntity.ok(conductores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerConductorPorId(@PathVariable Integer id) {
        try {
            ConductorResponseDTO conductor = conductorService.obtenerConductorPorId(id);
            return ResponseEntity.ok(conductor);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarConductor(@PathVariable Integer id, @RequestBody ConductorDTO conductorDTO) {
        try {
            ConductorResponseDTO conductor = conductorService.actualizarConductor(id, conductorDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Conductor actualizado exitosamente");
            response.put("conductor", conductor);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarConductor(@PathVariable Integer id) {
        try {
            conductorService.eliminarConductor(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Conductor eliminado exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    @GetMapping("/usuario/{usuarioId}")
public ResponseEntity<?> obtenerConductorPorUsuarioId(@PathVariable Integer usuarioId) {
    try {
        ConductorResponseDTO conductor = conductorService.obtenerConductorPorUsuarioId(usuarioId);
        return ResponseEntity.ok(conductor);
    } catch (RuntimeException e) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}

@GetMapping("/vehiculo/{vehiculoId}")
public ResponseEntity<?> obtenerConductorPorVehiculoId(@PathVariable Integer vehiculoId) {
    try {
        ConductorResponseDTO conductor = conductorService.obtenerConductorPorVehiculoId(vehiculoId);
        return ResponseEntity.ok(conductor);
    } catch (RuntimeException e) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}
}
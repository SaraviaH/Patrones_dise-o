package com.dijkstra.controller;

import com.dijkstra.dto.VehiculoDTO;
import com.dijkstra.dto.VehiculoResponseDTO;
import com.dijkstra.service.VehiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehiculos")
@RequiredArgsConstructor
public class VehiculoController {

    private final VehiculoService vehiculoService;

    @PostMapping
    public ResponseEntity<?> crearVehiculo(@RequestBody VehiculoDTO vehiculoDTO) {
        try {
            VehiculoResponseDTO vehiculo = vehiculoService.crearVehiculo(vehiculoDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Vehículo creado exitosamente");
            response.put("vehiculo", vehiculo);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<VehiculoResponseDTO>> obtenerTodosVehiculos() {
        List<VehiculoResponseDTO> vehiculos = vehiculoService.obtenerTodosVehiculos();
        return ResponseEntity.ok(vehiculos);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<VehiculoResponseDTO>> obtenerVehiculosActivos() {
        List<VehiculoResponseDTO> vehiculos = vehiculoService.obtenerVehiculosActivos();
        return ResponseEntity.ok(vehiculos);
    }

    @GetMapping("/activos-con-tipo-activo")
    public ResponseEntity<List<VehiculoResponseDTO>> obtenerVehiculosActivosConTipoActivo() {
        List<VehiculoResponseDTO> vehiculos = vehiculoService.obtenerVehiculosActivosConTipoActivo();
        return ResponseEntity.ok(vehiculos);
    }

    @GetMapping("/tipo/{tipoVehiculoId}")
    public ResponseEntity<List<VehiculoResponseDTO>> obtenerVehiculosPorTipo(@PathVariable Integer tipoVehiculoId) {
        List<VehiculoResponseDTO> vehiculos = vehiculoService.obtenerVehiculosPorTipo(tipoVehiculoId);
        return ResponseEntity.ok(vehiculos);
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<VehiculoResponseDTO>> obtenerVehiculosPorEstado(@PathVariable String estado) {
        List<VehiculoResponseDTO> vehiculos = vehiculoService.obtenerVehiculosPorEstado(estado);
        return ResponseEntity.ok(vehiculos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerVehiculoPorId(@PathVariable Integer id) {
        try {
            VehiculoResponseDTO vehiculo = vehiculoService.obtenerVehiculoPorId(id);
            return ResponseEntity.ok(vehiculo);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarVehiculo(@PathVariable Integer id, @RequestBody VehiculoDTO vehiculoDTO) {
        try {
            VehiculoResponseDTO vehiculo = vehiculoService.actualizarVehiculo(id, vehiculoDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Vehículo actualizado exitosamente");
            response.put("vehiculo", vehiculo);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstadoVehiculo(@PathVariable Integer id, @RequestParam Boolean activo) {
        try {
            VehiculoResponseDTO vehiculo = vehiculoService.cambiarEstadoVehiculo(id, activo);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Estado del vehículo actualizado");
            response.put("vehiculo", vehiculo);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/{id}/estado-operativo")
    public ResponseEntity<?> cambiarEstadoOperativo(@PathVariable Integer id, @RequestParam String estado) {
        try {
            VehiculoResponseDTO vehiculo = vehiculoService.cambiarEstadoOperativo(id, estado);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Estado operativo del vehículo actualizado");
            response.put("vehiculo", vehiculo);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
package com.dijkstra.controller;

import com.dijkstra.dto.TipoVehiculoDTO;
import com.dijkstra.dto.TipoVehiculoNombreDTO;
import com.dijkstra.dto.TipoVehiculoResponseDTO;
import com.dijkstra.service.TipoVehiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tipos-vehiculo")
@RequiredArgsConstructor
public class TipoVehiculoController {

    private final TipoVehiculoService tipoVehiculoService;

    @PostMapping
    public ResponseEntity<?> crearTipoVehiculo(@RequestBody TipoVehiculoDTO tipoVehiculoDTO) {
        try {
            TipoVehiculoResponseDTO tipoVehiculo = tipoVehiculoService.crearTipoVehiculo(tipoVehiculoDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Tipo de vehículo creado exitosamente");
            response.put("tipoVehiculo", tipoVehiculo);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error interno del servidor");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarTipoVehiculo(@PathVariable Integer id, @RequestBody TipoVehiculoDTO tipoVehiculoDTO) throws DataIntegrityViolationException {
        try {
            TipoVehiculoResponseDTO tipoVehiculo = tipoVehiculoService.actualizarTipoVehiculo(id, tipoVehiculoDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Tipo de vehículo actualizado exitosamente");
            response.put("tipoVehiculo", tipoVehiculo);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error interno del servidor");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // Los demás métodos del controller permanecen igual...
    @GetMapping
    public ResponseEntity<List<TipoVehiculoResponseDTO>> obtenerTodosTiposVehiculo() {
        List<TipoVehiculoResponseDTO> tiposVehiculo = tipoVehiculoService.obtenerTodosTiposVehiculo();
        return ResponseEntity.ok(tiposVehiculo);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<TipoVehiculoResponseDTO>> obtenerTiposVehiculoActivos() {
        List<TipoVehiculoResponseDTO> tiposVehiculo = tipoVehiculoService.obtenerTiposVehiculoActivos();
        return ResponseEntity.ok(tiposVehiculo);
    }

    @GetMapping("/nombres")
    public ResponseEntity<List<TipoVehiculoNombreDTO>> obtenerNombresTiposVehiculo() {
        List<TipoVehiculoNombreDTO> nombres = tipoVehiculoService.obtenerNombresTiposVehiculo();
        return ResponseEntity.ok(nombres);
    }

    @GetMapping("/nombres/todos")
    public ResponseEntity<List<TipoVehiculoNombreDTO>> obtenerTodosNombresTiposVehiculo() {
        List<TipoVehiculoNombreDTO> nombres = tipoVehiculoService.obtenerTodosNombresTiposVehiculo();
        return ResponseEntity.ok(nombres);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerTipoVehiculoPorId(@PathVariable Integer id) {
        try {
            TipoVehiculoResponseDTO tipoVehiculo = tipoVehiculoService.obtenerTipoVehiculoPorId(id);
            return ResponseEntity.ok(tipoVehiculo);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstadoTipoVehiculo(@PathVariable Integer id, @RequestParam Boolean activo) {
        try {
            TipoVehiculoResponseDTO tipoVehiculo = tipoVehiculoService.cambiarEstadoTipoVehiculo(id, activo);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Estado del tipo de vehículo actualizado");
            response.put("tipoVehiculo", tipoVehiculo);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
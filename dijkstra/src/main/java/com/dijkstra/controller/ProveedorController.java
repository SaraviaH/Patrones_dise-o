package com.dijkstra.controller;

import com.dijkstra.dto.ProveedorDTO;
import com.dijkstra.dto.ProveedorResponseDTO;
import com.dijkstra.service.ProveedorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/proveedores")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    @PostMapping
    public ResponseEntity<?> crearProveedor(@RequestBody ProveedorDTO proveedorDTO) {
        try {
            ProveedorResponseDTO proveedor = proveedorService.crearProveedor(proveedorDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Proveedor creado exitosamente");
            response.put("proveedor", proveedor);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<ProveedorResponseDTO>> obtenerTodosProveedores() {
        List<ProveedorResponseDTO> proveedores = proveedorService.obtenerTodosProveedores();
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ProveedorResponseDTO>> obtenerProveedoresActivos() {
        List<ProveedorResponseDTO> proveedores = proveedorService.obtenerProveedoresActivos();
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerProveedorPorId(@PathVariable Integer id) {
        try {
            ProveedorResponseDTO proveedor = proveedorService.obtenerProveedorPorId(id);
            return ResponseEntity.ok(proveedor);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarProveedor(@PathVariable Integer id, 
                                               @RequestBody ProveedorDTO proveedorDTO) {
        try {
            ProveedorResponseDTO proveedor = proveedorService.actualizarProveedor(id, proveedorDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Proveedor actualizado exitosamente");
            response.put("proveedor", proveedor);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProveedor(@PathVariable Integer id) {
        try {
            proveedorService.eliminarProveedor(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Proveedor eliminado exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstadoProveedor(@PathVariable Integer id, 
                                                  @RequestParam Boolean activo) {
        try {
            ProveedorResponseDTO proveedor = proveedorService.cambiarEstadoProveedor(id, activo);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Estado del proveedor actualizado");
            response.put("proveedor", proveedor);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProveedorResponseDTO>> buscarProveedores(@RequestParam String search) {
        List<ProveedorResponseDTO> proveedores = proveedorService.buscarProveedores(search);
        return ResponseEntity.ok(proveedores);
    }
}
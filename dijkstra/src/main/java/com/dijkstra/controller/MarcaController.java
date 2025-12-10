package com.dijkstra.controller;

import com.dijkstra.dto.MarcaDTO;
import com.dijkstra.service.MarcaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marcas")
@RequiredArgsConstructor
public class MarcaController {

    private final MarcaService marcaService;

    @PostMapping
    public ResponseEntity<?> crearMarca(@RequestBody MarcaDTO marcaDTO) {
        try {
            MarcaDTO marca = marcaService.crearMarca(marcaDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Marca creada exitosamente");
            response.put("marca", marca);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<MarcaDTO>> obtenerTodasMarcas() {
        List<MarcaDTO> marcas = marcaService.obtenerTodasMarcas();
        return ResponseEntity.ok(marcas);
    }

    @GetMapping("/activas")
    public ResponseEntity<List<MarcaDTO>> obtenerMarcasActivas() {
        List<MarcaDTO> marcas = marcaService.obtenerMarcasActivas();
        return ResponseEntity.ok(marcas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerMarcaPorId(@PathVariable Integer id) {
        try {
            MarcaDTO marca = marcaService.obtenerMarcaPorId(id);
            return ResponseEntity.ok(marca);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarMarca(@PathVariable Integer id, 
                                           @RequestBody MarcaDTO marcaDTO) {
        try {
            MarcaDTO marca = marcaService.actualizarMarca(id, marcaDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Marca actualizada exitosamente");
            response.put("marca", marca);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarMarca(@PathVariable Integer id) {
        try {
            marcaService.eliminarMarca(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Marca eliminada exitosamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstadoMarca(@PathVariable Integer id, 
                                              @RequestParam Boolean activo) {
        try {
            MarcaDTO marca = marcaService.cambiarEstadoMarca(id, activo);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Estado de la marca actualizado");
            response.put("marca", marca);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
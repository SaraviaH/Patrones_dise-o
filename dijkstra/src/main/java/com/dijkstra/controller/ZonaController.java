// src/main/java/com/dijkstra/controller/ZonaController.java
package com.dijkstra.controller;

import com.dijkstra.dto.ZonaRequest;
import com.dijkstra.dto.ZonaResponse;
import com.dijkstra.model.Zona;
import com.dijkstra.service.ZonaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zonas")
@RequiredArgsConstructor
public class ZonaController {

    private final ZonaService zonaService;

    @GetMapping
    public ResponseEntity<List<ZonaResponse>> getAllZonas() {
        return ResponseEntity.ok(zonaService.getAllZonas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ZonaResponse> getZonaById(@PathVariable Integer id) {  // ✅ CORREGIDO: Integer
        return ResponseEntity.ok(zonaService.getZonaById(id));
    }

    @PostMapping
    public ResponseEntity<ZonaResponse> createZona(@Valid @RequestBody ZonaRequest request) {
        return ResponseEntity.ok(zonaService.createZona(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ZonaResponse> updateZona(
            @PathVariable Integer id,  // ✅ CORREGIDO: Integer
            @Valid @RequestBody ZonaRequest request) {
        return ResponseEntity.ok(zonaService.updateZona(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteZona(@PathVariable Integer id) {  // ✅ CORREGIDO: Integer
        zonaService.deleteZona(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<ZonaResponse>> getZonasByTipo(@PathVariable Zona.TipoZona tipo) {
        return ResponseEntity.ok(zonaService.getZonasByTipo(tipo));
    }

    @GetMapping("/almacenes")
    public ResponseEntity<List<ZonaResponse>> getAlmacenesActivos() {
        return ResponseEntity.ok(zonaService.getAlmacenesActivos());
    }
}
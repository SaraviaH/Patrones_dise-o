package com.dijkstra.controller;

import com.dijkstra.dto.RutaDTO;
import com.dijkstra.service.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {

    @Autowired
    private RutaService rutaService;

    @GetMapping
    public ResponseEntity<List<RutaDTO>> getAllRutas(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean activo) {
        
        List<RutaDTO> rutasDTO = rutaService.getRutasFiltradas(search, activo);
        return ResponseEntity.ok(rutasDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRutaById(@PathVariable Integer id) { // ✅ CAMBIAR: Long → Integer
        return rutaService.getRutaById(id);
    }

    @PostMapping
    public ResponseEntity<?> createRuta(@RequestBody RutaDTO rutaDTO) {
        return rutaService.createRuta(rutaDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRuta(@PathVariable Integer id, @RequestBody RutaDTO rutaDTO) { // ✅ CAMBIAR: Long → Integer
        return rutaService.updateRuta(id, rutaDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRuta(@PathVariable Integer id) { // ✅ CAMBIAR: Long → Integer
        return rutaService.deleteRuta(id);
    }

    @PatchMapping("/{id}/toggle-activo")
    public ResponseEntity<?> toggleActivo(@PathVariable Integer id) { // ✅ CAMBIAR: Long → Integer
        return rutaService.toggleActivo(id);
    }

    @GetMapping("/zona/{zonaId}")
    public ResponseEntity<List<RutaDTO>> getRutasPorZona(@PathVariable Integer zonaId) { // ✅ CAMBIAR: Long → Integer
        List<RutaDTO> rutasDTO = rutaService.getRutasPorZona(zonaId);
        return ResponseEntity.ok(rutasDTO);
    }
}
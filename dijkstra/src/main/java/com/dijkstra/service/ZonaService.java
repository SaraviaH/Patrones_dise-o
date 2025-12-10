// src/main/java/com/dijkstra/service/ZonaService.java
package com.dijkstra.service;

import com.dijkstra.dto.ZonaRequest;
import com.dijkstra.dto.ZonaResponse;
import com.dijkstra.exception.ResourceNotFoundException;
import com.dijkstra.model.Zona;
import com.dijkstra.repository.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ZonaService {

    private final ZonaRepository zonaRepository;

    public List<ZonaResponse> getAllZonas() {
        return zonaRepository.findByActivoTrue()
                .stream()
                .map(ZonaResponse::new)
                .collect(Collectors.toList());
    }

    public ZonaResponse getZonaById(Integer id) {  // ✅ CORREGIDO: Integer
        Zona zona = zonaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona no encontrada con ID: " + id));
        return new ZonaResponse(zona);
    }

    @Transactional
    public ZonaResponse createZona(ZonaRequest request) {
        // Validar nombre único
        if (zonaRepository.existsByNombreAndIdNot(request.getNombre(), 0)) {  // ✅ CORREGIDO: 0 en lugar de 0L
            throw new IllegalArgumentException("Ya existe una zona con el nombre: " + request.getNombre());
        }

        Zona zona = new Zona();
        zona.setNombre(request.getNombre());
        zona.setTipo(request.getTipo());
        zona.setLatitud(request.getLatitud());
        zona.setLongitud(request.getLongitud());
        zona.setActivo(true);

        Zona savedZona = zonaRepository.save(zona);
        
        // Generar código después de tener el ID
        String prefix = savedZona.getTipo() == Zona.TipoZona.ALMACEN ? "ALM" : "ENT";
        savedZona.setCodigo(prefix + String.format("%02d", savedZona.getId()));
        
        Zona finalZona = zonaRepository.save(savedZona);
        return new ZonaResponse(finalZona);
    }

    @Transactional
    public ZonaResponse updateZona(Integer id, ZonaRequest request) {  // ✅ CORREGIDO: Integer
        Zona zona = zonaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona no encontrada con ID: " + id));

        // Validar nombre único excluyendo el actual
        if (zonaRepository.existsByNombreAndIdNot(request.getNombre(), id)) {
            throw new IllegalArgumentException("Ya existe una zona con el nombre: " + request.getNombre());
        }

        zona.setNombre(request.getNombre());
        zona.setTipo(request.getTipo());
        zona.setLatitud(request.getLatitud());
        zona.setLongitud(request.getLongitud());

        // Regenerar código si cambió el tipo
        String currentPrefix = zona.getCodigo().substring(0, 3);
        String newPrefix = zona.getTipo() == Zona.TipoZona.ALMACEN ? "ALM" : "ENT";
        if (!currentPrefix.equals(newPrefix)) {
            zona.setCodigo(newPrefix + String.format("%02d", zona.getId()));
        }

        Zona updatedZona = zonaRepository.save(zona);
        return new ZonaResponse(updatedZona);
    }

    @Transactional
    public void deleteZona(Integer id) {  // ✅ CORREGIDO: Integer
        Zona zona = zonaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona no encontrada con ID: " + id));
        
        // Soft delete
        zona.setActivo(false);
        zonaRepository.save(zona);
    }

    public List<ZonaResponse> getZonasByTipo(Zona.TipoZona tipo) {
        return zonaRepository.findByTipoAndActivoTrue(tipo)
                .stream()
                .map(ZonaResponse::new)
                .collect(Collectors.toList());
    }

    public List<ZonaResponse> getAlmacenesActivos() {
        return zonaRepository.findAlmacenesActivos()
                .stream()
                .map(ZonaResponse::new)
                .collect(Collectors.toList());
    }
}
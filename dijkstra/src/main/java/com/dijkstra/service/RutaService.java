package com.dijkstra.service;

import com.dijkstra.dto.RutaDTO;
import com.dijkstra.model.Ruta;
import com.dijkstra.repository.RutaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class RutaService {

    @Autowired
    private RutaRepository rutaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<Ruta> findByActivoFalse() {
        return rutaRepository.findByActivoFalse();
    }

    public List<RutaDTO> getRutasFiltradas(String search, Boolean activo) {
        List<Ruta> rutas;
        
        if (search != null && !search.trim().isEmpty()) {
            rutas = rutaRepository.searchActiveRoutes(search.trim());
        } else if (activo != null) {
            rutas = activo ? rutaRepository.findByActivoTrue() : findByActivoFalse();
        } else {
            rutas = rutaRepository.findAll();
        }

        return rutas.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ResponseEntity<?> getRutaById(Integer id) { // ✅ CAMBIAR: Long → Integer
        Optional<Ruta> ruta = rutaRepository.findById(id);
        if (ruta.isPresent()) {
            return ResponseEntity.ok(convertToDTO(ruta.get()));
        }
        return createErrorResponse("Ruta no encontrada", 404);
    }

    public ResponseEntity<?> createRuta(RutaDTO rutaDTO) {
        try {
            Ruta ruta = new Ruta();
            updateRutaFromDTO(ruta, rutaDTO);
            Ruta savedRuta = rutaRepository.save(ruta);
            
            return createSuccessResponse("Ruta creada exitosamente", convertToDTO(savedRuta));
        } catch (Exception e) {
            return createErrorResponse("Error al crear la ruta: " + e.getMessage(), 400);
        }
    }

    public ResponseEntity<?> updateRuta(Integer id, RutaDTO rutaDTO) { // ✅ CAMBIAR: Long → Integer
        try {
            Optional<Ruta> rutaOpt = rutaRepository.findById(id);
            if (rutaOpt.isPresent()) {
                Ruta ruta = rutaOpt.get();
                updateRutaFromDTO(ruta, rutaDTO);
                Ruta updatedRuta = rutaRepository.save(ruta);
                return createSuccessResponse("Ruta actualizada exitosamente", convertToDTO(updatedRuta));
            }
            return createErrorResponse("Ruta no encontrada", 404);
        } catch (Exception e) {
            return createErrorResponse("Error al actualizar la ruta: " + e.getMessage(), 400);
        }
    }

    public ResponseEntity<?> deleteRuta(Integer id) { // ✅ CAMBIAR: Long → Integer
        try {
            if (rutaRepository.existsById(id)) {
                rutaRepository.deleteById(id);
                return createSuccessResponse("Ruta eliminada exitosamente", null);
            }
            return createErrorResponse("Ruta no encontrada", 404);
        } catch (Exception e) {
            return createErrorResponse("Error al eliminar la ruta: " + e.getMessage(), 400);
        }
    }

    public ResponseEntity<?> toggleActivo(Integer id) { // ✅ CAMBIAR: Long → Integer
        try {
            Optional<Ruta> rutaOpt = rutaRepository.findById(id);
            if (rutaOpt.isPresent()) {
                Ruta ruta = rutaOpt.get();
                ruta.setActivo(!ruta.getActivo());
                Ruta updatedRuta = rutaRepository.save(ruta);
                String message = updatedRuta.getActivo() ? "Ruta activada" : "Ruta desactivada";
                return createSuccessResponse(message, convertToDTO(updatedRuta));
            }
            return createErrorResponse("Ruta no encontrada", 404);
        } catch (Exception e) {
            return createErrorResponse("Error al cambiar estado de la ruta: " + e.getMessage(), 400);
        }
    }

    public List<RutaDTO> getRutasPorZona(Integer zonaId) { // ✅ CAMBIAR: Long → Integer
        List<Ruta> rutas = rutaRepository.findByZonaOrigenIdAndActivoTrue(zonaId);
        return rutas.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Métodos auxiliares privados
    private void updateRutaFromDTO(Ruta ruta, RutaDTO rutaDTO) {
        ruta.setNombre(rutaDTO.getNombre());
        ruta.setZonaOrigenId(rutaDTO.getZonaOrigenId());
        ruta.setZonaDestinoId(rutaDTO.getZonaDestinoId());
        ruta.setOrigenNombre(rutaDTO.getOrigenNombre());
        ruta.setDestinoNombre(rutaDTO.getDestinoNombre());
        ruta.setDistancia(rutaDTO.getDistancia());
        ruta.setTiempoEstimado(rutaDTO.getTiempoEstimado());
        ruta.setGeometria(rutaDTO.getGeometria());
        ruta.setDatosRuta(rutaDTO.getDatosRuta());
        ruta.setNumeroPuntos(rutaDTO.getNumeroPuntos());
        ruta.setBboxMinLat(rutaDTO.getBboxMinLat());
        ruta.setBboxMinLng(rutaDTO.getBboxMinLng());
        ruta.setBboxMaxLat(rutaDTO.getBboxMaxLat());
        ruta.setBboxMaxLng(rutaDTO.getBboxMaxLng());
        
        if (rutaDTO.getActivo() != null) {
            ruta.setActivo(rutaDTO.getActivo());
        }
    }

    private ResponseEntity<Map<String, Object>> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        if (data != null) {
            response.put("data", data);
        }
        return ResponseEntity.ok(response);
    }

    private ResponseEntity<Map<String, Object>> createErrorResponse(String message, int status) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return ResponseEntity.status(status).body(response);
    }

    // Mantener el método convertToDTO tal como está
    public RutaDTO convertToDTO(Ruta ruta) {
        RutaDTO dto = new RutaDTO();
        dto.setId(ruta.getId());
        dto.setNombre(ruta.getNombre());
        dto.setZonaOrigenId(ruta.getZonaOrigenId());
        dto.setZonaDestinoId(ruta.getZonaDestinoId());
        dto.setOrigenNombre(ruta.getOrigenNombre());
        dto.setDestinoNombre(ruta.getDestinoNombre());
        dto.setDistancia(ruta.getDistancia());
        dto.setTiempoEstimado(ruta.getTiempoEstimado());
        dto.setGeometria(ruta.getGeometria());
        dto.setDatosRuta(ruta.getDatosRuta());
        dto.setNumeroPuntos(ruta.getNumeroPuntos());
        dto.setBboxMinLat(ruta.getBboxMinLat());
        dto.setBboxMinLng(ruta.getBboxMinLng());
        dto.setBboxMaxLat(ruta.getBboxMaxLat());
        dto.setBboxMaxLng(ruta.getBboxMaxLng());
        dto.setActivo(ruta.getActivo());
        dto.setFechaCreacion(ruta.getFechaCreacion());

        // Parsear JSON strings a objetos
        try {
            if (ruta.getGeometria() != null) {
                dto.setGeometriaParsed(objectMapper.readValue(ruta.getGeometria(), Object.class));
            }
            if (ruta.getDatosRuta() != null) {
                dto.setDatosRutaParsed(objectMapper.readValue(ruta.getDatosRuta(), Object.class));
            }
        } catch (JsonProcessingException e) {
            // Si hay error al parsear, simplemente no se setean los campos parsed
        }

        return dto;
    }
}
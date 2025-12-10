package com.dijkstra.service;

import com.dijkstra.dto.TipoVehiculoDTO;
import com.dijkstra.dto.TipoVehiculoNombreDTO;
import com.dijkstra.dto.TipoVehiculoResponseDTO;
import com.dijkstra.model.TipoVehiculo;
import com.dijkstra.repository.TipoVehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TipoVehiculoService {

    private final TipoVehiculoRepository tipoVehiculoRepository;

    public TipoVehiculoResponseDTO crearTipoVehiculo(TipoVehiculoDTO tipoVehiculoDTO) {
        // Validar campos requeridos para creación
        if (tipoVehiculoDTO.getNombre() == null || tipoVehiculoDTO.getNombre().trim().isEmpty()) {
            throw new RuntimeException("El nombre es obligatorio");
        }
        if (tipoVehiculoDTO.getCapacidadMaxKg() == null) {
            throw new RuntimeException("La capacidad máxima es obligatoria");
        }
        if (tipoVehiculoDTO.getConsumoLitrosKm() == null) {
            throw new RuntimeException("El consumo es obligatorio");
        }

        if (tipoVehiculoRepository.existsByNombre(tipoVehiculoDTO.getNombre())) {
            throw new RuntimeException("Ya existe un tipo de vehículo con ese nombre");
        }

        TipoVehiculo tipoVehiculo = new TipoVehiculo();
        tipoVehiculo.setNombre(tipoVehiculoDTO.getNombre().trim());
        tipoVehiculo.setCapacidadMaxKg(tipoVehiculoDTO.getCapacidadMaxKg());
        tipoVehiculo.setConsumoLitrosKm(tipoVehiculoDTO.getConsumoLitrosKm());
        tipoVehiculo.setVelocidadPromedioKmh(tipoVehiculoDTO.getVelocidadPromedioKmh());
        tipoVehiculo.setActivo(tipoVehiculoDTO.getActivo() != null ? tipoVehiculoDTO.getActivo() : true);

        TipoVehiculo tipoVehiculoGuardado = tipoVehiculoRepository.save(tipoVehiculo);
        return convertToDTO(tipoVehiculoGuardado);
    }

    @Transactional
    public TipoVehiculoResponseDTO actualizarTipoVehiculo(Integer id, TipoVehiculoDTO tipoVehiculoDTO) {
        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        // Validar nombre único solo si se está cambiando el nombre
        if (tipoVehiculoDTO.getNombre() != null && 
            !tipoVehiculoDTO.getNombre().trim().isEmpty() &&
            !tipoVehiculo.getNombre().equals(tipoVehiculoDTO.getNombre()) &&
            tipoVehiculoRepository.existsByNombre(tipoVehiculoDTO.getNombre())) {
            throw new RuntimeException("Ya existe un tipo de vehículo con ese nombre");
        }

        // Actualizar solo los campos que vienen en el DTO (actualización parcial)
        if (tipoVehiculoDTO.getNombre() != null && !tipoVehiculoDTO.getNombre().trim().isEmpty()) {
            tipoVehiculo.setNombre(tipoVehiculoDTO.getNombre().trim());
        }
        
        if (tipoVehiculoDTO.getCapacidadMaxKg() != null) {
            tipoVehiculo.setCapacidadMaxKg(tipoVehiculoDTO.getCapacidadMaxKg());
        }
        
        if (tipoVehiculoDTO.getConsumoLitrosKm() != null) {
            tipoVehiculo.setConsumoLitrosKm(tipoVehiculoDTO.getConsumoLitrosKm());
        }
        
        if (tipoVehiculoDTO.getVelocidadPromedioKmh() != null) {
            tipoVehiculo.setVelocidadPromedioKmh(tipoVehiculoDTO.getVelocidadPromedioKmh());
        }
        
        if (tipoVehiculoDTO.getActivo() != null) {
            tipoVehiculo.setActivo(tipoVehiculoDTO.getActivo());
        }

        TipoVehiculo tipoVehiculoActualizado = tipoVehiculoRepository.save(tipoVehiculo);
        return convertToDTO(tipoVehiculoActualizado);
    }

    // Los demás métodos permanecen igual...
    public List<TipoVehiculoResponseDTO> obtenerTodosTiposVehiculo() {
        return tipoVehiculoRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TipoVehiculoResponseDTO> obtenerTiposVehiculoActivos() {
        return tipoVehiculoRepository.findByActivoTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TipoVehiculoNombreDTO> obtenerNombresTiposVehiculo() {
        return tipoVehiculoRepository.findNombresActivos();
    }

    public List<TipoVehiculoNombreDTO> obtenerTodosNombresTiposVehiculo() {
        return tipoVehiculoRepository.findAllNombres();
    }

    public TipoVehiculoResponseDTO cambiarEstadoTipoVehiculo(Integer id, Boolean activo) {
        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        tipoVehiculo.setActivo(activo);
        TipoVehiculo tipoVehiculoActualizado = tipoVehiculoRepository.save(tipoVehiculo);
        return convertToDTO(tipoVehiculoActualizado);
    }

    public TipoVehiculoResponseDTO obtenerTipoVehiculoPorId(Integer id) {
        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));
        return convertToDTO(tipoVehiculo);
    }

    private TipoVehiculoResponseDTO convertToDTO(TipoVehiculo tipoVehiculo) {
        TipoVehiculoResponseDTO dto = new TipoVehiculoResponseDTO();
        dto.setId(tipoVehiculo.getId());
        dto.setNombre(tipoVehiculo.getNombre());
        dto.setCapacidadMaxKg(tipoVehiculo.getCapacidadMaxKg());
        dto.setConsumoLitrosKm(tipoVehiculo.getConsumoLitrosKm());
        dto.setVelocidadPromedioKmh(tipoVehiculo.getVelocidadPromedioKmh());
        dto.setActivo(tipoVehiculo.getActivo());
        return dto;
    }
}
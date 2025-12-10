package com.dijkstra.service;

import com.dijkstra.dto.ConductorDTO;
import com.dijkstra.dto.ConductorResponseDTO;
import com.dijkstra.dto.UsuarioResponseDTO;
import com.dijkstra.dto.VehiculoResponseDTO;
import com.dijkstra.model.Conductor;
import com.dijkstra.model.Usuario;
import com.dijkstra.model.Vehiculo;
import com.dijkstra.repository.ConductorRepository;
import com.dijkstra.repository.UsuarioRepository;
import com.dijkstra.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConductorService {

    private final ConductorRepository conductorRepository;
    private final UsuarioRepository usuarioRepository;
    private final VehiculoRepository vehiculoRepository;
    private final UsuarioService usuarioService;
    private final VehiculoService vehiculoService;

    public ConductorResponseDTO crearConductor(ConductorDTO conductorDTO) {
        // Validar que el usuario existe y es conductor
        Usuario usuario = usuarioRepository.findById(conductorDTO.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!usuario.getRol().equals(Usuario.Rol.CONDUCTOR)) {
            throw new RuntimeException("El usuario seleccionado no tiene rol de conductor");
        }

        // Validar que el vehículo existe
        Vehiculo vehiculo = vehiculoRepository.findById(conductorDTO.getVehiculoId())
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));

        // Validar que el conductor no esté ya asignado
        if (conductorRepository.existsByUsuarioId(conductorDTO.getUsuarioId())) {
            throw new RuntimeException("Este usuario ya está asignado como conductor");
        }

        // Validar que el vehículo no esté ya asignado
        if (conductorRepository.existsByVehiculoId(conductorDTO.getVehiculoId())) {
            throw new RuntimeException("Este vehículo ya está asignado a otro conductor");
        }

        // Crear el conductor
        Conductor conductor = new Conductor();
        conductor.setUsuario(usuario);
        conductor.setVehiculo(vehiculo);
        conductor.setLicencia(conductorDTO.getLicencia());
        conductor.setEstado(conductorDTO.getEstado());
        conductor.setCalificacion(conductorDTO.getCalificacion());
        conductor.setTotalEntregas(conductorDTO.getTotalEntregas());

        Conductor conductorGuardado = conductorRepository.save(conductor);

        return convertToDTO(conductorGuardado);
    }

    public List<ConductorResponseDTO> obtenerTodosConductores() {
        return conductorRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ConductorResponseDTO obtenerConductorPorId(Integer id) {
        Conductor conductor = conductorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conductor no encontrado"));
        return convertToDTO(conductor);
    }

    public ConductorResponseDTO actualizarConductor(Integer id, ConductorDTO conductorDTO) {
        Conductor conductor = conductorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conductor no encontrado"));

        if (conductorDTO.getLicencia() != null) {
            conductor.setLicencia(conductorDTO.getLicencia());
        }
        if (conductorDTO.getEstado() != null) {
            conductor.setEstado(conductorDTO.getEstado());
        }
        if (conductorDTO.getCalificacion() != null) {
            conductor.setCalificacion(conductorDTO.getCalificacion());
        }
        if (conductorDTO.getTotalEntregas() != null) {
            conductor.setTotalEntregas(conductorDTO.getTotalEntregas());
        }

        Conductor conductorActualizado = conductorRepository.save(conductor);
        return convertToDTO(conductorActualizado);
    }

    public void eliminarConductor(Integer id) {
        Conductor conductor = conductorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conductor no encontrado"));
        conductorRepository.delete(conductor);
    }

    private ConductorResponseDTO convertToDTO(Conductor conductor) {
        ConductorResponseDTO dto = new ConductorResponseDTO();
        dto.setId(conductor.getId());
        
        // Convertir usuario a DTO
        UsuarioResponseDTO usuarioDTO = usuarioService.convertToDTO(conductor.getUsuario());
        dto.setUsuario(usuarioDTO);
        
        // Convertir vehículo a DTO
        VehiculoResponseDTO vehiculoDTO = vehiculoService.convertToDTO(conductor.getVehiculo());
        dto.setVehiculo(vehiculoDTO);
        
        dto.setLicencia(conductor.getLicencia());
        dto.setEstado(conductor.getEstado());
        dto.setCalificacion(conductor.getCalificacion());
        dto.setTotalEntregas(conductor.getTotalEntregas());
        
        return dto;
    }
    public ConductorResponseDTO obtenerConductorPorUsuarioId(Integer usuarioId) {
    Conductor conductor = conductorRepository.findByUsuarioId(usuarioId)
            .orElseThrow(() -> new RuntimeException("Conductor no encontrado para este usuario"));
    return convertToDTO(conductor);
}

public ConductorResponseDTO obtenerConductorPorVehiculoId(Integer vehiculoId) {
    Conductor conductor = conductorRepository.findByVehiculoId(vehiculoId)
            .orElseThrow(() -> new RuntimeException("Conductor no encontrado para este vehículo"));
    return convertToDTO(conductor);
}
}
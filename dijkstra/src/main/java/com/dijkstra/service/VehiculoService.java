package com.dijkstra.service;

import com.dijkstra.dto.VehiculoDTO;
import com.dijkstra.dto.VehiculoResponseDTO;
import com.dijkstra.dto.TipoVehiculoResponseDTO;
import com.dijkstra.model.Vehiculo;
import com.dijkstra.model.TipoVehiculo;
import com.dijkstra.repository.VehiculoRepository;
import com.dijkstra.repository.TipoVehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;

    public VehiculoResponseDTO crearVehiculo(VehiculoDTO vehiculoDTO) {
        // Validar que no exista otra placa
        if (vehiculoRepository.existsByPlaca(vehiculoDTO.getPlaca())) {
            throw new RuntimeException("Ya existe un vehículo con esa placa");
        }

        // Validar que el tipo de vehículo exista y esté activo
        TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(vehiculoDTO.getTipoVehiculoId())
                .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));

        if (!tipoVehiculo.getActivo()) {
            throw new RuntimeException("El tipo de vehículo no está activo");
        }

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setTipoVehiculo(tipoVehiculo);
        vehiculo.setPlaca(vehiculoDTO.getPlaca().toUpperCase());
        vehiculo.setMarca(vehiculoDTO.getMarca());
        vehiculo.setModelo(vehiculoDTO.getModelo());
        
        if (vehiculoDTO.getEstado() != null) {
            try {
                vehiculo.setEstado(Vehiculo.Estado.valueOf(vehiculoDTO.getEstado()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Estado inválido. Valores permitidos: DISPONIBLE, EN_RUTA, MANTENIMIENTO");
            }
        }
        
        vehiculo.setActivo(vehiculoDTO.getActivo() != null ? vehiculoDTO.getActivo() : true);

        Vehiculo vehiculoGuardado = vehiculoRepository.save(vehiculo);
        return convertToDTO(vehiculoGuardado);
    }

    public List<VehiculoResponseDTO> obtenerTodosVehiculos() {
        return vehiculoRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<VehiculoResponseDTO> obtenerVehiculosActivos() {
        return vehiculoRepository.findByActivoTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<VehiculoResponseDTO> obtenerVehiculosActivosConTipoActivo() {
        return vehiculoRepository.findActivosConTipoActivo().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<VehiculoResponseDTO> obtenerVehiculosPorTipo(Integer tipoVehiculoId) {
        return vehiculoRepository.findByTipoVehiculoIdAndActivoTrue(tipoVehiculoId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<VehiculoResponseDTO> obtenerVehiculosPorEstado(String estado) {
        try {
            Vehiculo.Estado estadoEnum = Vehiculo.Estado.valueOf(estado);
            return vehiculoRepository.findByEstadoAndActivoTrue(estadoEnum).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido. Valores permitidos: DISPONIBLE, EN_RUTA, MANTENIMIENTO");
        }
    }

    public VehiculoResponseDTO obtenerVehiculoPorId(Integer id) {
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));
        return convertToDTO(vehiculo);
    }

    public VehiculoResponseDTO actualizarVehiculo(Integer id, VehiculoDTO vehiculoDTO) {
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));

        // Validar placa única si se está cambiando
        if (vehiculoDTO.getPlaca() != null && !vehiculo.getPlaca().equals(vehiculoDTO.getPlaca())) {
            if (vehiculoRepository.existsByPlaca(vehiculoDTO.getPlaca())) {
                throw new RuntimeException("Ya existe un vehículo con esa placa");
            }
            vehiculo.setPlaca(vehiculoDTO.getPlaca().toUpperCase());
        }

        // Validar tipo de vehículo si se está cambiando
        if (vehiculoDTO.getTipoVehiculoId() != null) {
            TipoVehiculo tipoVehiculo = tipoVehiculoRepository.findById(vehiculoDTO.getTipoVehiculoId())
                    .orElseThrow(() -> new RuntimeException("Tipo de vehículo no encontrado"));
            
            if (!tipoVehiculo.getActivo()) {
                throw new RuntimeException("El tipo de vehículo no está activo");
            }
            vehiculo.setTipoVehiculo(tipoVehiculo);
        }

        if (vehiculoDTO.getMarca() != null) {
            vehiculo.setMarca(vehiculoDTO.getMarca());
        }

        if (vehiculoDTO.getModelo() != null) {
            vehiculo.setModelo(vehiculoDTO.getModelo());
        }

        if (vehiculoDTO.getEstado() != null) {
            try {
                vehiculo.setEstado(Vehiculo.Estado.valueOf(vehiculoDTO.getEstado()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Estado inválido. Valores permitidos: DISPONIBLE, EN_RUTA, MANTENIMIENTO");
            }
        }

        if (vehiculoDTO.getActivo() != null) {
            vehiculo.setActivo(vehiculoDTO.getActivo());
        }

        Vehiculo vehiculoActualizado = vehiculoRepository.save(vehiculo);
        return convertToDTO(vehiculoActualizado);
    }

    public VehiculoResponseDTO cambiarEstadoVehiculo(Integer id, Boolean activo) {
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));

        vehiculo.setActivo(activo);
        Vehiculo vehiculoActualizado = vehiculoRepository.save(vehiculo);
        return convertToDTO(vehiculoActualizado);
    }

    public VehiculoResponseDTO cambiarEstadoOperativo(Integer id, String estado) {
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));

        try {
            vehiculo.setEstado(Vehiculo.Estado.valueOf(estado));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido. Valores permitidos: DISPONIBLE, EN_RUTA, MANTENIMIENTO");
        }

        Vehiculo vehiculoActualizado = vehiculoRepository.save(vehiculo);
        return convertToDTO(vehiculoActualizado);
    }
public VehiculoResponseDTO convertToDTO(Vehiculo vehiculo) {
    VehiculoResponseDTO dto = new VehiculoResponseDTO();
    dto.setId(vehiculo.getId());
    dto.setPlaca(vehiculo.getPlaca());
    dto.setMarca(vehiculo.getMarca());
    dto.setModelo(vehiculo.getModelo());
    dto.setEstado(vehiculo.getEstado() != null ? vehiculo.getEstado().toString() : "DESCONOCIDO");
    dto.setActivo(vehiculo.getActivo());

    // Convertir el tipo de vehículo a DTO con validaciones
    if (vehiculo.getTipoVehiculo() != null) {
        TipoVehiculoResponseDTO tipoDTO = new TipoVehiculoResponseDTO();
        tipoDTO.setId(vehiculo.getTipoVehiculo().getId());
        tipoDTO.setNombre(vehiculo.getTipoVehiculo().getNombre() != null ? 
                         vehiculo.getTipoVehiculo().getNombre() : "Sin nombre");
        tipoDTO.setCapacidadMaxKg(vehiculo.getTipoVehiculo().getCapacidadMaxKg());
        tipoDTO.setConsumoLitrosKm(vehiculo.getTipoVehiculo().getConsumoLitrosKm());
        tipoDTO.setVelocidadPromedioKmh(vehiculo.getTipoVehiculo().getVelocidadPromedioKmh());
        tipoDTO.setActivo(vehiculo.getTipoVehiculo().getActivo());
        dto.setTipoVehiculo(tipoDTO);
    } else {
        // Crear un tipo de vehículo por defecto si es null
        TipoVehiculoResponseDTO tipoDTO = new TipoVehiculoResponseDTO();
        tipoDTO.setId(0);
        tipoDTO.setNombre("Tipo no asignado");
        tipoDTO.setActivo(false);
        dto.setTipoVehiculo(tipoDTO);
    }

    return dto;
}
}
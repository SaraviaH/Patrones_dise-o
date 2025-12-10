package com.dijkstra.service;

import com.dijkstra.dto.MarcaDTO;
import com.dijkstra.model.Marca;
import com.dijkstra.repository.MarcaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarcaService {

    private final MarcaRepository marcaRepository;

    public MarcaDTO crearMarca(MarcaDTO marcaDTO) {
        if (marcaRepository.existsByNombre(marcaDTO.getNombre())) {
            throw new RuntimeException("Ya existe una marca con ese nombre");
        }

        Marca marca = new Marca();
        marca.setNombre(marcaDTO.getNombre());
        marca.setDescripcion(marcaDTO.getDescripcion());
        marca.setActivo(marcaDTO.getActivo() != null ? marcaDTO.getActivo() : true);

        Marca savedMarca = marcaRepository.save(marca);
        return convertirADTO(savedMarca);
    }

    public List<MarcaDTO> obtenerTodasMarcas() {
        return marcaRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<MarcaDTO> obtenerMarcasActivas() {
        return marcaRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public MarcaDTO obtenerMarcaPorId(Integer id) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
        return convertirADTO(marca);
    }

    public MarcaDTO actualizarMarca(Integer id, MarcaDTO marcaDTO) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

        // Verificar si el nombre ya existe (excluyendo la marca actual)
        if (!marca.getNombre().equals(marcaDTO.getNombre()) && 
            marcaRepository.existsByNombre(marcaDTO.getNombre())) {
            throw new RuntimeException("Ya existe una marca con ese nombre");
        }

        marca.setNombre(marcaDTO.getNombre());
        marca.setDescripcion(marcaDTO.getDescripcion());
        if (marcaDTO.getActivo() != null) {
            marca.setActivo(marcaDTO.getActivo());
        }

        Marca updatedMarca = marcaRepository.save(marca);
        return convertirADTO(updatedMarca);
    }

    public void eliminarMarca(Integer id) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
        marcaRepository.delete(marca);
    }

    public MarcaDTO cambiarEstadoMarca(Integer id, Boolean activo) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
        marca.setActivo(activo);
        Marca updatedMarca = marcaRepository.save(marca);
        return convertirADTO(updatedMarca);
    }

    private MarcaDTO convertirADTO(Marca marca) {
        MarcaDTO dto = new MarcaDTO();
        dto.setId(marca.getId());
        dto.setNombre(marca.getNombre());
        dto.setDescripcion(marca.getDescripcion());
        dto.setActivo(marca.getActivo());
        return dto;
    }
}
package com.dijkstra.service;

import com.dijkstra.dto.MarcaDTO;
import com.dijkstra.dto.ProveedorDTO;
import com.dijkstra.dto.ProveedorResponseDTO;
import com.dijkstra.model.Marca;
import com.dijkstra.model.Proveedor;
import com.dijkstra.repository.MarcaRepository;
import com.dijkstra.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final MarcaRepository marcaRepository;

    public ProveedorResponseDTO crearProveedor(ProveedorDTO proveedorDTO) {
        Proveedor proveedor = new Proveedor();
        proveedor.setNombre(proveedorDTO.getNombre());
        proveedor.setContactoNombre(proveedorDTO.getContactoNombre());
        proveedor.setContactoEmail(proveedorDTO.getContactoEmail());
        proveedor.setContactoTelefono(proveedorDTO.getContactoTelefono());
        proveedor.setDireccion(proveedorDTO.getDireccion());
        proveedor.setTiempoCoordinacion(proveedorDTO.getTiempoCoordinacion() != null ? 
            proveedorDTO.getTiempoCoordinacion() : 24);
        proveedor.setActivo(proveedorDTO.getActivo() != null ? proveedorDTO.getActivo() : true);

        // Asignar marcas
        if (proveedorDTO.getMarcaIds() != null) {
            List<Marca> marcas = marcaRepository.findAllById(proveedorDTO.getMarcaIds());
            proveedor.setMarcas(new java.util.HashSet<>(marcas));
        }

        Proveedor savedProveedor = proveedorRepository.save(proveedor);
        return convertirADTO(savedProveedor);
    }

    public List<ProveedorResponseDTO> obtenerTodosProveedores() {
        return proveedorRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<ProveedorResponseDTO> obtenerProveedoresActivos() {
        return proveedorRepository.findByActivoTrue().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public ProveedorResponseDTO obtenerProveedorPorId(Integer id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
        return convertirADTO(proveedor);
    }

    @Transactional
    public ProveedorResponseDTO actualizarProveedor(Integer id, ProveedorDTO proveedorDTO) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

        proveedor.setNombre(proveedorDTO.getNombre());
        proveedor.setContactoNombre(proveedorDTO.getContactoNombre());
        proveedor.setContactoEmail(proveedorDTO.getContactoEmail());
        proveedor.setContactoTelefono(proveedorDTO.getContactoTelefono());
        proveedor.setDireccion(proveedorDTO.getDireccion());
        proveedor.setTiempoCoordinacion(proveedorDTO.getTiempoCoordinacion());
        
        if (proveedorDTO.getActivo() != null) {
            proveedor.setActivo(proveedorDTO.getActivo());
        }

        // Actualizar marcas
        if (proveedorDTO.getMarcaIds() != null) {
            List<Marca> marcas = marcaRepository.findAllById(proveedorDTO.getMarcaIds());
            proveedor.getMarcas().clear();
            proveedor.getMarcas().addAll(marcas);
        }

        Proveedor updatedProveedor = proveedorRepository.save(proveedor);
        return convertirADTO(updatedProveedor);
    }

    public void eliminarProveedor(Integer id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
        proveedorRepository.delete(proveedor);
    }

    public ProveedorResponseDTO cambiarEstadoProveedor(Integer id, Boolean activo) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
        proveedor.setActivo(activo);
        Proveedor updatedProveedor = proveedorRepository.save(proveedor);
        return convertirADTO(updatedProveedor);
    }

    public List<ProveedorResponseDTO> buscarProveedores(String search) {
        return proveedorRepository.search(search).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    private ProveedorResponseDTO convertirADTO(Proveedor proveedor) {
        ProveedorResponseDTO dto = new ProveedorResponseDTO();
        dto.setId(proveedor.getId());
        dto.setNombre(proveedor.getNombre());
        dto.setContactoNombre(proveedor.getContactoNombre());
        dto.setContactoEmail(proveedor.getContactoEmail());
        dto.setContactoTelefono(proveedor.getContactoTelefono());
        dto.setDireccion(proveedor.getDireccion());
        dto.setTiempoCoordinacion(proveedor.getTiempoCoordinacion());
        dto.setActivo(proveedor.getActivo());
        dto.setFechaRegistro(proveedor.getFechaRegistro());

        // Convertir marcas a DTOs
        List<MarcaDTO> marcasDTO = proveedor.getMarcas().stream()
                .map(marca -> {
                    MarcaDTO marcaDTO = new MarcaDTO();
                    marcaDTO.setId(marca.getId());
                    marcaDTO.setNombre(marca.getNombre());
                    marcaDTO.setDescripcion(marca.getDescripcion());
                    marcaDTO.setActivo(marca.getActivo());
                    return marcaDTO;
                })
                .collect(Collectors.toList());
        dto.setMarcas(marcasDTO);

        // Formatear tiempo de coordinación
        String tiempoTexto = "";
        if (proveedor.getTiempoCoordinacion() < 24) {
            tiempoTexto = proveedor.getTiempoCoordinacion() + " horas";
        } else {
            int dias = proveedor.getTiempoCoordinacion() / 24;
            int horas = proveedor.getTiempoCoordinacion() % 24;
            if (horas > 0) {
                tiempoTexto = dias + " días y " + horas + " horas";
            } else {
                tiempoTexto = dias + " días";
            }
        }
        dto.setTiempoCoordinacionTexto(tiempoTexto);

        return dto;
    }
}
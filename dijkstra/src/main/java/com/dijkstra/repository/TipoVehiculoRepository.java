package com.dijkstra.repository;

import com.dijkstra.dto.TipoVehiculoNombreDTO;
import com.dijkstra.model.TipoVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TipoVehiculoRepository extends JpaRepository<TipoVehiculo, Integer> {
    Optional<TipoVehiculo> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
    List<TipoVehiculo> findByActivoTrue();
    
    @Query("SELECT new com.dijkstra.dto.TipoVehiculoNombreDTO(tv.id, tv.nombre) FROM TipoVehiculo tv WHERE tv.activo = true")
    List<TipoVehiculoNombreDTO> findNombresActivos();
    
    @Query("SELECT new com.dijkstra.dto.TipoVehiculoNombreDTO(tv.id, tv.nombre) FROM TipoVehiculo tv")
    List<TipoVehiculoNombreDTO> findAllNombres();
}
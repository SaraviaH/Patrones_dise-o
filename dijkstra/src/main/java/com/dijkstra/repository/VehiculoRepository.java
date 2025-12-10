package com.dijkstra.repository;

import com.dijkstra.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Integer> {
    Optional<Vehiculo> findByPlaca(String placa);
    boolean existsByPlaca(String placa);
    List<Vehiculo> findByActivoTrue();
    List<Vehiculo> findByTipoVehiculoIdAndActivoTrue(Integer tipoVehiculoId);
    List<Vehiculo> findByEstadoAndActivoTrue(Vehiculo.Estado estado);
    
    @Query("SELECT v FROM Vehiculo v WHERE v.activo = true AND v.tipoVehiculo.activo = true")
    List<Vehiculo> findActivosConTipoActivo();
}
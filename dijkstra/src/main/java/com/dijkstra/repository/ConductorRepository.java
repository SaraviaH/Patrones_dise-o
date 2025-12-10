package com.dijkstra.repository;

import com.dijkstra.model.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConductorRepository extends JpaRepository<Conductor, Integer> {
    Optional<Conductor> findByUsuarioId(Integer usuarioId);
    Optional<Conductor> findByVehiculoId(Integer vehiculoId);
    boolean existsByUsuarioId(Integer usuarioId);
    boolean existsByVehiculoId(Integer vehiculoId);
}
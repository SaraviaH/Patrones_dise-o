package com.dijkstra.repository;

import com.dijkstra.model.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Integer> {
    List<Marca> findByActivoTrue();
    boolean existsByNombre(String nombre);
}
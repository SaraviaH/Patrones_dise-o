package com.dijkstra.repository;

import com.dijkstra.model.ContenidoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContenidoCajaRepository extends JpaRepository<ContenidoCaja, Integer> {
}
package com.dijkstra.repository;

import com.dijkstra.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {
    List<Proveedor> findByActivoTrue();
    
    @Query("SELECT p FROM Proveedor p JOIN p.marcas m WHERE m.id = :marcaId")
    List<Proveedor> findByMarcaId(@Param("marcaId") Integer marcaId);
    
    @Query("SELECT p FROM Proveedor p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(p.contactoNombre) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(p.contactoEmail) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Proveedor> search(@Param("search") String search);
}

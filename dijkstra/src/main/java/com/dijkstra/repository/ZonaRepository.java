// src/main/java/com/dijkstra/repository/ZonaRepository.java
package com.dijkstra.repository;

import com.dijkstra.model.Zona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ZonaRepository extends JpaRepository<Zona, Integer> {  // ✅ CORREGIDO: Integer
    
    Optional<Zona> findByCodigo(String codigo);
    
    List<Zona> findByActivoTrue();
    
    List<Zona> findByTipoAndActivoTrue(Zona.TipoZona tipo);
    
    boolean existsByNombreAndIdNot(String nombre, Integer id);  // ✅ CORREGIDO: Integer
    
    boolean existsByCodigoAndIdNot(String codigo, Integer id);  // ✅ CORREGIDO: Integer
    
    @Query("SELECT z FROM Zona z WHERE z.activo = true AND z.tipo = 'ALMACEN'")
    List<Zona> findAlmacenesActivos();
}
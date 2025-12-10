package com.dijkstra.repository;

import com.dijkstra.model.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RutaRepository extends JpaRepository<Ruta, Integer> {

    // ✅ Buscar todas las rutas inactivas (el método que faltaba)
    @Query("SELECT r FROM Ruta r WHERE r.activo = false")
    List<Ruta> findByActivoFalse();

    // Buscar rutas por nombre (ignorando mayúsculas y minúsculas) y que estén activas
    List<Ruta> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    // Buscar todas las rutas activas
    List<Ruta> findByActivoTrue();

    // Buscar rutas por zona de origen y que estén activas
    List<Ruta> findByZonaOrigenIdAndActivoTrue(Integer zonaOrigenId);

    // Buscar rutas por zona de destino y que estén activas
    List<Ruta> findByZonaDestinoIdAndActivoTrue(Integer zonaDestinoId);

    // Buscar por nombre (sin importar estado)
    List<Ruta> findByNombreContainingIgnoreCase(String nombre);

    // Buscar rutas activas con filtro de nombre, origenNombre o destinoNombre (para búsqueda general)
    @Query("SELECT r FROM Ruta r WHERE r.activo = true AND " +
            "(LOWER(r.nombre) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(r.origenNombre) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(r.destinoNombre) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Ruta> searchActiveRoutes(@Param("search") String search);
    // ✅ AGREGAR ESTE MÉTODO QUE FALTABA
    
}
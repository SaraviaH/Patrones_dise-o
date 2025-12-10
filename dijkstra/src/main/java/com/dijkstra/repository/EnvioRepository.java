package com.dijkstra.repository;

import com.dijkstra.model.Envio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, Integer> {
    List<Envio> findByClienteId(Integer clienteId);
    List<Envio> findByClienteIdAndEstado(Integer clienteId, Envio.EstadoEnvio estado);
}
package com.ejemplobasico.hugo.ejemplo_basico.repository;

import com.ejemplobasico.hugo.ejemplo_basico.model.Cuarto;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CuartoRepository extends JpaRepository<Cuarto, Long> {
    List<Cuarto> findByTipoAndCapacidadGreaterThanEqual(String tipo, int capacidad);

}

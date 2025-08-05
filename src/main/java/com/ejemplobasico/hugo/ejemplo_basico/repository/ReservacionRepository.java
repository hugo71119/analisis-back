package com.ejemplobasico.hugo.ejemplo_basico.repository;

import com.ejemplobasico.hugo.ejemplo_basico.model.Reservacion;
import com.ejemplobasico.hugo.ejemplo_basico.model.Cuarto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservacionRepository extends JpaRepository<Reservacion, Long> {
    List<Reservacion> findByUsuarioId(Long usuarioId);

    boolean existsByCuartoAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
        Cuarto cuarto,
        LocalDate fechaFin,
        LocalDate fechaInicio
    );
}

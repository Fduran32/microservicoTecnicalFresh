package com.example.microservicioTecnico.Repository;

import com.example.microservicioTecnico.Model.VisitaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VisitaRepository extends JpaRepository<VisitaModel, Long> {
    // Spring genera el SQL a partir del nombre del método
    List<VisitaModel> findByUsuarioIdOrderByFechaHoraDesc(Long usuarioId);
    List<VisitaModel> findByActivoIdOrderByFechaHoraDesc(Long activoId);
    List<VisitaModel> findByEstadoValidacionOrderByFechaHoraDesc(String estadoValidacion);
    List<VisitaModel> findAllByOrderByFechaHoraDesc();
}
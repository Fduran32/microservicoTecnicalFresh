package com.example.microservicioTecnico.Controller;

import com.example.microservicioTecnico.Dto.ValidacionRequest;
import com.example.microservicioTecnico.Dto.VisitaDto;
import com.example.microservicioTecnico.Dto.VisitaRequest;
import com.example.microservicioTecnico.Service.VisitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/visitas")
public class VisitaController {
    @Autowired
    private VisitaService visitaService;

    @PostMapping
    public ResponseEntity<VisitaDto> registrar(@RequestBody VisitaRequest req) {
        VisitaDto creada = visitaService.registrar(req);
        if (creada == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // GET /api/v1/visitas?usuarioId=1  |  ?activoId=3  |  ?estado=PENDIENTE  |  sin filtros = todas
    @GetMapping
    public List<VisitaDto> buscar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) Long activoId,
            @RequestParam(required = false) String estado) {
        return visitaService.buscar(usuarioId, activoId, estado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VisitaDto> getPorId(@PathVariable Long id) {
        VisitaDto visita = visitaService.getPorId(id);
        return visita != null ? ResponseEntity.ok(visita) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/validar")
    public ResponseEntity<VisitaDto> validar(@PathVariable Long id, @RequestBody ValidacionRequest req) {
        VisitaDto visita = visitaService.validar(id, req.getSupervisorId());
        return visita != null ? ResponseEntity.ok(visita) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/rechazar")
    public ResponseEntity<VisitaDto> rechazar(@PathVariable Long id, @RequestBody ValidacionRequest req) {
        if (req.getMotivo() == null || req.getMotivo().isBlank()) {
            return ResponseEntity.badRequest().build(); // el motivo es obligatorio
        }
        VisitaDto visita = visitaService.rechazar(id, req.getMotivo(), req.getSupervisorId());
        return visita != null ? ResponseEntity.ok(visita) : ResponseEntity.notFound().build();
    }
}
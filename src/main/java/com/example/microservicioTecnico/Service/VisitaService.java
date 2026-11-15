package com.example.microservicioTecnico.Service;

import com.example.microservicioTecnico.Dto.VisitaDto;
import com.example.microservicioTecnico.Dto.VisitaRequest;
import com.example.microservicioTecnico.Model.ActivoModel;
import com.example.microservicioTecnico.Model.PuntoVentaModel;
import com.example.microservicioTecnico.Model.UsuarioModel;
import com.example.microservicioTecnico.Model.VisitaModel;
import com.example.microservicioTecnico.Repository.ActivoRepository;
import com.example.microservicioTecnico.Repository.PuntoVentaRepository;
import com.example.microservicioTecnico.Repository.UsuarioRepository;
import com.example.microservicioTecnico.Repository.VisitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VisitaService {
    @Autowired private VisitaRepository visitaRepository;
    @Autowired private ActivoRepository activoRepository;
    @Autowired private PuntoVentaRepository puntoVentaRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    public VisitaDto registrar(VisitaRequest r) {
        // No se aceptan visitas de activos o usuarios que no existen
        if (r.getActivoId() == null || r.getUsuarioId() == null
                || !activoRepository.existsById(r.getActivoId())
                || !usuarioRepository.existsById(r.getUsuarioId())) {
            return null;
        }
        VisitaModel visita = VisitaModel.builder()
                .activoId(r.getActivoId())
                .usuarioId(r.getUsuarioId())
                .fechaHora(r.getFechaHora())
                .tipoVisita(r.getTipoVisita())
                .estadoEquipo(r.getEstadoEquipo())
                .temperatura(r.getTemperatura())
                .observaciones(r.getObservaciones())
                .fotoUri(r.getFotoUri())
                .latitud(r.getLatitud())
                .longitud(r.getLongitud())
                .distanciaMetros(r.getDistanciaMetros())
                .ubicacionVerificada(r.getUbicacionVerificada())
                .estadoValidacion("PENDIENTE") // toda visita nueva espera revisión
                .build();
        return toDto(visitaRepository.save(visita));
    }

    public List<VisitaDto> buscar(Long usuarioId, Long activoId, String estado) {
        List<VisitaModel> lista;
        if (usuarioId != null) {
            lista = visitaRepository.findByUsuarioIdOrderByFechaHoraDesc(usuarioId);
        } else if (activoId != null) {
            lista = visitaRepository.findByActivoIdOrderByFechaHoraDesc(activoId);
        } else if (estado != null && !estado.isBlank()) {
            lista = visitaRepository.findByEstadoValidacionOrderByFechaHoraDesc(estado);
        } else {
            lista = visitaRepository.findAllByOrderByFechaHoraDesc();
        }
        return lista.stream().map(this::toDto).toList();
    }

    public VisitaDto getPorId(Long id) {
        return visitaRepository.findById(id).map(this::toDto).orElse(null);
    }

    public VisitaDto validar(Long id, Long supervisorId) {
        return cambiarEstado(id, "VALIDADA", null, supervisorId);
    }

    public VisitaDto rechazar(Long id, String motivo, Long supervisorId) {
        return cambiarEstado(id, "RECHAZADA", motivo.trim(), supervisorId);
    }

    private VisitaDto cambiarEstado(Long id, String estado, String motivo, Long supervisorId) {
        return visitaRepository.findById(id).map(v -> {
            v.setEstadoValidacion(estado);
            v.setMotivoRechazo(motivo);
            v.setSupervisorId(supervisorId);
            return toDto(visitaRepository.save(v));
        }).orElse(null);
    }

    // Arma la respuesta con los datos del activo, el local y el técnico (antes era un JOIN en Room)
    private VisitaDto toDto(VisitaModel v) {
        ActivoModel a = activoRepository.findById(v.getActivoId()).orElse(null);
        PuntoVentaModel p = (a != null) ? puntoVentaRepository.findById(a.getPuntoVentaId()).orElse(null) : null;
        UsuarioModel u = usuarioRepository.findById(v.getUsuarioId()).orElse(null);
        return VisitaDto.builder()
                .id(v.getId())
                .activoId(v.getActivoId())
                .activoCodigo(a != null ? a.getCodigo() : "")
                .activoTipo(a != null ? a.getTipo() : "")
                .puntoVentaNombre(p != null ? p.getNombre() : "")
                .usuarioId(v.getUsuarioId())
                .usuarioNombre(u != null ? u.getNombre() : "")
                .fechaHora(v.getFechaHora())
                .tipoVisita(v.getTipoVisita())
                .estadoEquipo(v.getEstadoEquipo())
                .temperatura(v.getTemperatura())
                .observaciones(v.getObservaciones() != null ? v.getObservaciones() : "")
                .fotoUri(v.getFotoUri() != null ? v.getFotoUri() : "")
                .distanciaMetros(v.getDistanciaMetros())
                .ubicacionVerificada(v.getUbicacionVerificada())
                .estadoValidacion(v.getEstadoValidacion())
                .motivoRechazo(v.getMotivoRechazo())
                .build();
    }
}
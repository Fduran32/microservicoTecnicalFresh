package com.example.microservicioTecnico.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VisitaDto {
    private Long id;
    private Long activoId;
    private String activoCodigo;
    private String activoTipo;
    private String puntoVentaNombre;
    private Long usuarioId;
    private String usuarioNombre;
    private Long fechaHora;
    private String tipoVisita;
    private String estadoEquipo;
    private Double temperatura;
    private String observaciones;
    private String fotoUri;
    private Double distanciaMetros;
    private Boolean ubicacionVerificada;
    private String estadoValidacion;
    private String motivoRechazo;
}
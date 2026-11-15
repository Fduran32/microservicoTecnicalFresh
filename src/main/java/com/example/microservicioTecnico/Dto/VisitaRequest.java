package com.example.microservicioTecnico.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VisitaRequest {
    private Long activoId;
    private Long usuarioId;
    private Long fechaHora;
    private String tipoVisita;
    private String estadoEquipo;
    private Double temperatura;
    private String observaciones;
    private String fotoUri;
    private Double latitud;
    private Double longitud;
    private Double distanciaMetros;
    private Boolean ubicacionVerificada;
}
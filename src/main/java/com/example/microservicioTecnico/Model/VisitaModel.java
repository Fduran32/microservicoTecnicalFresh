package com.example.microservicioTecnico.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "visitas")
public class VisitaModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long activoId;
    private Long usuarioId;
    private Long fechaHora;
    private String tipoVisita;
    private String estadoEquipo;
    private Double temperatura;
    @Column(length = 500)
    private String observaciones;
    @Lob
    @Column(columnDefinition = "LONGTEXT") // la foto en Base64 no cabe en un VARCHAR
    private String fotoUri;
    private Double latitud;
    private Double longitud;
    private Double distanciaMetros;
    private Boolean ubicacionVerificada;
    private String estadoValidacion; // PENDIENTE, VALIDADA o RECHAZADA
    private String motivoRechazo;
    private Long supervisorId;
}
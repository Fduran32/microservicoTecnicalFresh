package com.example.microservicioTecnico.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidacionRequest {
    private Long supervisorId;
    private String motivo; // solo para rechazar
}
package com.example.microservicioTecnico.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistroRequest {
    private String nombre;
    private String correo;
    private String clave;
    private String rol;
    private String cargo;
}
package com.example.microservicioTecnico.Controller;

import com.example.microservicioTecnico.Dto.ActualizarPerfilRequest;
import com.example.microservicioTecnico.Dto.CambiarClaveRequest;
import com.example.microservicioTecnico.Dto.LoginRequest;
import com.example.microservicioTecnico.Dto.RecuperarClaveRequest;
import com.example.microservicioTecnico.Dto.RegistroRequest;
import com.example.microservicioTecnico.Dto.UsuarioDto;
import com.example.microservicioTecnico.Service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/registro")
    public ResponseEntity<UsuarioDto> registrar(@RequestBody RegistroRequest req) {
        UsuarioDto creado = usuarioService.registrar(req);
        if (creado == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioDto> login(@RequestBody LoginRequest req) {
        UsuarioDto autenticado = usuarioService.login(req);
        if (autenticado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(autenticado);
    }

    @GetMapping
    public List<UsuarioDto> getAll(@RequestParam(required = false) String rol) {
        return usuarioService.getUsuarios(rol);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDto> actualizarPerfil(
            @PathVariable Long id,
            @RequestBody ActualizarPerfilRequest req
    ) {
        UsuarioDto actualizado = usuarioService.actualizarPerfil(id, req);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/{id}/clave")
    public ResponseEntity<UsuarioDto> cambiarClave(
            @PathVariable Long id,
            @RequestBody CambiarClaveRequest req
    ) {
        try {
            UsuarioDto actualizado = usuarioService.cambiarClave(id, req);
            if (actualizado == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/recuperar")
    public ResponseEntity<Map<String, String>> solicitarRecuperacion(@RequestBody RecuperarClaveRequest req) {
        if (!usuarioService.existeCorreo(req.getCorreo())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Cuenta verificada. Contacta a Supervisión (supervisor@demo.cl) para restablecer tu clave."
        ));
    }
}

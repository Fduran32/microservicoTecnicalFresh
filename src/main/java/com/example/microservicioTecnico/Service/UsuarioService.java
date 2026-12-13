package com.example.microservicioTecnico.Service;

import com.example.microservicioTecnico.Dto.ActualizarPerfilRequest;
import com.example.microservicioTecnico.Dto.CambiarClaveRequest;
import com.example.microservicioTecnico.Dto.LoginRequest;
import com.example.microservicioTecnico.Dto.RegistroRequest;
import com.example.microservicioTecnico.Dto.UsuarioDto;
import com.example.microservicioTecnico.Model.UsuarioModel;
import com.example.microservicioTecnico.Repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UsuarioDto registrar(RegistroRequest req) {
        String correoLimpio = req.getCorreo().trim().toLowerCase();
        if (usuarioRepository.findByCorreoIgnoreCase(correoLimpio).isPresent()) {
            return null; // Ya existe una cuenta con ese correo
        }
        UsuarioModel model = new UsuarioModel(
                null,
                req.getNombre().trim(),
                correoLimpio,
                passwordEncoder.encode(req.getClave()), // BCrypt: nunca se guarda la clave
                req.getRol(),
                req.getCargo().trim()
        );
        return toDto(usuarioRepository.save(model));
    }

    public UsuarioDto login(LoginRequest req) {
        Optional<UsuarioModel> encontrado = usuarioRepository.findByCorreoIgnoreCase(req.getCorreo().trim());
        if (encontrado.isEmpty()) return null;

        UsuarioModel usuario = encontrado.get();
        String guardado = usuario.getClaveHash();

        // Hash BCrypt (empieza con "$2"): comparación normal
        if (guardado.startsWith("$2")) {
            return passwordEncoder.matches(req.getClave(), guardado) ? toDto(usuario) : null;
        }

        // Hash antiguo SHA-256 (usuarios creados antes del cambio):
        // si la clave es correcta, se migra a BCrypt en este mismo login
        if (guardado.equals(sha256(req.getClave()))) {
            usuario.setClaveHash(passwordEncoder.encode(req.getClave()));
            usuarioRepository.save(usuario);
            return toDto(usuario);
        }
        return null;
    }

    public List<UsuarioDto> getUsuarios(String rol) {
        List<UsuarioModel> lista = (rol != null && !rol.isBlank())
                ? usuarioRepository.findByRolOrderByNombreAsc(rol)
                : usuarioRepository.findAll();
        return lista.stream().map(this::toDto).toList();
    }

    // Actualiza datos del perfil (nombre, rol y cargo) desde la vista de Supervisión
    public UsuarioDto actualizarPerfil(Long id, ActualizarPerfilRequest req) {
        Optional<UsuarioModel> encontrado = usuarioRepository.findById(id);
        if (encontrado.isEmpty()) return null;

        UsuarioModel usuario = encontrado.get();
        if (req.getNombre() != null && !req.getNombre().isBlank()) {
            usuario.setNombre(req.getNombre().trim());
        }
        if (req.getRol() != null && !req.getRol().isBlank()) {
            usuario.setRol(req.getRol().trim());
        }
        if (req.getCargo() != null && !req.getCargo().isBlank()) {
            usuario.setCargo(req.getCargo().trim());
        }
        return toDto(usuarioRepository.save(usuario));
    }

    // Restablece la contraseña guardando el nuevo hash con BCrypt
    public UsuarioDto cambiarClave(Long id, CambiarClaveRequest req) {
        if (req.getNuevaClave() == null || req.getNuevaClave().length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }
        Optional<UsuarioModel> encontrado = usuarioRepository.findById(id);
        if (encontrado.isEmpty()) return null;

        UsuarioModel usuario = encontrado.get();
        usuario.setClaveHash(passwordEncoder.encode(req.getNuevaClave()));
        return toDto(usuarioRepository.save(usuario));
    }

    // Verifica si el correo corresponde a una cuenta registrada para iniciar recuperación
    public boolean existeCorreo(String correo) {
        if (correo == null || correo.isBlank()) return false;
        return usuarioRepository.findByCorreoIgnoreCase(correo.trim().toLowerCase()).isPresent();
    }

    // El DTO de respuesta NO incluye claveHash
    private UsuarioDto toDto(UsuarioModel m) {
        return new UsuarioDto(m.getId(), m.getNombre(), m.getCorreo(), m.getRol(), m.getCargo());
    }

    private String sha256(String texto) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
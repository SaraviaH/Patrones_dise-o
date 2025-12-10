package com.dijkstra.controller;

import com.dijkstra.dto.LoginDTO;
import com.dijkstra.dto.RegistroUsuarioDTO;
import com.dijkstra.dto.UsuarioResponseDTO;
import com.dijkstra.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO) {
        try {
            UsuarioResponseDTO usuario = usuarioService.login(loginDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login exitoso");
            response.put("usuario", usuario);
            
            // Determinar redirección basada en el rol
            String redirectUrl = determinarRedirectUrl(usuario.getRol());
            response.put("redirect", redirectUrl);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@ModelAttribute RegistroUsuarioDTO registroDTO) {
        try {
            UsuarioResponseDTO usuario = usuarioService.registrarCliente(registroDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuario registrado exitosamente");
            response.put("usuario", usuario);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    private String determinarRedirectUrl(String rol) {
        switch (rol.toUpperCase()) {
            case "ADMIN":
                return "panel_ADMINISTRADOR.html";
            case "CONDUCTOR":
                return "panel_CONDUCTOR.html";
            case "CLIENTE":
            default:
                return "panel_CLIENTE.html";
        }
    }
}
package com.dijkstra.controller;

import com.dijkstra.dto.RegistroUsuarioDTO;
import com.dijkstra.dto.UsuarioResponseDTO;
import com.dijkstra.model.Usuario;
import com.dijkstra.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioService usuarioService;

    @PostMapping("/usuarios")
    public ResponseEntity<?> crearUsuario(@ModelAttribute RegistroUsuarioDTO registroDTO, 
                                        @RequestParam String rol) {
        try {
            Usuario.Rol usuarioRol = Usuario.Rol.valueOf(rol.toUpperCase());
            UsuarioResponseDTO usuario = usuarioService.registrarUsuarioConRol(registroDTO, usuarioRol);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuario creado exitosamente");
            response.put("usuario", usuario);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponseDTO>> obtenerTodosUsuarios() {
        List<UsuarioResponseDTO> usuarios = usuarioService.obtenerTodosUsuarios();
        return ResponseEntity.ok(usuarios);
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Integer id, 
                                             @ModelAttribute RegistroUsuarioDTO actualizacionDTO) {
        try {
            UsuarioResponseDTO usuario = usuarioService.actualizarUsuario(id, actualizacionDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuario actualizado exitosamente");
            response.put("usuario", usuario);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/usuarios/{id}/estado")
    public ResponseEntity<?> cambiarEstadoUsuario(@PathVariable Integer id, 
                                                @RequestParam Boolean activo) {
        try {
            UsuarioResponseDTO usuario = usuarioService.cambiarEstadoUsuario(id, activo);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Estado del usuario actualizado");
            response.put("usuario", usuario);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PatchMapping("/usuarios/{id}/rol")
    public ResponseEntity<?> cambiarRolUsuario(@PathVariable Integer id, 
                                             @RequestParam String nuevoRol) {
        try {
            Usuario.Rol rol = Usuario.Rol.valueOf(nuevoRol.toUpperCase());
            UsuarioResponseDTO usuario = usuarioService.cambiarRolUsuario(id, rol);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Rol del usuario actualizado");
            response.put("usuario", usuario);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
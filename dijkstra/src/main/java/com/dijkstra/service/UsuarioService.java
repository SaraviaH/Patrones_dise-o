package com.dijkstra.service;

import com.dijkstra.dto.LoginDTO;
import com.dijkstra.dto.RegistroUsuarioDTO;
import com.dijkstra.dto.UsuarioResponseDTO;
import com.dijkstra.model.Usuario;
import com.dijkstra.repository.UsuarioRepository;
import com.dijkstra.util.CloudinaryService;
import com.dijkstra.util.EmailService;
import com.dijkstra.util.PasswordUtil;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final CloudinaryService cloudinaryService;
    private final EmailService emailService;

    public UsuarioResponseDTO login(LoginDTO loginDTO) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(loginDTO.getEmail());
        
        if (usuarioOpt.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }
        
        Usuario usuario = usuarioOpt.get();
        
        if (!PasswordUtil.checkPassword(loginDTO.getPassword(), usuario.getPasswordHash())) {
            throw new RuntimeException("Contraseña incorrecta");
        }
        
        if (!usuario.getActivo()) {
            throw new RuntimeException("Usuario desactivado");
        }
        
        return convertToDTO(usuario);
    }

    public UsuarioResponseDTO registrarCliente(RegistroUsuarioDTO registroDTO) {
        return registrarUsuario(registroDTO, Usuario.Rol.CLIENTE);
    }

    public UsuarioResponseDTO registrarUsuarioConRol(RegistroUsuarioDTO registroDTO, Usuario.Rol rol) {
        return registrarUsuario(registroDTO, rol);
    }

    private UsuarioResponseDTO registrarUsuario(RegistroUsuarioDTO registroDTO, Usuario.Rol rol) {
        if (usuarioRepository.existsByEmail(registroDTO.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        if (!registroDTO.getPassword().equals(registroDTO.getPassword())) {
            throw new RuntimeException("Las contraseñas no coinciden");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(registroDTO.getNombre());
        usuario.setApellido(registroDTO.getApellido());
        usuario.setEmail(registroDTO.getEmail());
        usuario.setTelefono(registroDTO.getTelefono());
        usuario.setPasswordHash(PasswordUtil.hashPassword(registroDTO.getPassword()));
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuario.setFechaRegistro(LocalDateTime.now());

        // Subir foto de perfil si existe
        if (registroDTO.getFotoPerfil() != null && !registroDTO.getFotoPerfil().isEmpty()) {
            try {
                String fotoUrl = cloudinaryService.uploadImage(registroDTO.getFotoPerfil());
                usuario.setFotoPerfil(fotoUrl);
            } catch (IOException e) {
                throw new RuntimeException("Error al subir la imagen de perfil");
            }
        }

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        // Enviar correo de bienvenida
        try {
            emailService.sendWelcomeEmail(usuario.getEmail(), usuario.getNombre(), usuario.getRol().toString());
        } catch (MessagingException e) {
            // No lanzamos excepción porque el usuario ya se creó
            System.err.println("Error enviando email de bienvenida: " + e.getMessage());
        }

        return convertToDTO(usuarioGuardado);
    }

    public List<UsuarioResponseDTO> obtenerTodosUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UsuarioResponseDTO actualizarUsuario(Integer id, RegistroUsuarioDTO actualizacionDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setNombre(actualizacionDTO.getNombre());
        usuario.setApellido(actualizacionDTO.getApellido());
        usuario.setTelefono(actualizacionDTO.getTelefono());

        // Actualizar foto si se proporciona
        if (actualizacionDTO.getFotoPerfil() != null && !actualizacionDTO.getFotoPerfil().isEmpty()) {
            try {
                // Eliminar foto anterior si existe
                if (usuario.getFotoPerfil() != null) {
                    cloudinaryService.deleteImage(usuario.getFotoPerfil());
                }
                String nuevaFotoUrl = cloudinaryService.uploadImage(actualizacionDTO.getFotoPerfil());
                usuario.setFotoPerfil(nuevaFotoUrl);
            } catch (IOException e) {
                throw new RuntimeException("Error al actualizar la imagen de perfil");
            }
        }

        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        return convertToDTO(usuarioActualizado);
    }

    public UsuarioResponseDTO cambiarEstadoUsuario(Integer id, Boolean activo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setActivo(activo);
        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        return convertToDTO(usuarioActualizado);
    }

    public UsuarioResponseDTO cambiarRolUsuario(Integer id, Usuario.Rol nuevoRol) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setRol(nuevoRol);
        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        return convertToDTO(usuarioActualizado);
    }

    // ESTE MÉTODO DEBE SER PÚBLICO - elimina el duplicado
    public UsuarioResponseDTO convertToDTO(Usuario usuario) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setEmail(usuario.getEmail());
        dto.setTelefono(usuario.getTelefono());
        dto.setFotoPerfil(usuario.getFotoPerfil());
        dto.setRol(usuario.getRol().toString());
        dto.setActivo(usuario.getActivo());
        dto.setFechaRegistro(usuario.getFechaRegistro());
        
        // Generar iniciales
        String iniciales = String.valueOf(usuario.getNombre().charAt(0)) + 
                         String.valueOf(usuario.getApellido().charAt(0));
        dto.setIniciales(iniciales.toUpperCase());
        
        return dto;
    }
}
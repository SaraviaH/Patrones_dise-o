package com.dijkstra.dto;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class RegistroUsuarioDTO {
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String password;
    private String rol;
    private MultipartFile fotoPerfil;
}
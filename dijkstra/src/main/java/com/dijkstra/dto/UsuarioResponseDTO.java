package com.dijkstra.dto;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UsuarioResponseDTO {
    private Integer id;
    private String nombre;
    private String apellido;
    private String fotoPerfil;
    private String email;
    private String telefono;
    private String rol;
    private Boolean activo;
    private LocalDateTime fechaRegistro;
    private String iniciales;
}